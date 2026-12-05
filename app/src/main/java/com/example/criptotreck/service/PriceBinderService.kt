package com.example.criptotreck.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import com.example.criptotreck.data.repository.BinanceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Bound Service — пример привязанного сервиса.
 *
 * Bound Service позволяет компонентам (Activity, Fragment) привязываться к сервису
 * через bindService() и взаимодействовать с ним напрямую через IBinder.
 *
 * Способы реализации:
 *   1. Binder — возвращаем экземпляр сервиса или прокси-объект через onBind().
 *      Клиент может вызывать методы сервиса напрямую (показано здесь).
 *   2. Messenger — обмен сообщениями через IPC (для межпроцессного взаимодействия).
 *   3. AIDL — удалённые вызовы между процессами (сложнее, для отдельных процессов).
 *
 * Жизненный цикл Bound Service:
 *   onCreate() → onBind() → (клиент работает) → onUnbind() → onDestroy()
 *   Сервис существует, пока есть хотя бы один клиент, привязанный к нему.
 */
class PriceBinderService : Service() {

    // Binder, который клиент получает при привязке
    private val binder = LocalBinder()

    // Репозиторий для получения курсов
    private val binanceRepository = BinanceRepository()

    // Текущая цена (симуляция)
    private var currentPrice = 92000.0

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var priceJob: Job? = null

    /**
     * LocalBinder позволяет клиенту получить ссылку на этот сервис.
     */
    inner class LocalBinder : Binder() {
        fun getService(): PriceBinderService = this@PriceBinderService
    }

    override fun onCreate() {
        super.onCreate()
        startForegroundPriceUpdates()
    }

    override fun onBind(intent: Intent): IBinder {
        return binder
    }

    override fun onUnbind(intent: Intent): Boolean {
        // Возвращаем true, если хотим получить onRebind при повторной привязке
        return true
    }

    override fun onRebind(intent: Intent) {
        super.onRebind(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        priceJob?.cancel()
    }

    /**
     * Метод, доступный клиентам через Binder.
     * Возвращает текущую цену Bitcoin.
     */
    fun getCurrentPrice(): Double {
        return currentPrice
    }

    /**
     * Метод, доступный клиентами. Запускает обновление цены в фоне.
     */
    fun startPriceUpdates() {
        priceJob?.cancel()
        priceJob = scope.launch {
            while (isActive) {
                try {
                    delay(5000)
                    // Симуляция изменения цены
                    currentPrice = currentPrice * (1 + (Random.nextDouble() - 0.5) * 0.02)
                } catch (e: Exception) {
                    // Ошибки в демо игнорируем
                }
            }
        }
    }

    fun stopPriceUpdates() {
        priceJob?.cancel()
        priceJob = null
    }

    /**
     * Получение актуальных данных с Binance (через существующий репозиторий).
     * Демонстрация взаимодействия сервиса с данными.
     */
    suspend fun fetchBtcPriceFromApi(): Double? {
        return binanceRepository.getMarketCoins().fold(
            onSuccess = { coins ->
                coins.find { it.symbol == "BTCUSDT" }?.currentPrice
            },
            onFailure = { null }
        )
    }

    private fun startForegroundPriceUpdates() {
        val channelId = "price_channel"

        // 1. Создание канала уведомлений (нужно для Android 8.0 / API 26 и выше)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Цены криптовалют",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
        // Foreground Service нужен, если работа должна продолжаться даже когда приложение не видимо
        val notification = NotificationCompat.Builder(this, "price_channel")
            .setContentTitle("Отслеживание цен")
            .setContentText("Сервис работает в фоновом режиме")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
           startForeground(
               1001,
               notification,
               ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
           )
        } else {
            startForeground(1001, notification)
        }
    }
}