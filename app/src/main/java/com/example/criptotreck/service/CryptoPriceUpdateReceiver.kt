package com.example.criptotreck.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.criptotreck.data.model.CryptoAsset

/**
 * BroadcastReceiver — компонент для получения широковещательных сообщений (интентов).
 *
 * Способы регистрации:
 *   1. Статический (в AndroidManifest.xml) — работает даже когда приложение закрыто.
 *      Показано здесь: CryptoPriceUpdateReceiver зарегистрирован в манифесте.
 *   2. Динамический (в коде через registerReceiver()) — работает только пока приложение активно.
 *      Показано в BroadcastTestScreen.
 *
 * Типы broadcast:
 *   - Нормальный (sendBroadcast) — порядок получения не определён, все получают одновременно.
 *   - Упорядоченный (sendOrderedBroadcast) — получатели по очереди, можно прервать распространение.
 *   - Локальный (LocalBroadcastManager) — только внутри своего приложения (устарело, используйте контекст-сенситивные ресиверы).
 */
class CryptoPriceUpdateReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        Log.d("CryptoReceiver", "Получен broadcast: $action")

        when (action) {
            "com.example.criptotreck.action.PRICE_UPDATE" -> {
                val price = intent.getDoubleExtra("price_extra", 0.0)
                Log.d("CryptoReceiver", "Новая цена: $price")
                // Здесь можно обновить БД, показать уведомление и т.д.
            }
            "android.intent.action.POWER_CONNECTED" -> {
                Log.d("CryptoReceiver", "Устройство подключено к питанию")
                // Можно начать интенсивную загрузку данных, так как устройство заряжается
            }
            else -> {
                Log.d("CryptoReceiver", "Неизвестное действие: $action")
            }
        }
    }
}

/**
 * Пример динамического BroadcastReceiver (регистрируется в коде, не в манифесте).
 * Используется в BroadcastTestScreen для демонстрации разницы между статическим и динамическим способом.
 */
class DynamicCryptoReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val price = intent.getDoubleExtra("price_extra", 0.0)
        Log.d("DynamicCryptoReceiver", "Динамический ресивер получил цену: $price")
    }
}