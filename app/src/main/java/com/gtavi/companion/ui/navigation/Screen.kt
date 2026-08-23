package com.gtavi.companion.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    // Bottom nav tabs
    object Home : Screen("home")
    object Map : Screen("map")
    object EarnCoins : Screen("earn_coins")
    object LuckyDraw : Screen("lucky_draw")
    object Characters : Screen("characters")

    // Secondary screens
    object NewsDetail : Screen("news_detail/{newsId}") {
        fun createRoute(newsId: String) = "news_detail/$newsId"
    }
    object Quiz : Screen("quiz")
    object QuizResult : Screen("quiz_result/{score}/{total}/{coinsEarned}") {
        fun createRoute(score: Int, total: Int, coinsEarned: Int) =
            "quiz_result/$score/$total/$coinsEarned"
    }
    object Notifications : Screen("notifications")
    object Profile : Screen("profile")
    object ProGate : Screen("pro_gate/{featureName}") {
        fun createRoute(featureName: String) = "pro_gate/$featureName"
    }
    object ProPaywall : Screen("pro_paywall")
    object Auth : Screen("auth")
    object Legal : Screen("legal")
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Home, "Home", Icons.Filled.Home),
    BottomNavItem(Screen.Map, "Map", Icons.Filled.Map),
    BottomNavItem(Screen.EarnCoins, "Earn", Icons.Filled.MonetizationOn),
    BottomNavItem(Screen.LuckyDraw, "Draw", Icons.Filled.CardGiftcard),
    BottomNavItem(Screen.Characters, "Characters", Icons.Filled.People)
)
