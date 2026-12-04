package com.example.criptotreck.provider

import android.net.Uri
import android.provider.BaseColumns

/**
 * Контракт для ContentProvider.
 * Определяет autoridad, URI, имена колонок и типы MIME.
 *
 * ContentProvider позволяет приложению предоставлять свои данные другим приложениям
 * и получать к ним доступ через универсальный интерфейс ContentResolver.
 *
 * Формат URI: content://<authority>/<path>
 */
object CryptoContract {

    /// Авторитет провайдера (должен совпадать с android:authorities в манифесте)
    const val AUTHORITY = "com.example.criptotreck.provider.crypto"

    /// Базовый URI для всех таблиц провайдера
    val BASE_URI: Uri = Uri.parse("content://$AUTHORITY")

    /**
     * Таблица криптовалют.
     * Реализует интерфейс BaseColumns для автоматического поля _ID.
     */
    object CryptoEntry : BaseColumns {

        const val _ID = BaseColumns._ID
        /// Путь в URI для доступа к криптовалютам
        const val PATH = "cryptos"

        /// Полный URI: content://com.example.criptotreck.provider.crypto/cryptos
        val CONTENT_URI: Uri = Uri.withAppendedPath(BASE_URI, PATH)

        /// MIME-тип для списка криптовалют
        const val CONTENT_LIST_TYPE = "vnd.android.cursor.dir/$AUTHORITY/$PATH"

        /// MIME-тип для одной криптовалюты
        const val CONTENT_ITEM_TYPE = "vnd.android.cursor.item/$AUTHORITY/$PATH"

        /// Название колонок
        const val COLUMN_SYMBOL = "symbol"
        const val COLUMN_NAME = "name"
        const val COLUMN_PRICE = "price"
        const val COLUMN_CHANGE_24H = "change_24h"
    }
}