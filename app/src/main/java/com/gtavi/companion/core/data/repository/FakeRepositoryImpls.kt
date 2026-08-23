package com.gtavi.companion.core.data.repository

import com.google.firebase.Timestamp
import com.gtavi.companion.R
import com.gtavi.companion.core.auth.FakeAuthHelper
import com.gtavi.companion.core.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import java.util.Date

// ─────────────────────────────────────────────────────────────────────────────
// Shared fake data objects
// ─────────────────────────────────────────────────────────────────────────────

private val FAKE_USER = User(
    uid = FakeAuthHelper.FAKE_UID,
    displayName = "Demo Agent",
    email = "demo@gtavi.app",
    coinBalance = 6000L,
    dailyStreak = 4,
    lastQuizDate = "",
    telegramClaimed = false,
    adWatchCountToday = 1,
    adWatchDate = "",
    isPro = false,
    referralCode = "GTAVI2026"
)

private val FAKE_NEWS = listOf(
    NewsPost(
        id = "news1",
        title = "GTA VI Gets an Official Release Date",
        imageUrl = "",
        body = "Rockstar Games has confirmed that Grand Theft Auto VI will launch on November 19, 2026 for PlayStation 5 and Xbox Series X|S. The release date was revealed via the official Rockstar Newswire alongside a confirmation that a PC version will follow at a later date.\n\nThe announcement puts to rest months of speculation about whether the title would slip into 2027, and marks what will be one of the largest entertainment releases in history. Pre-orders are now live at major retailers.",
        publishedAt = Timestamp(Date()),
        category = "release"
    ),
    NewsPost(
        id = "news2",
        title = "Meet Jason and Lucia: GTA VI's Dual Protagonists",
        imageUrl = "",
        body = "Rockstar has officially confirmed the two playable protagonists of GTA VI: Jason Duval and Lucia Caminos. The pair share the spotlight in what promises to be a Bonnie-and-Clyde-style narrative set across the Leonida state.\n\nLucia, a former convict trying to rebuild her life, and Jason, a drifter with a military background, are drawn together by circumstance and mutual desperation. Players will switch between the two across the story, with each bringing a different perspective to the same criminal world.",
        publishedAt = Timestamp(Date(System.currentTimeMillis() - 86400_000)),
        category = "characters"
    ),
    NewsPost(
        id = "news3",
        title = "Vice City Returns: Everything We Know About Leonida",
        imageUrl = "",
        body = "GTA VI is set in the fictional U.S. state of Leonida — a sun-drenched landscape that encompasses a version of Miami (Vice City), the Florida Keys (the Leonida Keys), and the surrounding Everglades-like wetlands.\n\nRockstar has described Leonida as the most detailed and expansive open world they have ever created, with a living economy, dynamic weather systems, and a population that reacts realistically to the player's actions. Vice City itself has been completely rebuilt from the ground up, featuring a dense urban core, beachfronts, nightclubs, and a thriving criminal underworld.",
        publishedAt = Timestamp(Date(System.currentTimeMillis() - 2 * 86400_000)),
        category = "world"
    ),
    NewsPost(
        id = "news4",
        title = "GTA VI Trailer 2: Everything You Missed",
        imageUrl = "",
        body = "Rockstar dropped the second official trailer for GTA VI, clocking in at just over three minutes and packed with new details. Here is a breakdown of every confirmed location, character cameo, and gameplay mechanic spotted in the footage.\n\nKey observations: A high-speed boat chase through the Keys, what appears to be a heist inside a casino, and a brief shot of a mission involving a media personality reminiscent of social-media influencer culture. The trailer also confirmed that Vice City's iconic Ocean Beach and the Art Deco district return in fully updated form.",
        publishedAt = Timestamp(Date(System.currentTimeMillis() - 3 * 86400_000)),
        category = "trailers"
    ),
    NewsPost(
        id = "news5",
        title = "GTA VI Map Leak Analysis: What the Fan Art Reveals",
        imageUrl = "",
        body = "Based on in-game footage and background details from the trailers, the fan community has assembled a speculative map of Leonida that has gained significant traction online. The map suggests a geography roughly twice the size of GTA V's San Andreas, with three major urban centres and an expansive rural interior.\n\nNote: This article is based on fan speculation and analysis — Rockstar has not officially released a map. All details should be treated as unconfirmed.",
        publishedAt = Timestamp(Date(System.currentTimeMillis() - 5 * 86400_000)),
        category = "analysis"
    )
)

private val FAKE_QUESTIONS = listOf(
    QuizQuestion(id = "q1", question = "In which fictional U.S. state is GTA VI set?",
        options = listOf("Leonida", "San Andreas", "Liberty State", "North Yankton"),
        correctIndex = 0, category = "world", difficulty = "easy"),
    QuizQuestion(id = "q2", question = "What are the names of GTA VI's two main protagonists?",
        options = listOf("Tommy & Lance", "Jason & Lucia", "Michael & Trevor", "Niko & Roman"),
        correctIndex = 1, category = "characters", difficulty = "easy"),
    QuizQuestion(id = "q3", question = "Which iconic neon metropolis returns as GTA VI's main urban setting?",
        options = listOf("Los Santos", "Liberty City", "Vice City", "Carcer City"),
        correctIndex = 2, category = "world", difficulty = "easy"),
    QuizQuestion(id = "q4", question = "What is female protagonist Lucia's confirmed last name?",
        options = listOf("Chavez", "Torres", "Vega", "Caminos"),
        correctIndex = 3, category = "characters", difficulty = "medium"),
    QuizQuestion(id = "q5", question = "What is male protagonist Jason's confirmed last name?",
        options = listOf("Duval", "Morgan", "Santos", "Rivera"),
        correctIndex = 0, category = "characters", difficulty = "medium"),
    QuizQuestion(id = "q6", question = "Which platform is GTA VI NOT coming to at initial launch?",
        options = listOf("PS5", "PC", "Xbox Series X", "Xbox Series S"),
        correctIndex = 1, category = "release", difficulty = "medium"),
    QuizQuestion(id = "q7", question = "Who is the developer and publisher behind GTA VI?",
        options = listOf("EA Games", "Ubisoft", "Rockstar Games", "2K Games"),
        correctIndex = 2, category = "general", difficulty = "easy"),
    QuizQuestion(id = "q8", question = "The Leonida Keys in GTA VI is directly inspired by which real-world location?",
        options = listOf("Hawaii", "Bahamas", "Caribbean Islands", "Florida Keys"),
        correctIndex = 3, category = "world", difficulty = "medium"),
    QuizQuestion(id = "q9", question = "What official release date has Rockstar announced for GTA VI?",
        options = listOf("November 19, 2026", "October 25, 2025", "December 1, 2026", "September 17, 2025"),
        correctIndex = 0, category = "release", difficulty = "easy"),
    QuizQuestion(id = "q10", question = "What classic outlaw dynamic inspires Jason and Lucia's partnership?",
        options = listOf("Cop & Informant", "Bonnie & Clyde", "Siblings on the run", "Undercover rivals"),
        correctIndex = 1, category = "story", difficulty = "hard"),
    QuizQuestion(id = "q11", question = "Which Tom Petty song was featured in GTA VI's record-breaking Trailer 1?",
        options = listOf("Free Fallin'", "I Won't Back Down", "Love Is A Long Road", "American Girl"),
        correctIndex = 2, category = "trailer", difficulty = "medium"),
    QuizQuestion(id = "q12", question = "What is the name of the industrial port district on the west side of Leonida?",
        options = listOf("Port Gellhorn", "Ocean Beach", "Little Haiti", "Starfish Port"),
        correctIndex = 0, category = "world", difficulty = "medium"),
    QuizQuestion(id = "q13", question = "What reptile is famously shown being pulled from a pool in the debut trailer?",
        options = listOf("Python snake", "Alligator", "Crocodile", "Iguana"),
        correctIndex = 1, category = "trailer", difficulty = "easy"),
    QuizQuestion(id = "q14", question = "Which social media format is prominently featured in GTA VI's in-game world?",
        options = listOf("Podcast feeds", "Text forums", "Short-form video & livestreams", "Blog newsletters"),
        correctIndex = 2, category = "world", difficulty = "easy"),
    QuizQuestion(id = "q15", question = "What is the vast wetland region in central Leonida called?",
        options = listOf("Redwood Swamp", "Bayou Nwa", "Mount Chiliad", "The Grasslands"),
        correctIndex = 3, category = "world", difficulty = "medium"),
    QuizQuestion(id = "q16", question = "Where is Lucia shown wearing an inmate uniform in Trailer 1?",
        options = listOf("Leonida Penitentiary", "Bolingbroke Penitentiary", "Alderney State Prison", "Alcatraz"),
        correctIndex = 0, category = "trailer", difficulty = "easy"),
    QuizQuestion(id = "q17", question = "What is the name of Jason's conspiracy-theorist friend residing in the Keys?",
        options = listOf("Nervous Ron", "Cal Hampton", "The Truth", "Wade Hebert"),
        correctIndex = 1, category = "characters", difficulty = "hard"),
    QuizQuestion(id = "q18", question = "Which Vice City mogul converted street money into legitimate real estate and music?",
        options = listOf("Yusuf Amir", "Lance Vance", "Boobie Ike", "Ken Rosenberg"),
        correctIndex = 2, category = "characters", difficulty = "hard"),
    QuizQuestion(id = "q19", question = "What is the name of the up-and-coming record label owner in Vice City?",
        options = listOf("OG Loc", "Madd Dogg", "K-Rose", "Dre'Quan Priest"),
        correctIndex = 3, category = "characters", difficulty = "hard"),
    QuizQuestion(id = "q20", question = "What is the name of the viral female hip-hop duo featuring Bae-Luxe and Roxy?",
        options = listOf("Real Dimez", "City Girls", "Neon Queens", "Vice Sirens"),
        correctIndex = 0, category = "characters", difficulty = "hard"),
    QuizQuestion(id = "q21", question = "Who is the veteran bank robber known for high-stakes precision scores in Leonida?",
        options = listOf("Lester Crest", "Raul Bautista", "Michael De Santa", "Ray Boccino"),
        correctIndex = 1, category = "characters", difficulty = "hard"),
    QuizQuestion(id = "q22", question = "Which old-school smuggler runs a boatyard in the Leonida Keys?",
        options = listOf("Phil Cassidy", "Sonny Forelli", "Brian Heder", "Avery Carrington"),
        correctIndex = 2, category = "characters", difficulty = "hard"),
    QuizQuestion(id = "q23", question = "Which military installation is situated on the northern coast of Leonida?",
        options = listOf("Fort Zancudo", "Area 69", "Fort Baxter", "Cape Caliber"),
        correctIndex = 3, category = "world", difficulty = "medium"),
    QuizQuestion(id = "q24", question = "What proprietary game engine developed by Rockstar powers GTA VI?",
        options = listOf("RAGE Engine", "Unreal Engine 5", "CryEngine", "Unity 6"),
        correctIndex = 0, category = "general", difficulty = "medium"),
    QuizQuestion(id = "q25", question = "What type of watercraft is ideal for navigating Leonida's shallow wetland swamps?",
        options = listOf("Submarine", "Airboat (Fan Boat)", "Yacht", "Cargo ship"),
        correctIndex = 1, category = "world", difficulty = "easy"),
    QuizQuestion(id = "q26", question = "What iconic beachfront with Art Deco architecture returns in GTA VI?",
        options = listOf("Vespucci Beach", "Del Perro Beach", "Ocean Beach", "Hove Beach"),
        correctIndex = 2, category = "world", difficulty = "easy"),
    QuizQuestion(id = "q27", question = "What currency do players earn to participate in Leonida Lucky Draws?",
        options = listOf("Diamonds", "Gems", "V-Bucks", "Coins"),
        correctIndex = 3, category = "general", difficulty = "easy"),
    QuizQuestion(id = "q28", question = "What mud-bogging off-road subculture group is featured in GTA VI Trailer 1?",
        options = listOf("ThrillBilly Mud Club", "Blaine County Bikers", "Lost MC", "Vice Offroaders"),
        correctIndex = 0, category = "trailer", difficulty = "medium"),
    QuizQuestion(id = "q29", question = "Which parent company owns Rockstar Games?",
        options = listOf("Sony Interactive", "Take-Two Interactive", "Microsoft Gaming", "Tencent Games"),
        correctIndex = 1, category = "general", difficulty = "medium"),
    QuizQuestion(id = "q30", question = "What was the previous mainline Grand Theft Auto entry released in 2013?",
        options = listOf("GTA IV", "GTA: San Andreas", "GTA V", "GTA: Vice City"),
        correctIndex = 2, category = "general", difficulty = "easy"),
    QuizQuestion(id = "q31", question = "What type of camera footage style is heavily used in the GTA VI trailer?",
        options = listOf("Claymation", "Black and white silent film", "Pixel art", "Police dashcam & bodycam"),
        correctIndex = 3, category = "trailer", difficulty = "easy"),
    QuizQuestion(id = "q32", question = "What color palette defines the signature Vice City neon aesthetic?",
        options = listOf("Neon Pink, Cyan & Purple", "Dull Gray & Brown", "Monochrome Green", "Black & Orange"),
        correctIndex = 0, category = "world", difficulty = "easy"),
    QuizQuestion(id = "q33", question = "Which police agency patrols Vice City and its metropolitan borders?",
        options = listOf("LSPD", "VCPD", "LCPD", "NYPD"),
        correctIndex = 1, category = "world", difficulty = "easy"),
    QuizQuestion(id = "q34", question = "What dangerous dynamic weather phenomenon occurs in coastal Leonida?",
        options = listOf("Blizzards", "Sandstorms", "Hurricanes & Tropical Storms", "Earthquakes"),
        correctIndex = 2, category = "world", difficulty = "easy"),
    QuizQuestion(id = "q35", question = "What convenience store chain is frequently targeted in robberies in Leonida?",
        options = listOf("Cluckin' Bell", "Burger Shot", "Ammu-Nation", "Uncle Jack's / 24-7"),
        correctIndex = 3, category = "world", difficulty = "medium"),
    QuizQuestion(id = "q36", question = "Approximately how many years of development have led into GTA VI?",
        options = listOf("Over 10 years", "2 years", "4 years", "6 months"),
        correctIndex = 0, category = "general", difficulty = "easy"),
    QuizQuestion(id = "q37", question = "In Trailer 1, what does Lucia tell Jason they need to do?",
        options = listOf("Run away to Liberty City", "\"Trust.\"", "Surrender to police", "Buy a yacht"),
        correctIndex = 1, category = "story", difficulty = "medium"),
    QuizQuestion(id = "q38", question = "What high-end luxury island neighborhood is located in Vice City waters?",
        options = listOf("Bohan Island", "Algonquin", "Starfish Island", "Elysian Island"),
        correctIndex = 2, category = "world", difficulty = "medium"),
    QuizQuestion(id = "q39", question = "What high-speed water sport vehicle is commonly seen in the Leonida Keys waterways?",
        options = listOf("Paddleboard", "Rowboat", "Canoe", "Jet Ski & Speedboat"),
        correctIndex = 3, category = "world", difficulty = "easy"),
    QuizQuestion(id = "q40", question = "What is the primary motivation driving Jason and Lucia into high-stakes heists?",
        options = listOf("Survival, money and loyalty", "Fame and influencer clout", "A corporate contract", "Revenge on the military"),
        correctIndex = 0, category = "story", difficulty = "medium")
)

private val oct14DrawTimeMs = 1791988200000L // 14 Oct 2026 20:00:00 (8:00 PM)

private val FAKE_DRAWS = listOf(
    LuckyDraw(
        id = "draw_posters",
        title = "GTA Posters by @walld.eposters",
        prizeName = "GTA Vehicle & Character Posters",
        iconEmoji = "🖼️",
        entryFeeCoins = 5000L,
        winnerAnnounceAt = Timestamp(Date(oct14DrawTimeMs)),
        totalWinners = 3,
        rulesText = "Sponsored by @walld.eposters. Winners announced on October 14 at 8:00 PM. More entries = higher chance of winning.",
        isActive = true,
        accentColor = "#E1306C",
        sponsorName = "walld.eposters",
        sponsorInstagramUrl = "https://www.instagram.com/walld.eposters/"
    ),
    LuckyDraw(
        id = "draw_ultimate",
        title = "GTA VI Ultimate Edition",
        prizeName = "GTA VI Ultimate Edition Game Copy",
        iconEmoji = "🎮",
        entryFeeCoins = 1000L,
        winnerAnnounceAt = Timestamp(Date(oct14DrawTimeMs)),
        totalWinners = 5,
        rulesText = "GTA VI Ultimate Edition copies for 5 winners. Announcement on October 14 at 8:00 PM. More entries = higher chance of winning.",
        isActive = true,
        accentColor = "#A855F7",
        sponsorName = null,
        sponsorInstagramUrl = null
    )
)

private val FAKE_CHARACTERS = listOf(
    Character(
        id = "cal",
        name = "Cal Hampton",
        role = "Jason's Friend",
        bio = "Role: Jason friend\nCal is a conspiracy enthusiast who spends much of his time listening to coast guard communications and browsing the internet. He is laid-back, paranoid, and prefers staying away from the spotlight.",
        faction = "Leonida Keys",
        imageRes = R.drawable.char_cal,
        isPremium = false,
        sortOrder = 0
    ),
    Character(
        id = "boobie",
        name = "Boobie Ike",
        role = "Businessman & Vice City Entrepreneur",
        bio = "A powerful Vice City entrepreneur who built a successful empire through real estate, nightlife, and smart business deals. Wealthy, influential, and always focused on expanding his reach, Boobie Ike is one of the city most respected businessmen.",
        faction = "Vice City",
        imageRes = R.drawable.char_boobie,
        isPremium = false,
        sortOrder = 1
    ),
    Character(
        id = "drequan",
        name = "Dre'Quan Priest",
        role = "Music Producer & Promoter",
        bio = "A talented music producer and promoter who is making a name for himself in Vice Citys music scene. Ambitious and well-connected, Dre'Quan is focused on discovering new talent and turning street success into mainstream fame",
        faction = "Vice City",
        imageRes = R.drawable.char_drequan,
        isPremium = false,
        sortOrder = 2
    ),
    Character(
        id = "baeluxe",
        name = "Bae-Luxe",
        role = "Rapper - Real Dimez",
        bio = "One half of the rap duo Real Dimez, Bae-Luxe is a bold and confident artist known for her sharp lyrics, fearless attitude, and strong social media presence. She is determined to turn her music into lasting success in Vice City.",
        faction = "Music Scene",
        imageRes = R.drawable.char_baeluxe,
        isPremium = false,
        sortOrder = 3
    ),
    Character(
        id = "roxy",
        name = "Roxy",
        role = "Rapper - Real Dimez",
        bio = "The other half of Real Dimez, Roxy is a charismatic rapper known for her bold personality, catchy performances, and unwavering confidence. Together with Bae-Luxe, she determined to dominate Vice City hip-hop scene and build a lasting legacy.",
        faction = "Music Scene",
        imageRes = R.drawable.char_roxy,
        isPremium = false,
        sortOrder = 4
    ),
    Character(
        id = "raul",
        name = "Raul Bautista",
        role = "Heist Mastermind & Mentor",
        bio = "Raul Bautista is a charismatic, seasoned bank robber and criminal crew leader operating within Vice City. He serves as a mentor and orchestrator for protagonists Lucia and Jason, pulling them into high-stakes heists. Known for his calculating ambition, he seamlessly navigates both luxury and the criminal underworld.",
        faction = "Underworld",
        imageRes = R.drawable.char_raul,
        isPremium = false,
        sortOrder = 5
    ),
    Character(
        id = "jason",
        name = "Jason Duval",
        role = "Protagonist",
        bio = "A former military man who found himself drifting into the criminal underworld of the Leonida Keys after leaving service. Jason spent years running product for local dealers, staying small and staying alive, but now he's looking for a way out — and a chance at something better.",
        faction = "Independent",
        imageRes = R.drawable.char_jason,
        isPremium = false,
        sortOrder = 6
    ),
    Character(
        id = "lucia",
        name = "Lucia Caminos",
        role = "Protagonist",
        bio = "Lucia learned to fight early and fight smart. After serving time in Leonida Penitentiary for a crime she committed to protect her family, she's navigating a dangerous path forward — careful, calculating, and determined to build something real on her own terms.",
        faction = "Independent",
        imageRes = R.drawable.char_lucia,
        isPremium = false,
        sortOrder = 7
    ),
    Character(
        id = "brian",
        name = "Brian Heder",
        role = "Smuggler & Boatyard Operator",
        bio = "An old-school smuggler who runs a boatyard operation in the Keys with his wife. Brian keeps things simple and prefers the quiet work, but the changing tides of the Leonida underworld keep pulling him back into complicated situations.",
        faction = "Keys",
        imageRes = R.drawable.char_brian,
        isPremium = false,
        sortOrder = 8
    )
)

private val FAKE_LOCATIONS = listOf(
    MapLocation(id = "vc", name = "Vice City", category = "area",
        description = "The neon heart of Leonida — sun, sin, and opportunity.", isPremium = false, x = 0.55f, y = 0.60f, pinColor = "#FF2D6B"),
    MapLocation(id = "keys", name = "Leonida Keys", category = "area",
        description = "A chain of tropical islands stretching south from Vice City.", isPremium = false, x = 0.45f, y = 0.80f, pinColor = "#06B6D4"),
    MapLocation(id = "port", name = "Port Gellhorn", category = "area",
        description = "An industrial port district on Vice City's western edge.", isPremium = false, x = 0.30f, y = 0.55f, pinColor = "#A855F7"),
    MapLocation(id = "everglades", name = "The Grasslands", category = "area",
        description = "Vast wetlands stretching across central Leonida.", isPremium = true, x = 0.25f, y = 0.40f, pinColor = "#22C55E"),
    MapLocation(id = "cape", name = "Cape Caliber", category = "area",
        description = "A military installation on the northern coast of Leonida.", isPremium = true, x = 0.70f, y = 0.20f, pinColor = "#FFD700")
)

private val FAKE_TRANSACTIONS = listOf(
    Transaction(id = "tx1", uid = FakeAuthHelper.FAKE_UID, type = "earn", source = "quiz",
        amount = 80, description = "Quiz completed: 8/10 correct",
        timestamp = Timestamp(Date(System.currentTimeMillis() - 3600_000))),
    Transaction(id = "tx2", uid = FakeAuthHelper.FAKE_UID, type = "earn", source = "ad",
        amount = 50, description = "Watched rewarded ad (1/5)",
        timestamp = Timestamp(Date(System.currentTimeMillis() - 7200_000))),
    Transaction(id = "tx3", uid = FakeAuthHelper.FAKE_UID, type = "spend", source = "draw_entry",
        amount = 100, description = "Lucky Draw entry: Grand Prize Draw",
        timestamp = Timestamp(Date(System.currentTimeMillis() - 86400_000))),
    Transaction(id = "tx4", uid = FakeAuthHelper.FAKE_UID, type = "earn", source = "quiz",
        amount = 100, description = "Quiz completed: 10/10 correct",
        timestamp = Timestamp(Date(System.currentTimeMillis() - 2 * 86400_000))),
    Transaction(id = "tx5", uid = FakeAuthHelper.FAKE_UID, type = "earn", source = "telegram",
        amount = 1000, description = "Telegram community join reward",
        timestamp = Timestamp(Date(System.currentTimeMillis() - 3 * 86400_000)))
)

private val FAKE_NOTIFICATIONS = listOf(
    AppNotification(id = "notif1", title = "🔥 Streak Reminder!", body = "Don't forget today's quiz — keep your 4-day streak alive!", type = "streak", isRead = false),
    AppNotification(id = "notif2", title = "🎁 New Lucky Draw Available", body = "The Weekly Merch Drop draw is now live. 50 coins to enter!", type = "draw", isRead = false),
    AppNotification(id = "notif3", title = "📰 New Article Posted", body = "GTA VI Gets an Official Release Date — read now.", type = "news", isRead = true)
)

// ─────────────────────────────────────────────────────────────────────────────
// Fake Repository Implementations
// ─────────────────────────────────────────────────────────────────────────────

class FakeUserRepository : UserRepository {
    private val _user = MutableStateFlow(FAKE_USER)

    override fun getCurrentUser(): Flow<User?> = _user.asStateFlow()
    override fun observeUserById(uid: String): Flow<User?> = _user.asStateFlow()
    override suspend fun createOrUpdateUser(user: User) { _user.value = user }
    override suspend fun syncUserFromFirestore(uid: String): User = FAKE_USER
}

class FakeNewsRepository : NewsRepository {
    override fun getLatestNews(limit: Int): Flow<List<NewsPost>> = flowOf(FAKE_NEWS.take(limit))
    override suspend fun getNewsById(id: String): NewsPost? = FAKE_NEWS.find { it.id == id }
}

class FakeQuizRepository : QuizRepository {
    private var lastServedIds = mutableSetOf<String>()

    override suspend fun getDailyQuestions(date: String, count: Int): List<QuizQuestion> {
        val available = FAKE_QUESTIONS.filter { it.id !in lastServedIds }.ifEmpty {
            lastServedIds.clear()
            FAKE_QUESTIONS
        }
        val chosen = available.shuffled().take(count)
        lastServedIds.addAll(chosen.map { it.id })
        return chosen.map { it.withShuffledOptions() }
    }
    override suspend fun getAllQuestions(): List<QuizQuestion> = FAKE_QUESTIONS.map { it.withShuffledOptions() }
}

class FakeLuckyDrawRepository : LuckyDrawRepository {
    override fun getActiveDraws(): Flow<List<LuckyDraw>> = flowOf(FAKE_DRAWS)
    override suspend fun getDrawById(id: String): LuckyDraw? = FAKE_DRAWS.find { it.id == id }
    override suspend fun getUserEntryCount(uid: String, drawId: String): Int = 0
}

class FakeCharacterRepository : CharacterRepository {
    override fun getAllCharacters(): Flow<List<Character>> = flowOf(FAKE_CHARACTERS)
    override fun getFreeCharacters(): Flow<List<Character>> =
        flowOf(FAKE_CHARACTERS.filter { !it.isPremium })
}

class FakeMapRepository : MapRepository {
    override fun getFreeLocations(): Flow<List<MapLocation>> =
        flowOf(FAKE_LOCATIONS.filter { !it.isPremium })
    override fun getAllLocations(): Flow<List<MapLocation>> = flowOf(FAKE_LOCATIONS)
}

class FakeTransactionRepository : TransactionRepository {
    override fun getUserTransactions(uid: String, limit: Int): Flow<List<Transaction>> =
        flowOf(FAKE_TRANSACTIONS.take(limit))
    override suspend fun addTransaction(transaction: Transaction) { /* no-op */ }
}

class FakeNotificationRepository : NotificationRepository {
    private val _notifs = MutableStateFlow(FAKE_NOTIFICATIONS)

    override fun getNotifications(uid: String): Flow<List<AppNotification>> = _notifs.asStateFlow()
    override suspend fun markAsRead(uid: String, notifId: String) {
        _notifs.value = _notifs.value.map { if (it.id == notifId) it.copy(isRead = true) else it }
    }
    override suspend fun saveNotification(uid: String, notification: AppNotification) {
        _notifs.value = listOf(notification) + _notifs.value
    }
}

class FakeRemoteConfigRepository : RemoteConfigRepository {
    override suspend fun fetchAndActivate() { /* no-op — use defaults */ }
    override fun getReleaseTimestampMillis(): Long = 1795046400000L   // 19 Nov 2026 UTC
    override fun getDailyRewardItems(): List<String> =
        listOf("Play today's Quiz", "Earn Coins", "Join Lucky Draw")
    override fun getCoinPerCorrectAnswer(): Int = 10
    override fun getAdCoinsReward(): Int = 50
    override fun getMaxAdsPerDay(): Int = 5
}
