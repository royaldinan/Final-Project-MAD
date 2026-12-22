package com.euforia.app.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.euforia.app.data.model.EventInquiry
import com.euforia.app.data.model.RetainerSubscription
import com.euforia.app.data.model.SavedStudioPlan
import com.euforia.app.data.model.UserAccount

/**
 * Local SQLite database for EUFORIA.
 * Stores users, 1-month retainer subscriptions, event inquiries, and Live Studio plans
 * offline-first, with sync flags for Cloud Firestore.
 */
class EuforiaDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE users (
                id TEXT PRIMARY KEY,
                full_name TEXT NOT NULL,
                company_name TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                synced_to_firebase INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE subscriptions (
                id TEXT PRIMARY KEY,
                user_id TEXT NOT NULL,
                pic_name TEXT NOT NULL,
                company_name TEXT NOT NULL,
                email TEXT NOT NULL,
                phone TEXT NOT NULL,
                industry_category TEXT NOT NULL,
                tier_id TEXT NOT NULL,
                tier_title TEXT NOT NULL,
                monthly_price_millions REAL NOT NULL,
                contract_months INTEGER NOT NULL,
                monthly_video_quota INTEGER NOT NULL,
                include_tax_invoice INTEGER NOT NULL,
                include_live_townhall INTEGER NOT NULL,
                kickoff_schedule TEXT NOT NULL,
                notes TEXT NOT NULL,
                status TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                synced_to_firebase INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE inquiries (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                email TEXT NOT NULL,
                phone TEXT NOT NULL,
                event_type TEXT NOT NULL,
                event_date TEXT NOT NULL,
                budget TEXT NOT NULL,
                notes TEXT NOT NULL,
                source_url TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                synced_to_firebase INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE studio_plans (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                event_type TEXT NOT NULL,
                guest_count TEXT NOT NULL,
                venue_type TEXT NOT NULL,
                summary TEXT NOT NULL,
                route TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                synced_to_firebase INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS users")
        db.execSQL("DROP TABLE IF EXISTS subscriptions")
        db.execSQL("DROP TABLE IF EXISTS inquiries")
        db.execSQL("DROP TABLE IF EXISTS studio_plans")
        onCreate(db)
    }

    // --- Users ---

    fun upsertUser(user: UserAccount) {
        val values = ContentValues().apply {
            put("id", user.id)
            put("full_name", user.fullName)
            put("company_name", user.companyName)
            put("email", user.email.lowercase().trim())
            put("password_hash", user.passwordHash)
            put("role", user.role)
            put("created_at", user.createdAt)
            put("synced_to_firebase", if (user.syncedToFirebase) 1 else 0)
        }
        writableDatabase.insertWithOnConflict("users", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun findUserByEmail(email: String): UserAccount? {
        val cursor = readableDatabase.query(
            "users",
            null,
            "email = ?",
            arrayOf(email.lowercase().trim()),
            null,
            null,
            null
        )
        return cursor.use {
            if (it.moveToFirst()) {
                UserAccount(
                    id = it.getString(it.getColumnIndexOrThrow("id")),
                    fullName = it.getString(it.getColumnIndexOrThrow("full_name")),
                    companyName = it.getString(it.getColumnIndexOrThrow("company_name")),
                    email = it.getString(it.getColumnIndexOrThrow("email")),
                    passwordHash = it.getString(it.getColumnIndexOrThrow("password_hash")),
                    role = it.getString(it.getColumnIndexOrThrow("role")),
                    createdAt = it.getLong(it.getColumnIndexOrThrow("created_at")),
                    syncedToFirebase = it.getInt(it.getColumnIndexOrThrow("synced_to_firebase")) == 1
                )
            } else {
                null
            }
        }
    }

    fun getUnsyncedUsers(): List<UserAccount> {
        val list = mutableListOf<UserAccount>()
        val cursor = readableDatabase.query("users", null, "synced_to_firebase = 0", null, null, null, null)
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    UserAccount(
                        id = it.getString(it.getColumnIndexOrThrow("id")),
                        fullName = it.getString(it.getColumnIndexOrThrow("full_name")),
                        companyName = it.getString(it.getColumnIndexOrThrow("company_name")),
                        email = it.getString(it.getColumnIndexOrThrow("email")),
                        passwordHash = it.getString(it.getColumnIndexOrThrow("password_hash")),
                        role = it.getString(it.getColumnIndexOrThrow("role")),
                        createdAt = it.getLong(it.getColumnIndexOrThrow("created_at")),
                        syncedToFirebase = false
                    )
                )
            }
        }
        return list
    }

    fun markUserSynced(id: String) {
        val values = ContentValues().apply { put("synced_to_firebase", 1) }
        writableDatabase.update("users", values, "id = ?", arrayOf(id))
    }

    // --- Subscriptions ---

    fun upsertSubscription(sub: RetainerSubscription) {
        val values = ContentValues().apply {
            put("id", sub.id)
            put("user_id", sub.userId)
            put("pic_name", sub.picName)
            put("company_name", sub.companyName)
            put("email", sub.email)
            put("phone", sub.phone)
            put("industry_category", sub.industryCategory)
            put("tier_id", sub.tierId)
            put("tier_title", sub.tierTitle)
            put("monthly_price_millions", sub.monthlyPriceMillions)
            put("contract_months", sub.contractMonths)
            put("monthly_video_quota", sub.monthlyVideoQuota)
            put("include_tax_invoice", if (sub.includeTaxInvoice) 1 else 0)
            put("include_live_townhall", if (sub.includeLiveTownhall) 1 else 0)
            put("kickoff_schedule", sub.kickoffSchedule)
            put("notes", sub.notes)
            put("status", sub.status)
            put("created_at", sub.createdAt)
            put("synced_to_firebase", if (sub.syncedToFirebase) 1 else 0)
        }
        writableDatabase.insertWithOnConflict("subscriptions", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getAllSubscriptions(): List<RetainerSubscription> {
        val list = mutableListOf<RetainerSubscription>()
        val cursor = readableDatabase.query("subscriptions", null, null, null, null, null, "created_at DESC")
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    RetainerSubscription(
                        id = it.getString(it.getColumnIndexOrThrow("id")),
                        userId = it.getString(it.getColumnIndexOrThrow("user_id")),
                        picName = it.getString(it.getColumnIndexOrThrow("pic_name")),
                        companyName = it.getString(it.getColumnIndexOrThrow("company_name")),
                        email = it.getString(it.getColumnIndexOrThrow("email")),
                        phone = it.getString(it.getColumnIndexOrThrow("phone")),
                        industryCategory = it.getString(it.getColumnIndexOrThrow("industry_category")),
                        tierId = it.getString(it.getColumnIndexOrThrow("tier_id")),
                        tierTitle = it.getString(it.getColumnIndexOrThrow("tier_title")),
                        monthlyPriceMillions = it.getDouble(it.getColumnIndexOrThrow("monthly_price_millions")),
                        contractMonths = it.getInt(it.getColumnIndexOrThrow("contract_months")),
                        monthlyVideoQuota = it.getInt(it.getColumnIndexOrThrow("monthly_video_quota")),
                        includeTaxInvoice = it.getInt(it.getColumnIndexOrThrow("include_tax_invoice")) == 1,
                        includeLiveTownhall = it.getInt(it.getColumnIndexOrThrow("include_live_townhall")) == 1,
                        kickoffSchedule = it.getString(it.getColumnIndexOrThrow("kickoff_schedule")),
                        notes = it.getString(it.getColumnIndexOrThrow("notes")),
                        status = it.getString(it.getColumnIndexOrThrow("status")),
                        createdAt = it.getLong(it.getColumnIndexOrThrow("created_at")),
                        syncedToFirebase = it.getInt(it.getColumnIndexOrThrow("synced_to_firebase")) == 1
                    )
                )
            }
        }
        return list
    }

    fun markSubscriptionSynced(id: String) {
        val values = ContentValues().apply { put("synced_to_firebase", 1) }
        writableDatabase.update("subscriptions", values, "id = ?", arrayOf(id))
    }

    // --- Inquiries ---

    fun upsertInquiry(item: EventInquiry) {
        val values = ContentValues().apply {
            put("id", item.id)
            put("name", item.name)
            put("email", item.email)
            put("phone", item.phone)
            put("event_type", item.eventType)
            put("event_date", item.eventDate)
            put("budget", item.budget)
            put("notes", item.notes)
            put("source_url", item.sourceUrl)
            put("created_at", item.createdAt)
            put("synced_to_firebase", if (item.syncedToFirebase) 1 else 0)
        }
        writableDatabase.insertWithOnConflict("inquiries", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getAllInquiries(): List<EventInquiry> {
        val list = mutableListOf<EventInquiry>()
        val cursor = readableDatabase.query("inquiries", null, null, null, null, null, "created_at DESC")
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    EventInquiry(
                        id = it.getString(it.getColumnIndexOrThrow("id")),
                        name = it.getString(it.getColumnIndexOrThrow("name")),
                        email = it.getString(it.getColumnIndexOrThrow("email")),
                        phone = it.getString(it.getColumnIndexOrThrow("phone")),
                        eventType = it.getString(it.getColumnIndexOrThrow("event_type")),
                        eventDate = it.getString(it.getColumnIndexOrThrow("event_date")),
                        budget = it.getString(it.getColumnIndexOrThrow("budget")),
                        notes = it.getString(it.getColumnIndexOrThrow("notes")),
                        sourceUrl = it.getString(it.getColumnIndexOrThrow("source_url")),
                        createdAt = it.getLong(it.getColumnIndexOrThrow("created_at")),
                        syncedToFirebase = it.getInt(it.getColumnIndexOrThrow("synced_to_firebase")) == 1
                    )
                )
            }
        }
        return list
    }

    fun markInquirySynced(id: String) {
        val values = ContentValues().apply { put("synced_to_firebase", 1) }
        writableDatabase.update("inquiries", values, "id = ?", arrayOf(id))
    }

    // --- Studio Plans ---

    fun upsertStudioPlan(plan: SavedStudioPlan) {
        val values = ContentValues().apply {
            put("id", plan.id)
            put("title", plan.title)
            put("event_type", plan.eventType)
            put("guest_count", plan.guestCount)
            put("venue_type", plan.venueType)
            put("summary", plan.summary)
            put("route", plan.route)
            put("created_at", plan.createdAt)
            put("synced_to_firebase", if (plan.syncedToFirebase) 1 else 0)
        }
        writableDatabase.insertWithOnConflict("studio_plans", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getAllStudioPlans(): List<SavedStudioPlan> {
        val list = mutableListOf<SavedStudioPlan>()
        val cursor = readableDatabase.query("studio_plans", null, null, null, null, null, "created_at DESC")
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    SavedStudioPlan(
                        id = it.getString(it.getColumnIndexOrThrow("id")),
                        title = it.getString(it.getColumnIndexOrThrow("title")),
                        eventType = it.getString(it.getColumnIndexOrThrow("event_type")),
                        guestCount = it.getString(it.getColumnIndexOrThrow("guest_count")),
                        venueType = it.getString(it.getColumnIndexOrThrow("venue_type")),
                        summary = it.getString(it.getColumnIndexOrThrow("summary")),
                        route = it.getString(it.getColumnIndexOrThrow("route")),
                        createdAt = it.getLong(it.getColumnIndexOrThrow("created_at")),
                        syncedToFirebase = it.getInt(it.getColumnIndexOrThrow("synced_to_firebase")) == 1
                    )
                )
            }
        }
        return list
    }

    fun deleteStudioPlan(id: String) {
        writableDatabase.delete("studio_plans", "id = ?", arrayOf(id))
    }

    fun markStudioPlanSynced(id: String) {
        val values = ContentValues().apply { put("synced_to_firebase", 1) }
        writableDatabase.update("studio_plans", values, "id = ?", arrayOf(id))
    }

    companion object {
        private const val DATABASE_NAME = "euforia_local.db"
        private const val DATABASE_VERSION = 1

        @Volatile
        private var instance: EuforiaDatabaseHelper? = null

        fun getInstance(context: Context): EuforiaDatabaseHelper =
            instance ?: synchronized(this) {
                instance ?: EuforiaDatabaseHelper(context.applicationContext).also { instance = it }
            }
    }
}
