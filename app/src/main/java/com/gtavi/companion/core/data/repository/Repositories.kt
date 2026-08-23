package com.gtavi.companion.core.data.repository

import com.gtavi.companion.core.data.model.*
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getCurrentUser(): Flow<User?>
    suspend fun createOrUpdateUser(user: User)
    suspend fun syncUserFromFirestore(uid: String): User?
    fun observeUserById(uid: String): Flow<User?>
}

interface NewsRepository {
    fun getLatestNews(limit: Int = 10): Flow<List<NewsPost>>
    suspend fun getNewsById(id: String): NewsPost?
}

interface QuizRepository {
    suspend fun getDailyQuestions(date: String, count: Int = 10): List<QuizQuestion>
    suspend fun getAllQuestions(): List<QuizQuestion>
}

interface LuckyDrawRepository {
    fun getActiveDraws(): Flow<List<LuckyDraw>>
    suspend fun getDrawById(id: String): LuckyDraw?
    suspend fun getUserEntryCount(uid: String, drawId: String): Int
}

interface CharacterRepository {
    fun getAllCharacters(): Flow<List<Character>>
    fun getFreeCharacters(): Flow<List<Character>>
}

interface MapRepository {
    fun getFreeLocations(): Flow<List<MapLocation>>
    fun getAllLocations(): Flow<List<MapLocation>>
}

interface TransactionRepository {
    fun getUserTransactions(uid: String, limit: Int = 50): Flow<List<Transaction>>
    suspend fun addTransaction(transaction: Transaction)
}

interface NotificationRepository {
    fun getNotifications(uid: String): Flow<List<AppNotification>>
    suspend fun markAsRead(uid: String, notifId: String)
    suspend fun saveNotification(uid: String, notification: AppNotification)
}

interface RemoteConfigRepository {
    suspend fun fetchAndActivate()
    fun getReleaseTimestampMillis(): Long
    fun getDailyRewardItems(): List<String>
    fun getCoinPerCorrectAnswer(): Int
    fun getAdCoinsReward(): Int
    fun getMaxAdsPerDay(): Int
}
