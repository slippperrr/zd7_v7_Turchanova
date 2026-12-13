package com.example.cosmos.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(role: String = "Студент", onOpenScreen: (String) -> Unit = {}) {
    // Убрали "Мои специальности"
    val sections = when (role) {
        "Приёмная комиссия" -> listOf("Студенты", "Преподаватели", "Специальности", "О колледже", "NASA")
        "Преподаватель" -> listOf("Мои студенты", "Мой профиль", "О колледже", "NASA")
        else -> listOf("Преподаватели", "Мой профиль", "О колледже", "NASA")
    }
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("COSMOS", color = Color.White, fontWeight = FontWeight.ExtraBold) },
                actions = { TextButton(onClick = { onOpenScreen("Выход") }) { Text("Выйти", color = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF17265A))
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF111B43), Color(0xFF263B78), Color(0xFF11162E))))
                .padding(padding).verticalScroll(rememberScrollState()).padding(18.dp)
        ) {
            Text(role, color = Color(0xFFBBD5FF), fontSize = 14.sp)
            Spacer(Modifier.height(16.dp)
            )
            sections.forEach { title ->
                Card(
                    onClick = { onOpenScreen(title) },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xE61B2853))
                ) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 20.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(title, color = Color(0xFF79D9FF), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("›", color = Color.White, fontSize = 24.sp)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    MaterialTheme {
        HomeScreen(role = "Преподаватель")
    }
}