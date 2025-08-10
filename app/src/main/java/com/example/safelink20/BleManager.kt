package com.example.safelink20

import android.bluetooth.*
import android.bluetooth.le.*
import android.content.Context
import android.os.ParcelUuid
import android.util.Log
import kotlinx.coroutines.*
import java.nio.charset.StandardCharsets
import java.util.*
import kotlin.random.Random

class BleManager(private val context: Context) {
    private val TAG = "BleManager"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val adapter: BluetoothAdapter? = bluetoothManager.adapter
    private val advertiser: BluetoothLeAdvertiser? = adapter?.bluetoothLeAdvertiser
    private var gattServer: BluetoothGattServer? = null
    private val SERVICE_UUID: UUID = UUID.fromString("0000feed-0000-1000-8000-00805f9b34fb")
    private val CHAR_UUID: UUID = UUID.fromString("0000beef-0000-1000-8000-00805f9b34fb")
    private val prefKey = AESHelper.getOrCreateKey(context)
    private val seenMsgs = Collections.synchronizedSet(mutableSetOf<String>())

    fun start() {
        startAdvertising()
        startScanning()
        startGattServer()
    }

    fun stop() {
        stopAdvertising()
        stopScanning()
        stopGattServer()
    }

    fun broadcastMessage(text: String) {
        val msg = MeshMessage.createBroadcast(text)
        val json = msg.toJson()
        val encrypted = AESHelper.encrypt(prefKey, json.toByteArray(StandardCharsets.UTF_8))
        if (encrypted.size <= 22) {
            advertiseOnce(encrypted)
        } else {
            advertiseOnce(AESHelper.shortHash(encrypted))
        }
    }

    private fun advertiseOnce(payload: ByteArray) {
        try {
            val settings = AdvertiseSettings.Builder()
                .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
                .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_HIGH)
                .setConnectable(true)
                .build()
            val data = AdvertiseData.Builder()
                .addServiceUuid(ParcelUuid(SERVICE_UUID))
                .setIncludeDeviceName(false)
                .addServiceData(ParcelUuid(SERVICE_UUID), payload)
                .build()
            advertiser?.startAdvertising(settings, data, advertiseCallback)
            scope.launch {
                delay(400)
                advertiser?.stopAdvertising(advertiseCallback)
            }
        } catch (e: Exception) {
            Log.w(TAG, "advertise failed: ${e.message}")
        }
    }

    private val advertiseCallback = object : AdvertiseCallback() {
        override fun onStartSuccess(settingsInEffect: AdvertiseSettings?) {
            super.onStartSuccess(settingsInEffect)
            Log.d(TAG, "advertise started")
        }
        override fun onStartFailure(errorCode: Int) {
            super.onStartFailure(errorCode)
            Log.w(TAG, "advertise failed: $errorCode")
        }
    }

    private fun startAdvertising() {
        scope.launch {
            while (isActive) {
                try {
                    val beacon = "BEACON:${UUID.randomUUID()}".toByteArray()
                    advertiseOnce(beacon)
                } catch (e: Exception) {
                    Log.w(TAG, "adv loop: ${e.message}")
                }
                delay(3000 + Random.nextLong(0, 500))
            }
        }
    }

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult?) {
            result?.let { r -> handleScanResult(r) }
        }
        override fun onBatchScanResults(results: MutableList<ScanResult>?) {
            results?.forEach { handleScanResult(it) }
        }
        override fun onScanFailed(errorCode: Int) {
            Log.w(TAG, "scan failed: $errorCode")
        }
    }

    private fun handleScanResult(result: ScanResult) {
        val dev: BluetoothDevice = result.device
        val rssi = result.rssi
        val data = result.scanRecord?.getServiceData(ParcelUuid(SERVICE_UUID))
        if (data != null) {
            try {
                val decrypted = AESHelper.tryDecrypt(prefKey, data)
                if (decrypted != null) {
                    val s = String(decrypted)
                    val msg = MeshMessage.fromJson(s)
                    if (msg != null && !seenMsgs.contains(msg.msgId)) {
                        seenMsgs.add(msg.msgId)
                        Log.d(TAG, "received msg ${msg.msgId} from ${msg.srcId}")
                        if (msg.ttl > 0) {
                            scope.launch {
                                val jitter = Random.nextLong(20, 200)
                                delay(jitter)
                                val fwd = msg.copyWithDecTtl()
                                broadcastMessage(fwd.text)
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "parse err: ${e.message}")
            }
        }
    }

    private fun startScanning() {
        try {
            val scanner = adapter?.bluetoothLeScanner
            val filters = listOf(ScanFilter.Builder().setServiceUuid(ParcelUuid(SERVICE_UUID)).build())
            val settings = ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build()
            scanner?.startScan(filters, settings, scanCallback)
        } catch (e: Exception) {
            Log.w(TAG, "scan start failed: ${e.message}")
        }
    }

    private fun stopScanning() {
        try {
            adapter?.bluetoothLeScanner?.stopScan(scanCallback)
        } catch (e: Exception) {
            Log.w(TAG, "scan stop fail: ${e.message}")
        }
    }

    private fun startGattServer() {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        gattServer = manager.openGattServer(context, object : BluetoothGattServerCallback() {})
    }

    private fun stopGattServer() {
        gattServer?.close()
    }

    private fun stopAdvertising() {
        try {
            advertiser?.stopAdvertising(advertiseCallback)
        } catch (e: Exception) {
            Log.w(TAG, "stopAdvertising failed: ${e.message}")
        }
    }
}

data class MeshMessage(
    val msgId: String,
    val srcId: String,
    val dstId: String,
    val ttl: Int,
    val text: String,
    val timestamp: Long
) {
    fun toJson(): String {
        return "{\"msg_id\":\"$msgId\",\"src_id\":\"$srcId\",\"dst_id\":\"$dstId\",\"ttl\":$ttl,\"text\":\"${text.replace("\"", "\\\"")}\",\"timestamp\":$timestamp}"
    }
    fun copyWithDecTtl(): MeshMessage = this.copy(ttl = this.ttl - 1)
    companion object {
        fun createBroadcast(text: String): MeshMessage {
            return MeshMessage(UUID.randomUUID().toString(), UUID.randomUUID().toString(), "broadcast", 30, text, System.currentTimeMillis())
        }
        fun fromJson(json: String): MeshMessage? {
            try {
                val mId = json.substringAfter("\"msg_id\":\"").substringBefore("\"")
                val sId = json.substringAfter("\"src_id\":\"").substringBefore("\"")
                val dId = json.substringAfter("\"dst_id\":\"").substringBefore("\"")
                val ttlStr = json.substringAfter("\"ttl\":").substringBefore(",").trim()
                val ttl = ttlStr.toInt()
                val text = json.substringAfter("\"text\":\"").substringBefore("\"")
                val ts = json.substringAfter("\"timestamp\":").substringBefore("}").toLong()
                return MeshMessage(mId, sId, dId, ttl, text, ts)
            } catch (e: Exception) {
                return null
            }
        }
    }
}
