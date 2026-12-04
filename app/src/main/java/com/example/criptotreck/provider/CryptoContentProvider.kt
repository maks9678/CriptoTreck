package com.example.criptotreck.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.example.criptotreck.provider.CryptoContract.CryptoEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CryptoContentProvider : ContentProvider() {

    private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
        addURI(CryptoContract.AUTHORITY, CryptoEntry.PATH, 1)
        addURI(CryptoContract.AUTHORITY, "${CryptoEntry.PATH}/#", 2)
    }

    private val cryptoData = mutableListOf<ContentValues>()

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var job: Job? = null

    override fun onCreate(): Boolean {
        cryptoData.add(buildContentValues("BTC", "Bitcoin", 92000.0, 2.5))
        cryptoData.add(buildContentValues("ETH", "Ethereum", 3100.0, -3.8))
        cryptoData.add(buildContentValues("SOL", "Solana", 210.0, 5.4))
        return true
    }

    private fun buildContentValues(symbol: String, name: String, price: Double, change: Double): ContentValues {
        return ContentValues().apply {
            put(CryptoEntry.COLUMN_SYMBOL, symbol)
            put(CryptoEntry.COLUMN_NAME, name)
            put(CryptoEntry.COLUMN_PRICE, price)
            put(CryptoEntry.COLUMN_CHANGE_24H, change)
        }
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor? {
        val matchCode = uriMatcher.match(uri)
        val cursor = MatrixCursor(projection ?: arrayOf(
            CryptoEntry._ID,
            CryptoEntry.COLUMN_SYMBOL,
            CryptoEntry.COLUMN_NAME,
            CryptoEntry.COLUMN_PRICE,
            CryptoEntry.COLUMN_CHANGE_24H
        ))

        when (matchCode) {
            1 -> {
                cryptoData.forEachIndexed { index, values ->
                    cursor.addRow(arrayOf(
                        index + 1,
                        values.getAsString(CryptoEntry.COLUMN_SYMBOL),
                        values.getAsString(CryptoEntry.COLUMN_NAME),
                        values.getAsDouble(CryptoEntry.COLUMN_PRICE),
                        values.getAsDouble(CryptoEntry.COLUMN_CHANGE_24H)
                    ))
                }
            }
            2 -> {
                val id = uri.lastPathSegment?.toIntOrNull() ?: 0
                val values = cryptoData.getOrNull(id - 1) ?: return cursor
                cursor.addRow(arrayOf(
                    id,
                    values.getAsString(CryptoEntry.COLUMN_SYMBOL),
                    values.getAsString(CryptoEntry.COLUMN_NAME),
                    values.getAsDouble(CryptoEntry.COLUMN_PRICE),
                    values.getAsDouble(CryptoEntry.COLUMN_CHANGE_24H)
                ))
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }

        cursor.setNotificationUri(context?.contentResolver, uri)
        return cursor
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        if (values == null) return null
        val matchCode = uriMatcher.match(uri)
        if (matchCode != 1) throw IllegalArgumentException("Unknown URI: $uri")

        cryptoData.add(values)
        context?.contentResolver?.notifyChange(uri, null)

        val id = cryptoData.size
        return Uri.withAppendedPath(CryptoEntry.CONTENT_URI, id.toString())
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<String>?
    ): Int {
        if (values == null) return 0
        val matchCode = uriMatcher.match(uri)
        var updated = 0

        when (matchCode) {
            1 -> {
                for (i in cryptoData.indices) {
                    cryptoData[i] = values
                    updated++
                }
            }
            2 -> {
                val id = uri.lastPathSegment?.toIntOrNull() ?: 0
                val index = id - 1
                if (index in cryptoData.indices) {
                    cryptoData[index] = values
                    updated = 1
                }
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }

        if (updated > 0) {
            context?.contentResolver?.notifyChange(uri, null)
        }
        return updated
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int {
        val matchCode = uriMatcher.match(uri)
        var deleted = 0

        when (matchCode) {
            1 -> {
                deleted = cryptoData.size
                cryptoData.clear()
            }
            2 -> {
                val id = uri.lastPathSegment?.toIntOrNull() ?: 0
                val index = id - 1
                if (index in cryptoData.indices) {
                    cryptoData.removeAt(index)
                    deleted = 1
                }
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }

        if (deleted > 0) {
            context?.contentResolver?.notifyChange(uri, null)
        }
        return deleted
    }

    override fun getType(uri: Uri): String? {
        return when (uriMatcher.match(uri)) {
            1 -> CryptoEntry.CONTENT_LIST_TYPE
            2 -> CryptoEntry.CONTENT_ITEM_TYPE
            else -> null
        }
    }
}