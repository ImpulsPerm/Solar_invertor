# Инструкция по сборке и запуску iOS приложения (Solar Inverter KMP)

Данный документ содержит полное пошаговое руководство по созданию, настройке и запуску iOS-версии мультиплатформенного приложения.

---

## 1. Архитектура iOS модуля

Все UI-компоненты на Compose Multiplatform, бизнес-логика ViewModel, Ktor сетевые запросы и модели данных компилируются из `commonMain` в нативный KMP фреймворк `shared.framework`.

* **Bundle ID (iOS)**: `com.impuls.solar-invertor-kmp`
* **Таргеты в `shared/build.gradle.kts`**: `iosArm64()`, `iosSimulatorArm64()`
* **Нативный HTTP-клиент**: Ktor Darwin (`ktor-client-darwin`)
* **Хранилище токенов**: `IosTokenStorage` (на базе `NSUserDefaults`)
* **Информация об устройстве**: `IosDeviceInfoProvider` (на базе `UIDevice` и `NSBundle`)
* **Мост Push-уведомлений**: `IosPushNotificationBridge` -> `PushNotificationManager`
* **Инициализация Koin**: `IosKoinInit.shared.setup()`
* **Точка входа UI**: `MainViewController()` -> `App()` (`ComposeUIViewController`)

---

## 2. Структура проекта iOS (`iosApp`)

Файлы располагаются в папке [`iosApp/iosApp/`](file:///Users/eduardhaarov/AndroidStudioProjects/Solar_invertor_kmp/iosApp/iosApp/):
* [`iOSApp.swift`](file:///Users/eduardhaarov/AndroidStudioProjects/Solar_invertor_kmp/iosApp/iosApp/iOSApp.swift) — главный файл приложения SwiftUI (`@main`).
* [`AppDelegate.swift`](file:///Users/eduardhaarov/AndroidStudioProjects/Solar_invertor_kmp/iosApp/iosApp/AppDelegate.swift) — обработка жизненного цикла, инициализация Koin (`IosKoinInit.shared.setup()`), регистрация FCM токена и перехват Push-уведомлений.
* [`ComposeView.swift`](file:///Users/eduardhaarov/AndroidStudioProjects/Solar_invertor_kmp/iosApp/iosApp/ComposeView.swift) — SwiftUI обертка для вызова Compose UI контроллера.
* [`ContentView.swift`](file:///Users/eduardhaarov/AndroidStudioProjects/Solar_invertor_kmp/iosApp/iosApp/ContentView.swift) — корневой SwiftUI View.
* [`Info.plist`](file:///Users/eduardhaarov/AndroidStudioProjects/Solar_invertor_kmp/iosApp/iosApp/Info.plist) — файл конфигурации приложения.
* [`GoogleService-Info.plist`](file:///Users/eduardhaarov/AndroidStudioProjects/Solar_invertor_kmp/iosApp/iosApp/GoogleService-Info.plist) — конфиг Firebase Cloud Messaging для iOS.

---

## 3. Пошаговая настройка в Xcode (на macOS)

### Шаг 1: Создание проекта в Xcode
1. В Xcode выберите **File ➔ New ➔ Project...** (шаблон **iOS ➔ App**).
2. Задайте имя продукта `iosApp` (или `MyApp`) и Bundle Identifier: `com.impuls.solar-invertor-kmp`.
3. Замените шаблонный файл `MyApp.swift` (удалив его), чтобы единственный файл с аннотацией `@main` остался `iOSApp.swift`.

### Шаг 2: Добавление Firebase iOS SDK (SPM)
1. Выберите **File ➔ Add Package Dependencies...**
2. Вставьте URL: `https://github.com/firebase/firebase-ios-sdk.git`
3. Отметьте модули **`FirebaseCore`** и **`FirebaseMessaging`** и добавьте их в ваш таргет.

### Шаг 3: Настройка Run Script (Сборка KMP)
В Xcode перейдите в **Target ➔ Build Phases**:
1. Нажмите **`+` ➔ New Run Script Phase**.
2. **Перетащите фазу Run Script на самый верх** (выше `Compile Sources`).
3. Вставьте код вызова Gradle:
   ```bash
   cd "/Users/eduardhaarov/AndroidStudioProjects/Solar_invertor_kmp"
   ./gradlew :shared:embedAndSignAppleFrameworkForXcode
   ```
4. Снимите галочку **Based on dependency analysis**.

### Шаг 4: Отключение песочницы для скриптов (User Script Sandboxing)
В Xcode перейдите в **Target ➔ Build Settings**:
1. Найдите параметр **User Script Sandboxing** (`ENABLE_USER_SCRIPT_SANDBOXING`).
2. Установите значение в **`No`**.

### Шаг 5: Настройка Framework Search Paths
В **Target ➔ Build Settings**:
1. Найдите параметр **Framework Search Paths**.
2. Добавьте абсолютный путь к скомпилированному KMP фреймворку:
   ```text
   /Users/eduardhaarov/AndroidStudioProjects/Solar_invertor_kmp/shared/build/xcode-frameworks/$(CONFIGURATION)/$(EFFECTIVE_PLATFORM_NAME)
   ```

---

## 4. Обязательные ключи в `Info.plist`

Файл [`Info.plist`](file:///Users/eduardhaarov/AndroidStudioProjects/Solar_invertor_kmp/iosApp/iosApp/Info.plist) должен содержать следующие ключи:

1. **Поддержка Compose Multiplatform (120Hz/ProMotion)**:
   ```xml
   <key>CADisableMinimumFrameDurationOnPhone</key>
   <true/>
   ```
2. **Разрешение HTTP-запросов (App Transport Security)**:
   ```xml
   <key>NSAppTransportSecurity</key>
   <dict>
       <key>NSAllowsArbitraryLoads</key>
       <true/>
   </dict>
   ```

---

## 5. Настройка Push-уведомлений (FCM) в iOS

1. Файл `GoogleService-Info.plist` располагается в папке [`iosApp/iosApp/GoogleService-Info.plist`](file:///Users/eduardhaarov/AndroidStudioProjects/Solar_invertor_kmp/iosApp/iosApp/GoogleService-Info.plist).
2. В Xcode откройте **Signing & Capabilities** ➔ нажмите **+ Capability** ➔ добавьте:
   - **Push Notifications**
   - **Background Modes** (отметьте галочками *Remote notifications* и *Background fetch*).
3. Загрузите APNs-ключ (`.p8`) в **Firebase Console ➔ Project Settings ➔ Cloud Messaging ➔ Apple app configuration**.

---

## 6. Сборка и запуск
1. Откройте проект в Xcode.
2. Выберите симулятор (например, `iPhone 16`) или подключенное iOS-устройство.
3. Нажмите `Cmd + R` для сборки и запуска приложения.
