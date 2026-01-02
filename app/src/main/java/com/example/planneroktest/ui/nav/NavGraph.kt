package com.example.planneroktest.ui.nav

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.example.planneroktest.ui.splash.SplashScreen
import com.example.planneroktest.ui.auth.AuthPhoneScreen
import com.example.planneroktest.ui.auth.AuthCodeScreen
import com.example.planneroktest.ui.register.RegisterScreen
import com.example.planneroktest.ui.chats.ChatsScreen
import com.example.planneroktest.ui.chat.ChatScreen
import com.example.planneroktest.ui.profile.ProfileScreen
import com.example.planneroktest.ui.profile.EditProfileScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    initialRoute: String
) {
    NavHost(navController = navController, startDestination = initialRoute) {

        composable(Routes.Splash.route) {
            SplashScreen()
        }

        composable(Routes.AuthPhone.route) {
            AuthPhoneScreen(
                onCodeRequested = { phone -> navController.navigate(Routes.AuthCode.create(phone)) }
            )
        }

        composable(
            route = Routes.AuthCode.route,
            arguments = listOf(navArgument("phone") { type = NavType.StringType })
        ) { backStackEntry ->
            val phone = Routes.decode(backStackEntry.arguments?.getString("phone").orEmpty())
            AuthCodeScreen(
                phone = phone,
                onAuthorized = {
                    navController.navigate(Routes.Chats.route) {
                        popUpTo(Routes.AuthPhone.route) {
                            inclusive = true
                        }
                    }
                },
                onNeedRegister = { navController.navigate(Routes.Register.create(phone)) }
            )
        }

        composable(
            route = Routes.Register.route,
            arguments = listOf(navArgument("phone") { type = NavType.StringType })
        ) { backStackEntry ->
            val phone = Routes.decode(backStackEntry.arguments?.getString("phone").orEmpty())
            RegisterScreen(
                phone = phone,
                onRegistered = {
                    navController.navigate(Routes.Chats.route) {
                        popUpTo(Routes.AuthPhone.route) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(Routes.Chats.route) {
            ChatsScreen(
                onOpenChat = { chatId -> navController.navigate(Routes.Chat.create(chatId)) },
                onOpenProfile = { navController.navigate(Routes.Profile.route) }
            )
        }

        composable(
            route = Routes.Chat.route,
            arguments = listOf(navArgument("chatId") { type = NavType.StringType })
        ) { backStackEntry ->
            val chatId = Routes.decode(backStackEntry.arguments?.getString("chatId").orEmpty())
            ChatScreen(chatId = chatId, onBack = { navController.popBackStack() })
        }

        composable(Routes.Profile.route) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.EditProfile.route) },
                onLoggedOut = { navController.navigate(Routes.AuthPhone.route) { popUpTo(0) } }
            )
        }

        composable(Routes.EditProfile.route) {
            EditProfileScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
