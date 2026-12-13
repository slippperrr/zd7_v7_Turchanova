package com.example.cosmos.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cosmos.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutCollegeScreen(onBackClick: () -> Unit = {}) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("О КОЛЛЕДЖЕ", color = AccentColor, fontWeight = FontWeight.Bold) },
                navigationIcon = { TextButton(onClick = onBackClick) { Text("Назад", color = AccentColor) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundColor)
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(20.dp).verticalScroll(rememberScrollState())) {
            Text("АЭРОКОЛЛЕДЖ", color = AccentColor, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))


            // Карточка 1
            Card(Modifier.fillMaxWidth().padding(bottom = 12.dp), shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardColor)) {
                Column(Modifier.padding(18.dp)) {
                    Text("О нас", color = AccentColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Современное образовательное пространство с техническими, IT и авиационными направлениями.",
                        color = MainTextColor, fontSize = 14.sp)
                }
            }

            // Карточка 2
            Card(Modifier.fillMaxWidth().padding(bottom = 12.dp), shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardColor)) {
                Column(Modifier.padding(18.dp)) {
                    Text("Направления подготовки", color = AccentColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Информационные системы и программирование\n\n" +
                            "Эксплуатация беспилотных авиационных систем\n\n" +
                            "Радиотехника\n\n" +
                            "Экономика и бухгалтерский учёт" +
                            "Техническое обслуживание и ремонт автотранспорта",

                        color = MainTextColor, fontSize = 14.sp, lineHeight = 20.sp)
                }
            }

            // Карточка 3
            Card(Modifier.fillMaxWidth().padding(bottom = 12.dp), shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardColor)) {
                Column(Modifier.padding(18.dp)) {
                    Text("Преимущества обучения", color = AccentColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("• Практическая подготовка\n\n" +
                            "• Современные технологии\n\n" +
                            "• Опытные преподаватели\n\n" +
                            "• Возможность профессионального развития",
                        color = MainTextColor, fontSize = 14.sp, lineHeight = 20.sp)
                }
            }

            // Карточка 4
            Card(Modifier.fillMaxWidth().padding(bottom = 12.dp), shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardColor)) {
                Column(Modifier.padding(18.dp)) {
                    Text("Контактная информация", color = AccentColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Адрес: информация уточняется\n\n" +
                            "Телефон: информация уточняется\n\n" +
                            "Электронная почта: information@aerocollege.ru",
                        color = MainTextColor, fontSize = 14.sp, lineHeight = 20.sp)
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AboutCollegeScreenPreview() {
    MaterialTheme {
        AboutCollegeScreen()
    }
}