package com.example.safelink20

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*
import java.util.concurrent.ConcurrentLinkedQueue

class MeshService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var bleManager: BleManager

    companion object {
        private val outgoingQueue: ConcurrentLinkedQueue<String> = ConcurrentLinkedQueue()

        fun enqueueOutgoing(text: String) {
            outgoingQueue.add(text)
        }

        fun clearMessages() {
            // placeholder
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(1, makeNotification())
        bleManager = BleManager(applicationContext)
        bleManager.start()

        serviceScope.launch {
            while (isActive) {
                val text = outgoingQueue.poll()
                if (text != null) {
                    bleManager.broadcastMessage(text)
                } else {
                    delay(200)
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        bleManager.stop()
    }

    private fun makeNotification(): Notification {
        return NotificationCompat.Builder(this, "mesh_channel")
            .setContentTitle("BLE Mesh Service")
            .setContentText("Running")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val chan = NotificationChannel("mesh_channel", "Mesh Service", NotificationManager.IMPORTANCE_LOW)
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(chan)
        }
    }
}

