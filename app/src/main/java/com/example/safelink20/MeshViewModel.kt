package com.example.safelink20

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MeshViewModel : ViewModel() {
    private val _messages = MutableStateFlow<List<MessageEntity>>(emptyList())
    val messages: StateFlow<List<MessageEntity>> = _messages

    private var bleManager: BleManager? = null

    fun startService(ctx: Context) {
        val i = Intent(ctx, MeshService::class.java)
        ctx.startForegroundService(i)
    }

    fun stopService(ctx: Context) {
        val i = Intent(ctx, MeshService::class.java)
        ctx.stopService(i)
    }

    fun sendMessageToNetwork(text: String) {
        viewModelScope.launch {
            MeshService.enqueueOutgoing(text)
        }
    }

    fun clearOldMessages() {
        viewModelScope.launch {
            MeshService.clearMessages()
        }
    }
}

