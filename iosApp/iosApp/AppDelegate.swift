import UIKit
import UserNotifications
import FirebaseCore
import FirebaseMessaging
import shared

class AppDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate, MessagingDelegate {

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        // Инициализация Koin для iOS
        IosKoinInit.shared.setup()

        // Инициализация Firebase (если есть файл GoogleService-Info.plist)
        if Bundle.main.path(forResource: "GoogleService-Info", ofType: "plist") != nil {
            FirebaseApp.configure()
            Messaging.messaging().delegate = self
        }

        // Запрос разрешений на push-уведомления
        UNUserNotificationCenter.current().delegate = self
        let authOptions: UNAuthorizationOptions = [.alert, .badge, .sound]
        UNUserNotificationCenter.current().requestAuthorization(options: authOptions) { _, _ in }

        application.registerForRemoteNotifications()

        return true
    }

    // Регистрация FCM токена
    func messaging(_ messaging: Messaging, didReceiveRegistrationToken fcmToken: String?) {
        if let token = fcmToken, !token.isEmpty {
            print("iOS FCM Token: \(token)")
        }
    }

    // Обработка входящего Push-уведомления во время работы приложения
    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        let userInfo = notification.request.content.userInfo
        let title = notification.request.content.title
        let body = notification.request.content.body
        let type = userInfo["type"] as? String ?? ""
        let inverterId = userInfo["inverterId"] as? String ?? userInfo["inverter_id"] as? String

        // Передача уведомления в общий Kotlin слой
        IosPushNotificationBridge.shared.handleRemoteNotification(
            title: title,
            body: body,
            type: type,
            inverterId: inverterId
        )

        completionHandler([.banner, .sound, .badge])
    }

    // Обработка клика по Push-уведомлению
    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse,
        withCompletionHandler completionHandler: @escaping () -> Void
    ) {
        let userInfo = response.notification.request.content.userInfo
        let title = response.notification.request.content.title
        let body = response.notification.request.content.body
        let type = userInfo["type"] as? String ?? ""
        let inverterId = userInfo["inverterId"] as? String ?? userInfo["inverter_id"] as? String

        IosPushNotificationBridge.shared.handleRemoteNotification(
            title: title,
            body: body,
            type: type,
            inverterId: inverterId
        )

        completionHandler()
    }
}
