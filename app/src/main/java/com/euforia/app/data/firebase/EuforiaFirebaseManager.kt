package com.euforia.app.data.firebase

import android.content.Context
import com.euforia.app.BuildConfig
import com.euforia.app.data.local.EuforiaDatabaseHelper
import com.euforia.app.data.model.AppNotificationItem
import com.euforia.app.data.model.EventInquiry
import com.euforia.app.data.model.RetainerSubscription
import com.euforia.app.data.model.SavedStudioPlan
import com.euforia.app.data.model.UserAccount
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import java.security.MessageDigest

/**
 * Central data & Firebase sync manager for EUFORIA.
 *
 * Uses local SQLite (EuforiaDatabaseHelper) as an offline-first database
 * and automatically syncs users, 1-month retainer subscriptions, inquiries,
 * Live Studio plans, and FCM device tokens to Cloud Firestore when
 * app/google-services.json is configured.
 */
object EuforiaFirebaseManager {

    private const val PREFS_NAME = "euforia_firebase_store"
    private const val KEY_NOTIFICATIONS = "notifications_json"
    private const val KEY_FCM_TOKEN = "fcm_token"
    private const val KEY_ACTIVE_USER_EMAIL = "active_user_email"
    private const val KEY_GUEST_MODE = "guest_mode"

    private const val COLLECTION_USERS = "users"
    private const val COLLECTION_SUBSCRIPTIONS = "subscriptions"
    private const val COLLECTION_INQUIRIES = "inquiries"
    private const val COLLECTION_PLANS = "studio_plans"
    private const val COLLECTION_DEVICE_TOKENS = "device_tokens"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun db(context: Context): EuforiaDatabaseHelper =
        EuforiaDatabaseHelper.getInstance(context)

    fun hashPassword(raw: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun isFirebaseConfigured(context: Context): Boolean {
        return runCatching {
            val appCtx = context.applicationContext
            if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
                true
            } else {
                FirebaseApp.initializeApp(appCtx) != null
            }
        }.getOrDefault(false)
    }

    fun initializeAndSync(context: Context) {
        if (!isFirebaseConfigured(context)) return

        runCatching {
            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                if (!token.isNullOrBlank()) {
                    registerDeviceToken(context, token)
                }
            }
        }
        syncPendingData(context)
    }

    // --- User Authentication & Session (SQLite + Firebase Auth/Firestore) ---

    fun getCurrentUser(context: Context): UserAccount? {
        val email = prefs(context).getString(KEY_ACTIVE_USER_EMAIL, null) ?: return null
        return db(context).findUserByEmail(email)
    }

    fun isGuestMode(context: Context): Boolean =
        prefs(context).getBoolean(KEY_GUEST_MODE, false)

    fun isLoggedInOrGuest(context: Context): Boolean =
        getCurrentUser(context) != null || isGuestMode(context)

    fun continueAsGuest(context: Context) {
        prefs(context).edit()
            .putBoolean(KEY_GUEST_MODE, true)
            .remove(KEY_ACTIVE_USER_EMAIL)
            .apply()
    }

    fun logout(context: Context) {
        prefs(context).edit()
            .remove(KEY_ACTIVE_USER_EMAIL)
            .putBoolean(KEY_GUEST_MODE, false)
            .apply()
        if (isFirebaseConfigured(context)) {
            runCatching { FirebaseAuth.getInstance().signOut() }
        }
    }

    fun registerUser(
        context: Context,
        fullName: String,
        companyName: String,
        email: String,
        password: String,
        role: String,
        onResult: (success: Boolean, message: String, user: UserAccount?) -> Unit
    ) {
        val normalizedEmail = email.lowercase().trim()
        val existing = db(context).findUserByEmail(normalizedEmail)
        if (existing != null) {
            onResult(false, "Email sudah terdaftar. Silakan masuk.", null)
            return
        }

        val user = UserAccount(
            fullName = fullName.trim(),
            companyName = companyName.trim(),
            email = normalizedEmail,
            passwordHash = hashPassword(password),
            role = role
        )
        db(context).upsertUser(user)
        prefs(context).edit()
            .putString(KEY_ACTIVE_USER_EMAIL, normalizedEmail)
            .putBoolean(KEY_GUEST_MODE, false)
            .apply()

        if (!isFirebaseConfigured(context)) {
            onResult(true, "Akun terdaftar di SQLite lokal (siap sinkron ke Firebase).", user)
            return
        }

        runCatching {
            FirebaseAuth.getInstance()
                .createUserWithEmailAndPassword(normalizedEmail, password)
                .addOnCompleteListener {
                    FirebaseFirestore.getInstance()
                        .collection(COLLECTION_USERS)
                        .document(user.id)
                        .set(user.toFirestoreMap())
                        .addOnSuccessListener {
                            db(context).markUserSynced(user.id)
                            onResult(true, "Akun berhasil dibuat & tersinkron ke Firebase.", user.copy(syncedToFirebase = true))
                        }
                        .addOnFailureListener {
                            onResult(true, "Akun tersimpan di SQLite lokal.", user)
                        }
                }
        }.onFailure {
            onResult(true, "Akun tersimpan di SQLite lokal.", user)
        }
    }

    fun loginUser(
        context: Context,
        email: String,
        password: String,
        onResult: (success: Boolean, message: String, user: UserAccount?) -> Unit
    ) {
        val normalizedEmail = email.lowercase().trim()
        val localUser = db(context).findUserByEmail(normalizedEmail)
        val hashed = hashPassword(password)

        if (localUser != null && localUser.passwordHash == hashed) {
            prefs(context).edit()
                .putString(KEY_ACTIVE_USER_EMAIL, normalizedEmail)
                .putBoolean(KEY_GUEST_MODE, false)
                .apply()
            if (isFirebaseConfigured(context)) {
                runCatching {
                    FirebaseAuth.getInstance().signInWithEmailAndPassword(normalizedEmail, password)
                }
            }
            onResult(true, "Berhasil masuk sebagai ${localUser.fullName}.", localUser)
            return
        }

        if (isFirebaseConfigured(context)) {
            runCatching {
                FirebaseAuth.getInstance()
                    .signInWithEmailAndPassword(normalizedEmail, password)
                    .addOnSuccessListener {
                        val syncedUser = localUser ?: UserAccount(
                            fullName = normalizedEmail.substringBefore("@"),
                            companyName = "EUFORIA Partner",
                            email = normalizedEmail,
                            passwordHash = hashed,
                            syncedToFirebase = true
                        ).also { db(context).upsertUser(it) }
                        prefs(context).edit()
                            .putString(KEY_ACTIVE_USER_EMAIL, normalizedEmail)
                            .putBoolean(KEY_GUEST_MODE, false)
                            .apply()
                        onResult(true, "Berhasil masuk via Firebase.", syncedUser)
                    }
                    .addOnFailureListener {
                        onResult(false, "Email atau password tidak sesuai.", null)
                    }
                return
            }
        }

        onResult(false, "Email atau password tidak sesuai.", null)
    }

    // --- Corporate Media Retainer Subscriptions (1-Month Contract) ---

    fun getSubscriptions(context: Context): List<RetainerSubscription> =
        db(context).getAllSubscriptions()

    fun saveSubscription(
        context: Context,
        subscription: RetainerSubscription,
        onComplete: (syncedToCloud: Boolean) -> Unit = {}
    ) {
        db(context).upsertSubscription(subscription)
        if (!isFirebaseConfigured(context)) {
            onComplete(false)
            return
        }

        runCatching {
            FirebaseFirestore.getInstance()
                .collection(COLLECTION_SUBSCRIPTIONS)
                .document(subscription.id)
                .set(subscription.toFirestoreMap())
                .addOnSuccessListener {
                    db(context).markSubscriptionSynced(subscription.id)
                    onComplete(true)
                }
                .addOnFailureListener {
                    onComplete(false)
                }
        }.onFailure {
            onComplete(false)
        }
    }

    // --- Device Tokens ---

    fun registerDeviceToken(context: Context, token: String) {
        prefs(context).edit().putString(KEY_FCM_TOKEN, token).apply()
        if (!isFirebaseConfigured(context)) return

        runCatching {
            val data = mapOf(
                "token" to token,
                "platform" to "android",
                "appVersion" to BuildConfig.VERSION_NAME,
                "updatedAt" to System.currentTimeMillis()
            )
            FirebaseFirestore.getInstance()
                .collection(COLLECTION_DEVICE_TOKENS)
                .document(token)
                .set(data)
        }
    }

    // --- Inquiries ---

    fun getInquiries(context: Context): List<EventInquiry> =
        db(context).getAllInquiries()

    fun saveInquiry(
        context: Context,
        inquiry: EventInquiry,
        onComplete: (syncedToCloud: Boolean) -> Unit = {}
    ) {
        db(context).upsertInquiry(inquiry)

        if (!isFirebaseConfigured(context)) {
            onComplete(false)
            return
        }

        runCatching {
            FirebaseFirestore.getInstance()
                .collection(COLLECTION_INQUIRIES)
                .document(inquiry.id)
                .set(inquiry.toFirestoreMap())
                .addOnSuccessListener {
                    db(context).markInquirySynced(inquiry.id)
                    onComplete(true)
                }
                .addOnFailureListener {
                    onComplete(false)
                }
        }.onFailure {
            onComplete(false)
        }
    }

    // --- Live Studio Plans ---

    fun getStudioPlans(context: Context): List<SavedStudioPlan> =
        db(context).getAllStudioPlans()

    fun saveStudioPlan(
        context: Context,
        plan: SavedStudioPlan,
        onComplete: (syncedToCloud: Boolean) -> Unit = {}
    ) {
        db(context).upsertStudioPlan(plan)

        if (!isFirebaseConfigured(context)) {
            onComplete(false)
            return
        }

        runCatching {
            FirebaseFirestore.getInstance()
                .collection(COLLECTION_PLANS)
                .document(plan.id)
                .set(plan.toFirestoreMap())
                .addOnSuccessListener {
                    db(context).markStudioPlanSynced(plan.id)
                    onComplete(true)
                }
                .addOnFailureListener {
                    onComplete(false)
                }
        }.onFailure {
            onComplete(false)
        }
    }

    fun deleteStudioPlan(context: Context, id: String) {
        db(context).deleteStudioPlan(id)
        if (isFirebaseConfigured(context)) {
            runCatching {
                FirebaseFirestore.getInstance()
                    .collection(COLLECTION_PLANS)
                    .document(id)
                    .delete()
            }
        }
    }

    fun syncPendingData(context: Context, onFinished: (Int) -> Unit = {}) {
        if (!isFirebaseConfigured(context)) {
            onFinished(0)
            return
        }
        var syncedCount = 0
        val firestore = runCatching { FirebaseFirestore.getInstance() }.getOrNull() ?: run {
            onFinished(0)
            return
        }

        db(context).getUnsyncedUsers().forEach { user ->
            firestore.collection(COLLECTION_USERS)
                .document(user.id)
                .set(user.toFirestoreMap())
                .addOnSuccessListener {
                    db(context).markUserSynced(user.id)
                    syncedCount++
                }
        }

        getSubscriptions(context).filter { !it.syncedToFirebase }.forEach { sub ->
            firestore.collection(COLLECTION_SUBSCRIPTIONS)
                .document(sub.id)
                .set(sub.toFirestoreMap())
                .addOnSuccessListener {
                    db(context).markSubscriptionSynced(sub.id)
                    syncedCount++
                }
        }

        getInquiries(context).filter { !it.syncedToFirebase }.forEach { inquiry ->
            firestore.collection(COLLECTION_INQUIRIES)
                .document(inquiry.id)
                .set(inquiry.toFirestoreMap())
                .addOnSuccessListener {
                    db(context).markInquirySynced(inquiry.id)
                    syncedCount++
                }
        }

        getStudioPlans(context).filter { !it.syncedToFirebase }.forEach { plan ->
            firestore.collection(COLLECTION_PLANS)
                .document(plan.id)
                .set(plan.toFirestoreMap())
                .addOnSuccessListener {
                    db(context).markStudioPlanSynced(plan.id)
                    syncedCount++
                }
        }
        onFinished(syncedCount)
    }

    // --- Notifications ---

    fun getNotifications(context: Context): List<AppNotificationItem> {
        val stored = AppNotificationItem.listFromJson(prefs(context).getString(KEY_NOTIFICATIONS, null))
        if (stored.isNotEmpty()) return stored

        val welcome = listOf(
            AppNotificationItem(
                id = "welcome_euforia",
                title = "Selamat datang di EUFORIA",
                body = "Jelajahi portofolio, Live Studio, dan Paket Retainer Kontrak 1 Bulan untuk pabrik & korporasi.",
                route = "/studio",
                isRead = false
            )
        )
        prefs(context).edit().putString(KEY_NOTIFICATIONS, AppNotificationItem.listToJson(welcome)).apply()
        return welcome
    }

    fun saveNotification(context: Context, item: AppNotificationItem) {
        val current = getNotifications(context).toMutableList()
        current.removeAll { it.id == item.id }
        current.add(0, item)
        prefs(context).edit().putString(KEY_NOTIFICATIONS, AppNotificationItem.listToJson(current.take(50))).apply()
    }

    fun markAllNotificationsRead(context: Context) {
        val updated = getNotifications(context).map { it.copy(isRead = true) }
        prefs(context).edit().putString(KEY_NOTIFICATIONS, AppNotificationItem.listToJson(updated)).apply()
    }

    fun unreadNotificationCount(context: Context): Int =
        getNotifications(context).count { !it.isRead }
}
