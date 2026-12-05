# CriptoTreck

Учебный Android-проект: трекер криптовалют на Jetpack Compose.

## Что делает
- Показывает курсы криптовалют (Binance REST API)
- Новости крипторынка с фильтрацией по категориям
- Интерактивные графики (WebSocket + симулятор)
- Чат с Gemini AI
- Фоновый сервис (симуляция майнинга)

## Стек
Kotlin, Jetpack Compose, Material 3, Retrofit, OkHttp, kotlinx.serialization, ViewModel + StateFlow

## Как запустить
1. Откройте проект в Android Studio
2. Создайте файл `local.properties` в корне проекта:
   ```properties
   GEMINI_API_KEY=ВАШ_КЛЮЧ_ИЗ_GOOGLE_AI_STUDIO
   ```
3. Запустите на эмуляторе или устройстве (API 24+)

## Статус
Учебный проект, находится в доработке.