# Solar Inverter KMP (Солнечные Инверторы)

Современное кроссплатформенное мобильное приложение на **Kotlin Multiplatform (KMP)** и **Compose Multiplatform** для мониторинга, управления и аналитики солнечных фотоэлектрических инверторов, аккумуляторных батарей, генераторов и метеостанций. Поддерживает **Android**, **iOS**, **Web (JS & WasmJs)**.

---

## 🚀 Основные возможности

### 📡 Телеметрия в реальном времени (Server-Sent Events / SSE)
- **Потоковая передача данных (Live Telemetry)**: мгновенная передача данных с сервера через протокол HTTP SSE (`GET /api/live/stream/{inverterId}`). Каждое событие `event: power-flow` от инвертора моментально обновляет показатели мощности на экране без перезагрузки или постоянного опроса.
- **Интерактивная диаграмма перетоков энергии (Power Flow)**: векторное отображение направления движения электроэнергии в макете 3x2 между Фотомодулями (PV), Сетью, Инвертором, Аккумулятором (АКБ) и Нагрузкой с динамической анимацией линий.

### ☀️ Дашборд и аналитика (Home Screen & Dashboard)
- **Подробный дашборд инвертора (Dashboard)**: показ параметров `[DC]` (входное напряжение/ток по цепям PV) и `[AC]` (выходное напряжение, частота, ток, активная и реактивная мощность) с выравниванием и поддержкой многострочных заголовков.
- **Отслеживание статуса генератора**: отображение текущего состояния (работает/выключен), мощности в ваттах (`1800 Вт`), а при отключении — прямое форматированное отображение времени выключения (`hh:mm DD-MM-YYYY`).
- **Метеоданные**: отображение привязанных пользовательских гидрометрических метеостанций или автоматический показ температуры воздуха из погодного фоллбэка (`weatherData`).

### ⚙️ Модуль управления инвертором (Inverter Control)
- **Динамическая адаптация под типы инверторов**:
  - Для сетевых инверторов **SOFAR** (серия 15…24KTLX-G3) карточки токов АКБ и настройки генератора скрываются, выводятся только лимит отдачи в сеть (`GRID_SELL_LIMIT`) и тумблер `POWER`.
  - Для гибридных инверторов **Deye** отображается полный набор регуляторов.
- **Ручной и автоматический запуск генератора**: обработка 3 физических состояний («Принудительно запущен», «Работает по автозапуску», «Выключен»).
- **Журнал команд и алармов**: унифицированное отображение временных меток всех операций и уведомлений в формате `hh:mm DD-MM-YYYY`.

### 🔔 Кроссплатформенные Push Notifications (FCM, HMS, APNs)
- **Интеллектуальный приоритет пуш-провайдеров**:
  - **FCM (Google Cloud Messaging)**: первичный приоритет на Android с Google Play Services и на iOS через `FirebaseMessaging`.
  - **HMS Push Kit (Huawei Mobile Services)**: автоматическое переключение на службу Huawei для устройств без сервисов Google (Huawei P40/P50/Mate40).
  - **APNs (Apple Push Notification service)**: нативная обработка пуш-уведомлений в iOS с пробросом в общий `PushNotificationManager`.
- **Динамическое определение типа провайдера**: автоматическая идентификация провайдера по сигнатуре ключа или платформе (`PushProvider.FCM`, `PushProvider.HMS`, `PushProvider.APNS`).

---

## 🛠 Технологический стек

- **Язык разработки**: Kotlin 2.1.20 / Swift (iOS обертка)
- **Фреймворк UI**: Compose Multiplatform (Android, iOS, Web JS, WasmJs)
- **Архитектура**: MVVM / MVI + Clean Architecture
- **Внедрение зависимостей**: Koin 4.0.0
- **Сетевой клиент**: Ktor Client (OkHttp под Android, Darwin под iOS)
- **Локальное хранилище**: Jetpack DataStore Preferences Multiplatform / `NSUserDefaults`
- **Форматирование дат**: KotlinX Datetime + [`DateTimeUtils.kt`](file:///D:/studio_progects/solar_invertor_kmp/shared/src/commonMain/kotlin/com/impuls/solar_invertor_kmp/domain/utils/DateTimeUtils.kt)
- **Уведомления**: Firebase Cloud Messaging (FCM), Huawei Push Kit & Apple Push Notification service (APNs)

---

## 📁 Структура проекта

```text
solar_invertor_kmp/
├── androidApp/                       # Android приложение
│   ├── src/main/kotlin/.../
│   │   ├── MainActivity.kt            # Главная Activity, обработка интент-уведомлений
│   │   ├── utils/FcmUtils.kt          # Инициализация FCM и умная маршрутизация пушей
│   │   └── utils/HmsUtils.kt          # Инициализация HMS Core
│   └── assets/agconnect-services.json # Конфигурация Huawei AGConnect
├── iosApp/                           # iOS приложение (SwiftUI)
│   └── iosApp/
│       ├── iOSApp.swift               # Точка входа SwiftUI
│       ├── AppDelegate.swift          # Обработка FCM Push-уведомлений iOS
│       ├── ComposeView.swift          # Обертка ComposeUIViewController
│       └── GoogleService-Info.plist   # Конфигурация Firebase iOS
├── shared/                           # Общий мультиплатформенный модуль (KMP)
│   ├── commonMain/                    # Общий Compose UI, ViewModel, Ktor API, DTO
│   ├── androidMain/                   # Нативная реализация Android (AndroidTokenStorage, DeviceInfo)
│   └── iosMain/                       # Нативная реализация iOS (IosTokenStorage, IosDeviceInfoProvider)
├── docs/                             # Документация (android-live-sse.md, ios-app-setup.md)
├── download_install/                 # Модуль автообновления приложения
└── gradle/libs.versions.toml         # Version Catalog зависимостей
```

---

## 🛠 Сборка и запуск

### Android:
- **Сборка Debug APK**:
  ```bash
  ./gradlew :androidApp:assembleDebug
  ```
- **Сборка Release APK**:
  ```bash
  ./gradlew :androidApp:assembleRelease
  ```

### iOS:
- Подробная инструкция по сборке в Xcode приведена в [`docs/ios-app-setup.md`](file:///D:/studio_progects/solar_invertor_kmp/docs/ios-app-setup.md).

---

## 📱 Версионирование

Текущая версия приложения: **`1.010`** (настраивается в [`androidApp/build.gradle.kts`](file:///D:/studio_progects/solar_invertor_kmp/androidApp/build.gradle.kts)).
