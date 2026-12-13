package com.example.cosmos.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cosmos.repos.CollegeRepository
import com.example.cosmos.entities.SpecialtyCatalog
import com.example.cosmos.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpecialtiesScreen(repo: CollegeRepository, onBackClick: () -> Unit) {
    var counts by remember { mutableStateOf<List<Pair<String, Int>>>(emptyList()) }
    LaunchedEffect(Unit) {
        val res = repo.countBySpecialty()
        counts = res.map { SpecialtyCatalog.display(it.specialtyCode) to it.count }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("СПЕЦИАЛЬНОСТИ", color = AccentColor, fontWeight = FontWeight.Bold) },
                navigationIcon = { TextButton(onClick = onBackClick) { Text("Назад", color = AccentColor) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundColor)
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState())) {
            Text("Количество студентов по специальностям",
                color = MainTextColor, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            counts.forEach { (code, count) ->
                Card(Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = CardColor),
                    shape = RoundedCornerShape(12.dp)) {
                    Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(code, color = AccentColor, fontWeight = FontWeight.Bold)
                        Text("$count студентов", color = MainTextColor)
                    }
                }
            }
            if (counts.isEmpty()) Text("Данных пока нет", color = SecondaryTextColor)
        }
    }
}

