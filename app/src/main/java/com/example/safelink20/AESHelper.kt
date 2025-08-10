package com.example.safelink20

import android.content.Context
import android.util.Base64
import android.util.Log
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

object AESHelper {
    private const val PREF_KEY = "mesh_sym_key"
    private const val PREF_NAME = "mesh_prefs"

    fun getOrCreateKey(ctx: Context): ByteArray {
        val prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getString(PREF_KEY, null)
        if (existing != null) return Base64.decode(existing, Base64.DEFAULT)
        val keyGen = KeyGenerator.getInstance("AES")
        keyGen.init(128)
        val key = keyGen.generateKey().encoded
        prefs.edit().putString(PREF_KEY, Base64.encodeToString(key, Base64.DEFAULT)).apply()
        return key
    }

    fun encrypt(key: ByteArray, plaintext: ByteArray): ByteArray {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val iv = ByteArray(12)
        SecureRandom().nextBytes(iv)
        val gcm = GCMParameterSpec(128, iv)
        val secret = SecretKeySpec(key, "AES")
        cipher.init(Cipher.ENCRYPT_MODE, secret, gcm)
        val ct = cipher.doFinal(plaintext)
        return iv + ct
    }

    fun tryDecrypt(key: ByteArray, data: ByteArray): ByteArray? {
        try {
            if (data.size < 12) return null
            val iv = data.copyOfRange(0, 12)
            val ct = data.copyOfRange(12, data.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val secret = SecretKeySpec(key, "AES")
            val spec = GCMParameterSpec(128, iv)
            cipher.init(Cipher.DECRYPT_MODE, secret, spec)
            return cipher.doFinal(ct)
        } catch (e: Exception) {
            Log.w("AES", "decrypt failed: ${e.message}")
            return null
        }
    }

    fun shortHash(data: ByteArray): ByteArray {
        val out = ByteArray(8)
        System.arraycopy(data, 0, out, 0, Math.min(8, data.size))
        return out
    }
}

