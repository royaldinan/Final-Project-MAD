package com.euforia.app.notifications

import com.euforia.app.data.firebase.EuforiaFirebaseManager
import com.euforia.app.data.model.AppNotificationItem
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class EuforiaMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        EuforiaFirebaseManager.registerDeviceToken(applicationContext, token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title ?: message.data["title"] ?: "EUFORIA"
        val body = message.notification?.body ?: message.data["body"] ?: "Pembaruan baru tersedia."
        val route = message.data["route"] ?: "/"

        EuforiaFirebaseManager.saveNotification(
            applicationContext,
            AppNotificationItem(
                title = title,
                body = body,
                route = route,
                isRead = false
            )
        )

        EuforiaNotificationHelper.showNotification(
            context = applicationContext,
            title = title,
            body = body,
            route = route
        )
    }
}
