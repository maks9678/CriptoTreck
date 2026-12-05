package com.example.criptotreck.ui.screens.test

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.criptotreck.ui.theme.CriptoTreckTheme

/**
 * TestScreen — главный экран раздела тестов.
 * Содержит кнопки для перехода к конкретным примерам:
 *   - ServiceTestScreen — Started Service + Bound Service
 *   - BroadcastTestScreen — BroadcastReceiver (статический + динамический)
 *   - ContentProviderTestScreen — ContentProvider + ContentResolver
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestScreen() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Изучение Android компонентов") },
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
                text = "Выберите компонент для изучения:",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = { /* навигация к ServiceTestScreen будет через Activity */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                ) {
                    Text(text = "Сервисы (Service)", fontWeight = FontWeight.Bold)
                    Text(text = "Started + Bound Service примеры", style = MaterialTheme.typography.bodySmall)
                }
            }

            Button(
                onClick = { /* навигация к BroadcastTestScreen */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                ) {
                    Text(text = "BroadcastReceiver", fontWeight = FontWeight.Bold)
                    Text(text = "Статический и динамический ресивер", style = MaterialTheme.typography.bodySmall)
                }
            }

            Button(
                onClick = { /* навигация к ContentProviderTestScreen */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                ) {
                    Text(text = "ContentProvider", fontWeight = FontWeight.Bold)
                    Text(text = "ContentResolver, query, insert", style = MaterialTheme.typography.bodySmall)
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Как запустить тесты:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Каждый компонент вынесен в отдельное Activity. " +
                            "Используйте навигацию в MainActivity (вкладка 'Тесты') или запускайте Activity напрямую.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}