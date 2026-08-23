package com.gtavi.companion.core.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.toObject
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.gtavi.companion.core.data.model.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

// ── User Repository ──────────────────────────────────────────────────────────

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : UserRepository {

    private fun usersCollection() = firestore.collection("users")

    override fun getCurrentUser(): Flow<User?> = callbackFlow {
        val uid = auth.currentUser?.uid ?: run { trySend(null); close(); return@callbackFlow }
        val listener = usersCollection().document(uid)
            .addSnapshotListener { snap, _ ->
                trySend(snap?.toObject<User>())
            }
        awaitClose { listener.remove() }
    }

    override fun observeUserById(uid: String): Flow<User?> = callbackFlow {
        val listener = usersCollection().document(uid)
            .addSnapshotListener { snap, _ -> trySend(snap?.toObject<User>()) }
        awaitClose { listener.remove() }
    }

    override suspend fun createOrUpdateUser(user: User) {
        val uid = user.uid.ifBlank { auth.currentUser?.uid ?: return }
        usersCollection().document(uid).set(user).await()
    }

    override suspend fun syncUserFromFirestore(uid: String): User? {
        return usersCollection().document(uid).get().await().toObject<User>()
    }
}

// ── News Repository ──────────────────────────────────────────────────────────

@Singleton
class NewsRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : NewsRepository {

    private fun newsCollection() = firestore.collection("news_posts")

    override fun getLatestNews(limit: Int): Flow<List<NewsPost>> = callbackFlow {
        val listener = newsCollection()
            .orderBy("publishedAt", Query.Direction.DESCENDING)
            .limit(limit.toLong())
            .addSnapshotListener { snap, _ ->
                val posts = snap?.toObjects(NewsPost::class.java) ?: emptyList()
                trySend(posts)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun getNewsById(id: String): NewsPost? {
        return newsCollection().document(id).get().await().toObject<NewsPost>()
    }
}

// ── Quiz Repository ───────────────────────────────────────────────────────────

@Singleton
class QuizRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : QuizRepository {

    private fun quizCollection() = firestore.collection("quiz_questions")

    override suspend fun getDailyQuestions(date: String, count: Int): List<QuizQuestion> {
        val all = quizCollection().get().await().toObjects(QuizQuestion::class.java)
        return all.shuffled().map { it.withShuffledOptions() }.take(count)
    }

    override suspend fun getAllQuestions(): List<QuizQuestion> {
        return quizCollection().get().await().toObjects(QuizQuestion::class.java).map { it.withShuffledOptions() }
    }
}

// ── Lucky Draw Repository ─────────────────────────────────────────────────────

@Singleton
class LuckyDrawRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : LuckyDrawRepository {

    private fun drawsCollection() = firestore.collection("lucky_draws")

    override fun getActiveDraws(): Flow<List<LuckyDraw>> = callbackFlow {
        val listener = drawsCollection()
            .whereEqualTo("isActive", true)
            .addSnapshotListener { snap, _ ->
                val draws = snap?.toObjects(LuckyDraw::class.java) ?: emptyList()
                trySend(draws)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun getDrawById(id: String): LuckyDraw? {
        return drawsCollection().document(id).get().await().toObject<LuckyDraw>()
    }

    override suspend fun getUserEntryCount(uid: String, drawId: String): Int {
        val userDoc = firestore.collection("users").document(uid).get().await()
        val entries = userDoc.get("luckyDrawEntries") as? Map<*, *> ?: return 0
        return (entries[drawId] as? Long)?.toInt() ?: 0
    }
}

// ── Character Repository ─────────────────────────────────────────────────────

@Singleton
class CharacterRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : CharacterRepository {

    private fun charsCollection() = firestore.collection("characters")

    override fun getAllCharacters(): Flow<List<Character>> = callbackFlow {
        val listener = charsCollection()
            .orderBy("sortOrder")
            .addSnapshotListener { snap, _ ->
                val chars = snap?.toObjects(Character::class.java) ?: emptyList()
                trySend(chars)
            }
        awaitClose { listener.remove() }
    }

    override fun getFreeCharacters(): Flow<List<Character>> =
        getAllCharacters().map { it.filter { c -> !c.isPremium } }
}

// ── Map Repository ────────────────────────────────────────────────────────────

@Singleton
class MapRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : MapRepository {

    private fun mapCollection() = firestore.collection("map_locations")

    override fun getFreeLocations(): Flow<List<MapLocation>> = callbackFlow {
        val listener = mapCollection()
            .whereEqualTo("isPremium", false)
            .addSnapshotListener { snap, _ ->
                trySend(snap?.toObjects(MapLocation::class.java) ?: emptyList())
            }
        awaitClose { listener.remove() }
    }

    override fun getAllLocations(): Flow<List<MapLocation>> = callbackFlow {
        val listener = mapCollection()
            .addSnapshotListener { snap, _ ->
                trySend(snap?.toObjects(MapLocation::class.java) ?: emptyList())
            }
        awaitClose { listener.remove() }
    }
}

// ── Transaction Repository ────────────────────────────────────────────────────

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : TransactionRepository {

    private fun txCollection() = firestore.collection("transactions")

    override fun getUserTransactions(uid: String, limit: Int): Flow<List<Transaction>> = callbackFlow {
        val listener = txCollection()
            .whereEqualTo("uid", uid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(limit.toLong())
            .addSnapshotListener { snap, _ ->
                trySend(snap?.toObjects(Transaction::class.java) ?: emptyList())
            }
        awaitClose { listener.remove() }
    }

    override suspend fun addTransaction(transaction: Transaction) {
        txCollection().add(transaction).await()
    }
}

// ── Notification Repository ───────────────────────────────────────────────────

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : NotificationRepository {

    private fun notifCollection(uid: String) =
        firestore.collection("users").document(uid).collection("notifications")

    override fun getNotifications(uid: String): Flow<List<AppNotification>> = callbackFlow {
        val listener = notifCollection(uid)
            .orderBy("receivedAt", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snap, _ ->
                trySend(snap?.toObjects(AppNotification::class.java) ?: emptyList())
            }
        awaitClose { listener.remove() }
    }

    override suspend fun markAsRead(uid: String, notifId: String) {
        notifCollection(uid).document(notifId).update("isRead", true).await()
    }

    override suspend fun saveNotification(uid: String, notification: AppNotification) {
        notifCollection(uid).add(notification).await()
    }
}

// ── Remote Config Repository ──────────────────────────────────────────────────

@Singleton
class RemoteConfigRepositoryImpl @Inject constructor(
    private val remoteConfig: FirebaseRemoteConfig
) : RemoteConfigRepository {

    companion object {
        // 19 Nov 2026 00:00:00 UTC in millis — also set in Firebase Remote Config console
        private const val DEFAULT_RELEASE_MILLIS = 1795046400000L
        private const val KEY_RELEASE_MILLIS = "release_timestamp_millis"
        private const val KEY_DAILY_REWARDS = "daily_reward_items"
        private const val KEY_COINS_PER_CORRECT = "coins_per_correct_answer"
        private const val KEY_AD_COINS = "ad_coins_reward"
        private const val KEY_MAX_ADS = "max_ads_per_day"
    }

    init {
        remoteConfig.setDefaultsAsync(
            mapOf(
                KEY_RELEASE_MILLIS to DEFAULT_RELEASE_MILLIS,
                KEY_DAILY_REWARDS to "Play today's Quiz,Earn Coins,Join Lucky Draw",
                KEY_COINS_PER_CORRECT to 10L,
                KEY_AD_COINS to 50L,
                KEY_MAX_ADS to 5L
            )
        )
        val settings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(3600L)
            .build()
        remoteConfig.setConfigSettingsAsync(settings)
    }

    override suspend fun fetchAndActivate() {
        remoteConfig.fetchAndActivate().await()
    }

    override fun getReleaseTimestampMillis(): Long =
        remoteConfig.getLong(KEY_RELEASE_MILLIS).takeIf { it > 0 } ?: DEFAULT_RELEASE_MILLIS

    override fun getDailyRewardItems(): List<String> =
        remoteConfig.getString(KEY_DAILY_REWARDS).split(",").map { it.trim() }

    override fun getCoinPerCorrectAnswer(): Int =
        remoteConfig.getLong(KEY_COINS_PER_CORRECT).toInt()

    override fun getAdCoinsReward(): Int =
        remoteConfig.getLong(KEY_AD_COINS).toInt()

    override fun getMaxAdsPerDay(): Int =
        remoteConfig.getLong(KEY_MAX_ADS).toInt()
}
