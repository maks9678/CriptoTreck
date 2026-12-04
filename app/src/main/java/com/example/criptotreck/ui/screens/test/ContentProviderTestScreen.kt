package com.example.criptotreck.ui.screens.test

import android.content.ContentResolver
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.criptotreck.provider.CryptoContract.CryptoEntry
import com.example.criptotreck.ui.theme.CriptoTreckTheme
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentProviderTestScreen() {
    val context = LocalContext.current
    val resolver: ContentResolver = context.contentResolver
    val cryptoUri = CryptoEntry.CONTENT_URI

    var items by remember { mutableStateOf<List<String>>(emptyList()) }
    var count by remember { mutableStateOf(0) }

    fun loadFromProvider() {
        val cursor: Cursor? = resolver.query(
           cryptoUri,
            arrayOf(CryptoEntry._ID, CryptoEntry.COLUMN_SYMBOL, CryptoEntry.COLUMN_NAME, CryptoEntry.COLUMN_PRICE),
            null,
            null,
            null
        )

        val list = mutableListOf<String>()
        if (cursor != null) {
            while (cursor.moveToNext()) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(CryptoEntry._ID))
                val symbol = cursor.getString(cursor.getColumnIndexOrThrow(CryptoEntry.COLUMN_SYMBOL))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(CryptoEntry.COLUMN_NAME))
                val price = cursor.getDouble(cursor.getColumnIndexOrThrow(CryptoEntry.COLUMN_PRICE))
                list.add("$id. $name ($symbol): $$price")
            }
            cursor.close()
        }
        items = list
        count = list.size
    }

    fun insertTestCoin() {
        val values = ContentValues().apply {
            put(CryptoEntry.COLUMN_SYMBOL, "TEST")
            put(CryptoEntry.COLUMN_NAME, "TestCoin")
            put(CryptoEntry.COLUMN_PRICE, 1.23)
            put(CryptoEntry.COLUMN_CHANGE_24H, 0.5)
        }
        val newUri: Uri? = resolver.insert(cryptoUri, values)
        if (newUri != null) {
            loadFromProvider()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "ContentProvider") },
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
            Button(onClick = { loadFromProvider() }) {
                Text(text = "Загрузить криптовалюты из ContentProvider")
            }

            Button(onClick = { insertTestCoin() }) {
                Text(text = "Добавить тестовую монету")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Количество записей: $count",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                items.forEach { item ->
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (items.isEmpty()) {
                    Text(
                        text = "Нет данных. Нажмите 'Загрузить криптовалюты из ContentProvider'",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Что такое ContentProvider?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ContentProvider управляет общим доступом к данным.\n" +
                            "1. Реализует query, insert, update, delete, getType.\n" +
                            "2. Доступ через ContentResolver и URI (content://authority/path).\n" +
                            "3. Требует регистрации в AndroidManifest.xml с android:authorities.\n" +
                            "4. Доступ можно ограничить через android:exported и permissions.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}