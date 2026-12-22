package com.euforia.app.data.model

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class UserAccount(
    val id: String = UUID.randomUUID().toString(),
    val fullName: String,
    val companyName: String,
    val email: String,
    val passwordHash: String,
    val role: String = "Corporate / Pabrik",
    val createdAt: Long = System.currentTimeMillis(),
    val syncedToFirebase: Boolean = false
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "id" to id,
        "fullName" to fullName,
        "companyName" to companyName,
        "email" to email,
        "role" to role,
        "createdAt" to createdAt,
        "platform" to "android"
    )
}

enum class RetainerTier(
    val id: String,
    val title: String,
    val priceLabel: String,
    val monthlyPriceMillions: Double,
    val badge: String?,
    val description: String,
    val highlight: String
) {
    STARTER_B2B(
        id = "starter_b2b",
        title = "STARTER B2B",
        priceLabel = "Rp6,5 juta",
        monthlyPriceMillions = 6.5,
        badge = null,
        description = "Untuk pabrik yang mulai rutin membuat video K3 dan dokumentasi.",
        highlight = "Event, video dan siaran langsung dalam satu tagihan"
    ),
    GROWTH_INDUSTRIAL(
        id = "growth_industrial",
        title = "GROWTH INDUSTRIAL",
        priceLabel = "Rp8 juta",
        monthlyPriceMillions = 8.0,
        badge = "Acuan proyeksi",
        description = "Konten rutin ditambah live townhall multi kamera.",
        highlight = "Invoice resmi dan faktur pajak, siap jadi vendor pabrik"
    ),
    ENTERPRISE_PARTNER(
        id = "enterprise_partner",
        title = "ENTERPRISE PARTNER",
        priceLabel = "Rp15 juta",
        monthlyPriceMillions = 15.0,
        badge = null,
        description = "Kebutuhan penuh pabrik besar, termasuk company profile 4K.",
        highlight = "Memakai keahlian dan alat yang sudah ada, risikonya rendah"
    )
}

data class RetainerSubscription(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val picName: String,
    val companyName: String,
    val email: String,
    val phone: String,
    val industryCategory: String,
    val tierId: String,
    val tierTitle: String,
    val monthlyPriceMillions: Double,
    val contractMonths: Int = 1,
    val monthlyVideoQuota: Int = 4,
    val includeTaxInvoice: Boolean = true,
    val includeLiveTownhall: Boolean = false,
    val kickoffSchedule: String = "Awal Bulan Depan",
    val notes: String = "",
    val status: String = "Active (1-Month Contract)",
    val createdAt: Long = System.currentTimeMillis(),
    val syncedToFirebase: Boolean = false
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "id" to id,
        "userId" to userId,
        "picName" to picName,
        "companyName" to companyName,
        "email" to email,
        "phone" to phone,
        "industryCategory" to industryCategory,
        "tierId" to tierId,
        "tierTitle" to tierTitle,
        "monthlyPriceMillions" to monthlyPriceMillions,
        "contractMonths" to contractMonths,
        "monthlyVideoQuota" to monthlyVideoQuota,
        "includeTaxInvoice" to includeTaxInvoice,
        "includeLiveTownhall" to includeLiveTownhall,
        "kickoffSchedule" to kickoffSchedule,
        "notes" to notes,
        "status" to status,
        "createdAt" to createdAt,
        "platform" to "android"
    )
}

data class EventInquiry(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val email: String,
    val phone: String,
    val eventType: String,
    val eventDate: String,
    val budget: String,
    val notes: String,
    val sourceUrl: String = "https://euforia-website-mocha.vercel.app/contact",
    val createdAt: Long = System.currentTimeMillis(),
    val syncedToFirebase: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("email", email)
        put("phone", phone)
        put("eventType", eventType)
        put("eventDate", eventDate)
        put("budget", budget)
        put("notes", notes)
        put("sourceUrl", sourceUrl)
        put("createdAt", createdAt)
        put("syncedToFirebase", syncedToFirebase)
    }

    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "id" to id,
        "name" to name,
        "email" to email,
        "phone" to phone,
        "eventType" to eventType,
        "eventDate" to eventDate,
        "budget" to budget,
        "notes" to notes,
        "sourceUrl" to sourceUrl,
        "createdAt" to createdAt,
        "platform" to "android"
    )

    companion object {
        fun fromJson(obj: JSONObject): EventInquiry = EventInquiry(
            id = obj.optString("id", UUID.randomUUID().toString()),
            name = obj.optString("name"),
            email = obj.optString("email"),
            phone = obj.optString("phone"),
            eventType = obj.optString("eventType"),
            eventDate = obj.optString("eventDate"),
            budget = obj.optString("budget"),
            notes = obj.optString("notes"),
            sourceUrl = obj.optString("sourceUrl", "https://euforia-website-mocha.vercel.app/contact"),
            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
            syncedToFirebase = obj.optBoolean("syncedToFirebase", false)
        )

        fun listFromJson(raw: String?): List<EventInquiry> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                List(arr.length()) { i -> fromJson(arr.getJSONObject(i)) }
            }.getOrDefault(emptyList())
        }

        fun listToJson(items: List<EventInquiry>): String {
            val arr = JSONArray()
            items.forEach { arr.put(it.toJson()) }
            return arr.toString()
        }
    }
}

data class SavedStudioPlan(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val eventType: String,
    val guestCount: String,
    val venueType: String,
    val summary: String,
    val route: String = "/studio",
    val createdAt: Long = System.currentTimeMillis(),
    val syncedToFirebase: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("eventType", eventType)
        put("guestCount", guestCount)
        put("venueType", venueType)
        put("summary", summary)
        put("route", route)
        put("createdAt", createdAt)
        put("syncedToFirebase", syncedToFirebase)
    }

    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "id" to id,
        "title" to title,
        "eventType" to eventType,
        "guestCount" to guestCount,
        "venueType" to venueType,
        "summary" to summary,
        "route" to route,
        "createdAt" to createdAt,
        "platform" to "android"
    )

    companion object {
        fun fromJson(obj: JSONObject): SavedStudioPlan = SavedStudioPlan(
            id = obj.optString("id", UUID.randomUUID().toString()),
            title = obj.optString("title"),
            eventType = obj.optString("eventType"),
            guestCount = obj.optString("guestCount"),
            venueType = obj.optString("venueType"),
            summary = obj.optString("summary"),
            route = obj.optString("route", "/studio"),
            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
            syncedToFirebase = obj.optBoolean("syncedToFirebase", false)
        )

        fun listFromJson(raw: String?): List<SavedStudioPlan> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                List(arr.length()) { i -> fromJson(arr.getJSONObject(i)) }
            }.getOrDefault(emptyList())
        }

        fun listToJson(items: List<SavedStudioPlan>): String {
            val arr = JSONArray()
            items.forEach { arr.put(it.toJson()) }
            return arr.toString()
        }
    }
}

data class AppNotificationItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val body: String,
    val route: String = "/",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("body", body)
        put("route", route)
        put("timestamp", timestamp)
        put("isRead", isRead)
    }

    companion object {
        fun fromJson(obj: JSONObject): AppNotificationItem = AppNotificationItem(
            id = obj.optString("id", UUID.randomUUID().toString()),
            title = obj.optString("title"),
            body = obj.optString("body"),
            route = obj.optString("route", "/"),
            timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
            isRead = obj.optBoolean("isRead", false)
        )

        fun listFromJson(raw: String?): List<AppNotificationItem> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                List(arr.length()) { i -> fromJson(arr.getJSONObject(i)) }
            }.getOrDefault(emptyList())
        }

        fun listToJson(items: List<AppNotificationItem>): String {
            val arr = JSONArray()
            items.forEach { arr.put(it.toJson()) }
            return arr.toString()
        }
    }
}
