package com.example.cosmos.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cosmos.data.AppDatabase
import com.example.cosmos.entities.SessionManager
import com.example.cosmos.repos.CollegeRepository
import com.example.cosmos.screens.*

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val STUDENTS = "students"
    const val TEACHERS = "teachers"
    const val SPECIALTIES = "specialties"
    const val ABOUT = "about"
    const val NASA = "nasa"
    const val PROFILE = "profile"
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val db = remember { AppDatabase.get(context) }
    val repo = remember { CollegeRepository(db) }

    val storedRole = remember { SessionManager.getRole(context) }
    val storedProfileId = remember { SessionManager.getProfileId(context) }

    val validStoredRole = when (storedRole) {
        "Студент", "Преподаватель" -> storedRole.takeIf { storedProfileId != null }
        else -> storedRole
    }
    var role by remember { mutableStateOf(validStoredRole) }
    var profileId by remember { mutableStateOf(storedProfileId) }

    val startDestination = if (role != null) Routes.HOME else Routes.LOGIN

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                listOf(Color(0xFF101A46), Color(0xFF263B78), Color(0xFF10152E))
            )
        )
    ) {
        NavHost(navController = navController, startDestination = startDestination) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    repository = repo,
                    onLogin = { newRole, newProfileId ->
                        role = newRole
                        profileId = newProfileId
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.HOME) {
                HomeScreen(role = role ?: "Студент") { screenKey ->
                    when (screenKey) {
                        "Студенты", "Мои студенты" -> navController.navigate(Routes.STUDENTS)
                        "Преподаватели" -> navController.navigate(Routes.TEACHERS)
                        "Мой профиль" -> navController.navigate(Routes.PROFILE)
                        "Специальности" -> navController.navigate(Routes.SPECIALTIES)
                        "О колледже" -> navController.navigate(Routes.ABOUT)
                        "NASA" -> navController.navigate(Routes.NASA)
                        "Выход" -> {
                            SessionManager.clear(context)
                            role = null
                            profileId = null
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(Routes.HOME) { inclusive = true }
                            }
                        }
                    }
                }
            }

            composable(Routes.STUDENTS) {
                StudentsScreen(
                    repository = repo,
                    role = role ?: "Студент",
                    profileId = profileId,        // <-- передаём для фильтрации
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Routes.TEACHERS) {
                TeachersScreen(
                    repository = repo,
                    role = role ?: "Студент",
                    profileId = profileId,        // <-- передаём для фильтрации
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    repository = repo,
                    role = role ?: "Студент",
                    profileId = profileId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SPECIALTIES) {
                SpecialtiesScreen(repo = repo, onBackClick = { navController.popBackStack() })
            }

            composable(Routes.ABOUT) {
                AboutCollegeScreen(onBackClick = { navController.popBackStack() })
            }

            composable(Routes.NASA) {
                NasaScreen(onBackClick = { navController.popBackStack() })
            }
        }
    }
}