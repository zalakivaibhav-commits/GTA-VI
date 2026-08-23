package com.gtavi.companion.core.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

// ── User ─────────────────────────────────────────────────────────────────────

data class User(
    @DocumentId val uid: String = "",
    val displayName: String = "Agent",
    val email: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    val coinBalance: Long = 0L,
    val isPro: Boolean = false,
    val proPurchaseDate: Timestamp? = null,
    val dailyStreak: Int = 0,
    val lastQuizDate: String = "",       // "yyyy-MM-dd" ISO date string
    val telegramClaimed: Boolean = false,
    val referralCode: String = "",
    val referredBy: String = "",
    val luckyDrawEntries: Map<String, Int> = emptyMap(),
    val adWatchCountToday: Int = 0,
    val adWatchDate: String = ""         // "yyyy-MM-dd" — reset daily
)

// ── NewsPost ──────────────────────────────────────────────────────────────────

data class NewsPost(
    @DocumentId val id: String = "",
    val title: String = "",
    val imageUrl: String = "",
    val body: String = "",
    @ServerTimestamp val publishedAt: Timestamp? = null,
    val category: String = "general"     // general | trailer | character | location
)

data class QuizQuestion(
    @DocumentId val id: String = "",
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val category: String = "general",
    val difficulty: String = "easy"      // easy | medium | hard
) {
    fun withShuffledOptions(): QuizQuestion {
        if (options.isEmpty() || correctIndex !in options.indices) return this
        val correctAnswer = options[correctIndex]
        val shuffled = options.shuffled()
        return copy(options = shuffled, correctIndex = shuffled.indexOf(correctAnswer))
    }
}

// ── LuckyDraw ────────────────────────────────────────────────────────────────

data class LuckyDraw(
    @DocumentId val id: String = "",
    val title: String = "",
    val prizeName: String = "",
    val iconEmoji: String = "🎁",
    val entryFeeCoins: Long = 100L,
    val winnerAnnounceAt: Timestamp? = null,
    val totalWinners: Int = 1,
    val rulesText: String = "",
    val isActive: Boolean = true,
    val accentColor: String = "#FF2D6B",  // hex color for card accent
    val sponsorName: String? = null,
    val sponsorInstagramUrl: String? = null
)

// ── Character ────────────────────────────────────────────────────────────────

data class Character(
    @DocumentId val id: String = "",
    val name: String = "",
    val imageUrl: String = "",
    val imageRes: Int? = null,
    val bio: String = "",
    val faction: String = "",
    val role: String = "",
    val isPremium: Boolean = false,
    val sortOrder: Int = 0
)

// ── MapLocation ───────────────────────────────────────────────────────────────

data class MapLocation(
    @DocumentId val id: String = "",
    val name: String = "",
    val category: String = "general",   // heist | collectible | store | easter-egg | area
    val description: String = "",
    val isPremium: Boolean = false,
    val x: Float = 0f,                  // normalized 0.0–1.0 on the game-map image
    val y: Float = 0f,
    val pinColor: String = "#FF2D6B"
)

// ── Transaction ───────────────────────────────────────────────────────────────

data class Transaction(
    @DocumentId val id: String = "",
    val uid: String = "",
    val type: String = "earn",           // earn | spend
    val source: String = "",             // quiz | ad | telegram | draw_entry | purchase | referral
    val amount: Long = 0L,
    @ServerTimestamp val timestamp: Timestamp? = null,
    val description: String = ""
)

// ── Notification ─────────────────────────────────────────────────────────────

data class AppNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "general",        // news | draw | streak | general
    val isRead: Boolean = false,
    @ServerTimestamp val receivedAt: Timestamp? = null
)
