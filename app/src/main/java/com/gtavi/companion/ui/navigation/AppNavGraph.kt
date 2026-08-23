package com.gtavi.companion.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.gtavi.companion.ui.characters.CharactersScreen
import com.gtavi.companion.ui.draw.LuckyDrawScreen
import com.gtavi.companion.ui.earn.EarnCoinsScreen
import com.gtavi.companion.ui.earn.QuizResultScreen
import com.gtavi.companion.ui.earn.QuizScreen
import com.gtavi.companion.ui.home.HomeScreen
import com.gtavi.companion.ui.map.MapScreen
import com.gtavi.companion.ui.news.NewsDetailScreen
import com.gtavi.companion.ui.notifications.NotificationsScreen
import com.gtavi.companion.ui.pro.ProGateScreen
import com.gtavi.companion.ui.pro.ProPaywallScreen
import com.gtavi.companion.ui.profile.ProfileScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier,
        enterTransition = {
            slideInHorizontally(animationSpec = tween(300)) { it / 4 } +
                    fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutHorizontally(animationSpec = tween(300)) { -it / 4 } +
                    fadeOut(animationSpec = tween(300))
        },
        popEnterTransition = {
            slideInHorizontally(animationSpec = tween(300)) { -it / 4 } +
                    fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutHorizontally(animationSpec = tween(300)) { it / 4 } +
                    fadeOut(animationSpec = tween(300))
        }
    ) {
        // ── Bottom nav tabs ──
        composable(Screen.Home.route) {
            HomeScreen(
                onNewsClick = { newsId -> navController.navigate(Screen.NewsDetail.createRoute(newsId)) },
                onPlayQuiz = { navController.navigate(Screen.Quiz.route) },
                onLockedFeature = { name -> navController.navigate(Screen.ProGate.createRoute(name)) }
            )
        }
        composable(Screen.Map.route) {
            MapScreen(
                onLockedFeature = { navController.navigate(Screen.ProGate.createRoute("Advanced Map")) }
            )
        }
        composable(Screen.EarnCoins.route) {
            EarnCoinsScreen(
                onPlayQuiz = { navController.navigate(Screen.Quiz.route) }
            )
        }
        composable(Screen.LuckyDraw.route) {
            LuckyDrawScreen(
                onNotEnoughCoins = { navController.navigate(Screen.EarnCoins.route) }
            )
        }
        composable(Screen.Characters.route) {
            CharactersScreen(
                onLockedCharacter = { navController.navigate(Screen.ProGate.createRoute("Premium Characters")) }
            )
        }

        // ── Secondary screens ──
        composable(
            route = Screen.NewsDetail.route,
            arguments = listOf(navArgument("newsId") { type = NavType.StringType })
        ) { backStack ->
            val newsId = backStack.arguments?.getString("newsId") ?: ""
            NewsDetailScreen(newsId = newsId, onBack = { navController.popBackStack() })
        }

        composable(Screen.Quiz.route) {
            QuizScreen(
                onFinished = { score, total, coins ->
                    navController.navigate(Screen.QuizResult.createRoute(score, total, coins)) {
                        popUpTo(Screen.Quiz.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.QuizResult.route,
            arguments = listOf(
                navArgument("score") { type = NavType.IntType },
                navArgument("total") { type = NavType.IntType },
                navArgument("coinsEarned") { type = NavType.IntType }
            )
        ) { backStack ->
            QuizResultScreen(
                score = backStack.arguments?.getInt("score") ?: 0,
                total = backStack.arguments?.getInt("total") ?: 10,
                coinsEarned = backStack.arguments?.getInt("coinsEarned") ?: 0,
                onPlayAgain = {
                    navController.navigate(Screen.Quiz.route) {
                        popUpTo(Screen.QuizResult.route) { inclusive = true }
                    }
                },
                onBack = {
                    navController.navigate(Screen.EarnCoins.route) {
                        popUpTo(Screen.Home.route)
                    }
                }
            )
        }

        composable(Screen.Notifications.route) {
            NotificationsScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Profile.route) {
            ProfileScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = Screen.ProGate.route,
            arguments = listOf(navArgument("featureName") { type = NavType.StringType })
        ) { backStack ->
            val featureName = backStack.arguments?.getString("featureName") ?: "Pro"
            ProGateScreen(
                featureName = featureName,
                onUnlock = { navController.navigate(Screen.ProPaywall.route) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ProPaywall.route) {
            ProPaywallScreen(onBack = { navController.popBackStack() })
        }
    }
}
