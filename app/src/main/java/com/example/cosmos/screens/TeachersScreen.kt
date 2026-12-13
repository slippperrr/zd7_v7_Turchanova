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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cosmos.entities.SpecialtyCatalog
import com.example.cosmos.entities.TeacherEntity
import com.example.cosmos.repos.CollegeRepository
import com.example.cosmos.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeachersScreen(
    repository: CollegeRepository,
    role: String,
    profileId: Long?,
    onBackClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var teachers by remember { mutableStateOf<List<TeacherEntity>>(emptyList()) }
    var showForm by remember { mutableStateOf(false) }
    var fio by remember { mutableStateOf("") }
    var hours by remember { mutableStateOf("") }
    var salary by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf("") }
    var deleting by remember { mutableStateOf<TeacherEntity?>(null) }
    var specialtyFilter by remember { mutableStateOf<String?>(null) }

    // Для выбора ОДНОЙ специальности в форме
    var selectedSpecialty by remember { mutableStateOf("") }
    var specialtyMenuExpanded by remember { mutableStateOf(false) }

    val canAdd = role == "Приёмная комиссия"
    val canDelete = role == "Приёмная комиссия"

    // Пересчёт специальности при входе
    LaunchedEffect(role, profileId) {
        if (role == "Студент" && profileId != null) {
            val student = repository.studentById(profileId)
            // Приводим specialtyCode студента к названию для корректного сравнения
            specialtyFilter = student?.let { SpecialtyCatalog.display(it.specialtyCode) }
        } else {
            specialtyFilter = null
        }
    }

    LaunchedEffect(specialtyFilter) {
        repository.teachers().collect { list ->
            teachers = if (specialtyFilter != null) {
                list.filter { it.specialties.contains(specialtyFilter!!) }
            } else list
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("ПРЕПОДАВАТЕЛИ", color = AccentColor, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    TextButton(onClick = onBackClick) { Text("Назад", color = AccentColor) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundColor)
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            if (canAdd) {
                Button(
                    onClick = {
                        showForm = !showForm
                        formError = ""
                        selectedSpecialty = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentColor)
                ) {
                    Text(if (showForm) "СКРЫТЬ ФОРМУ" else "ДОБАВИТЬ ПРЕПОДАВАТЕЛЯ")
                }
            }

            if (showForm && canAdd) {
                Text("Новый преподаватель", color = MainTextColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Заполните все поля, затем нажмите «Сохранить».", color = SecondaryTextColor, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    fio, { fio = it },
                    label = { Text("ФИО") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                // 🔽 Выпадающий список — только одна специальность
                ExposedDropdownMenuBox(
                    expanded = specialtyMenuExpanded,
                    onExpandedChange = { specialtyMenuExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedSpecialty,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Специальность") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = specialtyMenuExpanded)
                        },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = specialtyMenuExpanded,
                        onDismissRequest = { specialtyMenuExpanded = false }
                    ) {
                        SpecialtyCatalog.names.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = {
                                    selectedSpecialty = item
                                    specialtyMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    hours, { hours = it },
                    label = { Text("Нагрузка (ч/год)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    salary, { salary = it },
                    label = { Text("Зарплата") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                Button(onClick = {
                    val h = hours.toIntOrNull()
                    val s = salary.toIntOrNull()
                    when {
                        fio.isBlank() -> formError = "Введите ФИО преподавателя"
                        selectedSpecialty.isBlank() -> formError = "Выберите специальность"
                        h == null || h < 0 -> formError = "Нагрузка должна быть числом"
                        s == null || s < 0 -> formError = "Зарплата должна быть числом"
                        else -> {
                            formError = ""
                            scope.launch {
                                repository.addTeacher(
                                    TeacherEntity(
                                        fio = fio.trim(),
                                        specialties = selectedSpecialty,   // одна специальность
                                        hours = h,
                                        salary = s
                                    )
                                )
                                fio = ""
                                selectedSpecialty = ""
                                hours = ""
                                salary = ""
                                showForm = false
                            }
                        }
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("СОХРАНИТЬ") }

                if (formError.isNotBlank()) Text(formError, color = ErrorColor)
                TextButton(
                    onClick = {
                        showForm = false
                        formError = ""
                        selectedSpecialty = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Отмена") }
            }

            Spacer(Modifier.height(16.dp))
            teachers.forEach { teacher ->
                Card(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardColor)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(teacher.fio, color = MainTextColor, fontWeight = FontWeight.Bold)
                        Text("Специальность: ${teacher.specialties}", color = SecondaryTextColor, fontSize = 12.sp)
                        Text("Нагрузка: ${teacher.hours} ч", color = SecondaryTextColor, fontSize = 12.sp)
                        Text(
                            if (teacher.hasBonus) "Премия: ${teacher.bonusAmount} ₽" else "В пределах нормы",
                            color = if (teacher.hasBonus) SuccessColor else SecondaryTextColor,
                            fontSize = 12.sp
                        )
                        if (canDelete) {
                            TextButton(onClick = { deleting = teacher }) {
                                Text("Удалить", color = ErrorColor)
                            }
                        }
                    }
                }
            }
            if (teachers.isEmpty()) Text("Преподаватели не найдены", color = SecondaryTextColor)
        }
    }

    deleting?.let { teacher ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Удалить преподавателя?") },
            text = { Text("Запись «${teacher.fio}» будет удалена без возможности восстановления.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { repository.deleteTeacher(teacher) }
                    deleting = null
                }) { Text("Удалить", color = ErrorColor) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Отмена") } }
        )
    }
}