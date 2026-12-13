package com.example.cosmos.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cosmos.entities.StudentEntity
import com.example.cosmos.entities.SpecialtyCatalog
import com.example.cosmos.entities.TeacherEntity
import com.example.cosmos.repos.CollegeRepository
import com.example.cosmos.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    repository: CollegeRepository,
    role: String,
    profileId: Long?,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var student by remember { mutableStateOf<StudentEntity?>(null) }
    var teacher by remember { mutableStateOf<TeacherEntity?>(null) }
    var loadingError by remember { mutableStateOf("") }
    var savedMessage by remember { mutableStateOf("") }

    var fio by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var specialtyCode by remember { mutableStateOf("") }
    var specialtyMenu by remember { mutableStateOf(false) }
    var isBudget by remember { mutableStateOf(true) }

    var specialties by remember { mutableStateOf("") }
    var hours by remember { mutableStateOf("") }
    var salary by remember { mutableStateOf("") }

    LaunchedEffect(role, profileId) {
        if (profileId == null) {
            loadingError = "Профиль не выбран. Выйдите и войдите снова."
        } else if (role == "Студент") {
            val item = repository.studentById(profileId)
            student = item
            if (item != null) {
                fio = item.fio
                birthDate = item.birthDate
                group = item.groupName
                course = item.course.toString()
                specialtyCode = SpecialtyCatalog.display(item.specialtyCode)
                isBudget = item.isBudget
            } else loadingError = "Профиль студента не найден."
        } else if (role == "Преподаватель") {
            val item = repository.teacherById(profileId)
            teacher = item
            if (item != null) {
                fio = item.fio
                specialties = item.specialties
                hours = item.hours.toString()
                salary = item.salary.toString()
            } else loadingError = "Профиль преподавателя не найден."
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("МОЙ ПРОФИЛЬ", color = AccentColor, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Назад", color = AccentColor) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundColor)
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(18.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Личные данные", color = MainTextColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp))

            if (loadingError.isNotBlank()) {
                Text(loadingError, color = ErrorColor)
            } else {
                OutlinedTextField(
                    value = fio, onValueChange = { fio = it },
                    label = { Text("ФИО") }, modifier = Modifier.fillMaxWidth()
                )

                if (role == "Студент") {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = birthDate, onValueChange = { birthDate = it },
                        label = { Text("Дата рождения") }, modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = group, onValueChange = { group = it },
                        label = { Text("Группа") }, modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = course, onValueChange = { course = it },
                        label = { Text("Курс") }, modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    ExposedDropdownMenuBox(expanded = specialtyMenu, onExpandedChange = { specialtyMenu = it }) {
                        OutlinedTextField(
                            value = specialtyCode, onValueChange = {}, readOnly = true,
                            label = { Text("Специальность") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = specialtyMenu) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = specialtyMenu, onDismissRequest = { specialtyMenu = false }) {
                            SpecialtyCatalog.names.forEach { item ->
                                DropdownMenuItem(text = { Text(item) }, onClick = { specialtyCode = item; specialtyMenu = false })
                            }
                        }
                    }
                    Row {
                        RadioButton(
                            selected = isBudget,
                            onClick = { isBudget = true },
                            colors = RadioButtonDefaults.colors(selectedColor = AccentColor)
                        )
                        Text("Бюджет", color = MainTextColor)
                        Spacer(Modifier.width(14.dp))
                        RadioButton(
                            selected = !isBudget,
                            onClick = { isBudget = false },
                            colors = RadioButtonDefaults.colors(selectedColor = AccentColor)
                        )
                        Text("Внебюджет", color = MainTextColor)
                    }
                } else if (role == "Преподаватель") {
                    Spacer(Modifier.height(8.dp))
                    ExposedDropdownMenuBox(expanded = specialtyMenu, onExpandedChange = { specialtyMenu = it }) {
                        OutlinedTextField(
                            value = specialties, onValueChange = {}, readOnly = true,
                            label = { Text("Специальность") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = specialtyMenu) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = specialtyMenu, onDismissRequest = { specialtyMenu = false }) {
                            SpecialtyCatalog.names.forEach { item ->
                                DropdownMenuItem(text = { Text(item) }, onClick = { specialties = item; specialtyMenu = false })
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = hours, onValueChange = { hours = it },
                        label = { Text("Нагрузка (ч/год)") }, modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = salary, onValueChange = { salary = it },
                        label = { Text("Зарплата") }, modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = {
                        savedMessage = ""
                        if (fio.isBlank()) {
                            savedMessage = "Введите ФИО"
                        } else if (role == "Студент") {
                            val current = student
                            val c = course.toIntOrNull()
                            if (current == null) {
                                savedMessage = "Не удалось загрузить профиль"
                            } else if (c == null || c !in 1..4) {
                                savedMessage = "Курс должен быть от 1 до 4"
                            } else if (group.isBlank() || specialtyCode.isBlank()) {
                                savedMessage = "Заполните группу и специальность"
                            } else {
                                scope.launch {
                                    repository.updateStudent(
                                        current.copy(
                                            fio = fio.trim(),
                                            birthDate = birthDate.trim(),
                                            groupName = group.trim(),
                                            course = c,
                                            specialtyCode = specialtyCode.trim(),
                                            isBudget = isBudget
                                        )
                                    )
                                    savedMessage = "Профиль сохранён"
                                }
                            }
                        } else if (role == "Преподаватель") {
                            val current = teacher
                            val h = hours.toIntOrNull()
                            val s = salary.toIntOrNull()
                            if (current == null) {
                                savedMessage = "Не удалось загрузить профиль"
                            } else if (specialties.isBlank() || h == null || s == null) {
                                savedMessage = "Проверьте специальности, нагрузку и зарплату"
                            } else {
                                scope.launch {
                                    repository.updateTeacher(
                                        current.copy(
                                            fio = fio.trim(),
                                            specialties = specialties.trim(),
                                            hours = h,
                                            salary = s
                                        )
                                    )
                                    savedMessage = "Профиль сохранён"
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentColor)
                ) { Text("СОХРАНИТЬ ИЗМЕНЕНИЯ", color = BackgroundColor) }

                if (savedMessage.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(savedMessage, color = if (savedMessage == "Профиль сохранён") SuccessColor else ErrorColor)
                }
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    MaterialTheme {
        ProfileScreen(repository = null as CollegeRepository, role = "Студент", profileId = 1, onBack = {})
    }
}