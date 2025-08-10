package com.example.safelink20

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    private val requestPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()) { perms ->
        // handle perms
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: MeshViewModel = viewModel()
            val messages by vm.messages.collectAsState()
            var input by remember { mutableStateOf("") }
            var started by remember { mutableStateOf(false) }

            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = {
                        requestPermissions.launch(arrayOf(
                            Manifest.permission.BLUETOOTH,
                            Manifest.permission.BLUETOOTH_ADMIN,
                            Manifest.permission.BLUETOOTH_SCAN,
                            Manifest.permission.BLUETOOTH_ADVERTISE,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ))
                        if (!started) {
                            vm.startService(this@MainActivity)
                            started = true
                        } else {
                            vm.stopService(this@MainActivity)
                            started = false
                        }
                    }) {
                        Text(if (!started) "Start" else "Stop")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = { vm.clearOldMessages() }) {
                        Text("Clear")
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row {
                    BasicTextField(value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        if (input.isNotBlank()) {
                            vm.sendMessageToNetwork(input.trim())
                            input = ""
                        }
                    }) {
                        Text("Send")
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Chat log:")
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(messages.size) { idx ->
                        val m = messages[idx]
                        Text(text = "[${m.srcId.take(6)}] ${m.text} (ttl=${m.ttl})")
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }
    }
}

