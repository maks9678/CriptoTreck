package com.example.criptotreck.ui.screens.test

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.example.criptotreck.data.service.MiningService
import com.example.criptotreck.service.PriceBinderService
import com.example.criptotreck.ui.theme.CriptoTreckTheme
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceTestScreen() {
    val context = LocalContext.current
    var isForegroundRunning by remember { mutableStateOf(false) }
    var isBound by remember { mutableStateOf(false) }
    var binderPrice by remember { mutableStateOf<Double?>(null) }
    var serviceConnection by remember { mutableStateOf<ServiceConnection?>(null) }

    val startMiningIntent = Intent(context, MiningService::class.java).apply {
        action = MiningService.ACTION_START
        putExtra(MiningService.EXTRA_COIN_NAME, "BTC")
    }
    val stopMiningIntent = Intent(context, MiningService::class.java).apply {
        action = MiningService.ACTION_STOP
    }

    val bindIntent = Intent(context, PriceBinderService::class.java)

    @RequiresApi(Build.VERSION_CODES.O)
    fun onStartForeground() {
        context.startForegroundService(startMiningIntent)
        isForegroundRunning = true
    }

    fun onStopForeground() {
        context.stopService(stopMiningIntent)
        isForegroundRunning = false
    }

    fun onBindService() {
        serviceConnection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, binder: IBinder) {
                val localBinder = binder as PriceBinderService.LocalBinder
                val service = localBinder.getService()
                service.startPriceUpdates()
                binderPrice = service.getCurrentPrice()
                isBound = true
            }

            override fun onServiceDisconnected(name: ComponentName) {
                isBound = false
                binderPrice = null
            }
        }
        context.bindService(bindIntent, serviceConnection!!, Context.BIND_AUTO_CREATE)
    }

    fun onUnbindService() {
        serviceConnection?.let { conn ->
            context.unbindService(conn)
            isBound = false
            binderPrice = null
        }
        serviceConnection = null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Сервисы (Service)") },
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
                text = "Started Service (Foreground)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = { onStartForeground() },
                enabled = !isForegroundRunning
            ) {
                Text(text = "Запустить foreground сервис (майнинг)")
            }
            Button(
                onClick = { onStopForeground() },
                enabled = isForegroundRunning
            ) {
                Text(text = "Остановить foreground сервис")
            }
            Text(
                text = "Статус: ${if (isForegroundRunning) "Запущен" else "Остановлен"}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Bound Service",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = { onBindService() },
                enabled = !isBound
            ) {
                Text(text = "Привязаться к Bound Service")
            }
            Button(
                onClick = { onUnbindService() },
                enabled = isBound
            ) {
                Text(text = "Отвязаться от Bound Service")
            }
            Text(
                text = "Статус привязки: ${if (isBound) "Привязано" else "Не привязано"}",
                style = MaterialTheme.typography.bodyMedium
            )
            binderPrice?.let { price ->
                Text(
                    text = "Цена через Bound Service: $price",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Button(
                onClick = { binderPrice = null },
                enabled = isBound
            ) {
                Text(text = "Получить цену")
            }

            Spacer(modifier = Modifier.height(32.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Что такое Service?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Service — компонент для фоновых операций без UI.\n" +
                            "1. Started Service — startService(), работает независимо.\n" +
                            "2. Bound Service — bindService(), взаимодействие через IBinder.\n" +
                            "3. Foreground Service — работает с уведомлением.\n" +
                            "4. WorkManager — современная альтернатива для отложенных задач.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}