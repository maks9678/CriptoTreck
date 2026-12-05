package com.example.criptotreck.ui.screens.test

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.criptotreck.service.DynamicCryptoReceiver
import com.example.criptotreck.ui.theme.CriptoTreckTheme
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.core.content.ContextCompat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BroadcastTestScreen() {
    val context = LocalContext.current
    var messageCount by remember { mutableStateOf(0) }
    var lastAction by remember { mutableStateOf<String?>(null) }
    var isDynamicRegistered by remember { mutableStateOf(false) }
    var dynamicReceiver by remember { mutableStateOf<BroadcastReceiver?>(null) }

    fun sendCustomBroadcast() {
        val intent = Intent("com.example.criptotreck.action.PRICE_UPDATE").apply {
            setPackage(context.packageName)
            putExtra("price_extra", 92100.0 + (Math.random() * 100))
        }
        context.sendBroadcast(intent)
        messageCount++
        lastAction = "sendBroadcast (кастомный PRICE_UPDATE)"
    }

    fun sendOrderedBroadcast() {
        val intent = Intent("com.example.criptotreck.action.PRICE_UPDATE").apply {
            putExtra("price_extra", 93000.0)
        }
        context.sendOrderedBroadcast(intent, null)
        messageCount++
        lastAction = "sendOrderedBroadcast (упорядоченный)"
    }

    fun registerDynamicReceiver() {
        dynamicReceiver = DynamicCryptoReceiver()
        val filter = IntentFilter("com.example.criptotreck.action.PRICE_UPDATE")
        ContextCompat.registerReceiver(
            context,
            dynamicReceiver!!,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        isDynamicRegistered = true
    }

    fun unregisterDynamicReceiver() {
        dynamicReceiver?.let { context.unregisterReceiver(it) }
        dynamicReceiver = null
        isDynamicRegistered = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "BroadcastReceiver") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Получено сообщений: $messageCount",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            lastAction?.let { action ->
                Text(
                    text = "Последнее действие: $action",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = { sendCustomBroadcast() }) {
                Text(text = "Отправить кастомный broadcast")
            }

            Button(onClick = { sendOrderedBroadcast() }) {
                Text(text = "Отправить упорядоченный broadcast")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Динамический ресивер",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = { registerDynamicReceiver() },
                enabled = !isDynamicRegistered
            ) {
                Text(text = "Зарегистрировать динамический ресивер")
            }
            Button(
                onClick = { unregisterDynamicReceiver() },
                enabled = isDynamicRegistered
            ) {
                Text(text = "Отменить регистрацию")
            }
            Text(
                text = "Статус: ${if (isDynamicRegistered) "Активен" else "Не активен"}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(32.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Что такое BroadcastReceiver?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "BroadcastReceiver получает широковещательные сообщения.\n" +
                            "1. Статический — в AndroidManifest.xml, работает даже когда приложение закрыто.\n" +
                            "2. Динамический — registerReceiver() в коде, работает пока приложение активно.\n" +
                            "3. sendBroadcast() — асинхронно, все получают одновременно.\n" +
                            "4. sendOrderedBroadcast() — последовательно, можно прервать распространение.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}