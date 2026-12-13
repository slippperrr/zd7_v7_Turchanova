package com.example.cosmos.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.cosmos.entities.SpecialtyCatalog
import com.example.cosmos.entities.SessionManager
import com.example.cosmos.entities.StudentEntity
import com.example.cosmos.entities.TeacherEntity
import com.example.cosmos.repos.CollegeRepository
import kotlinx.coroutines.launch

private val collegeSpecialties = SpecialtyCatalog.names

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(repository: CollegeRepository, onLogin: (String, Long?) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var role by remember { mutableStateOf("Студент") }
    var isRegistration by remember { mutableStateOf(false) }
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fio by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("1") }
    var specialty by remember { mutableStateOf("") }
    var isBudget by remember { mutableStateOf(true) }
    var hours by remember { mutableStateOf("0") }
    var salary by remember { mutableStateOf("0") }
    var specialtyMenu by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF101A46), Color(0xFF263B78), Color(0xFF10152E)))), contentAlignment = Alignment.Center) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("COSMOS", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(20.dp))
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xE61B2853))) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(if (isRegistration) "Создание аккаунта" else "Вход", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Column {
                        listOf("Студент", "Преподаватель", "Приёмная комиссия").forEach { item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = role == item, onClick = { role = item; error = ""; isRegistration = false })
                                Text(item, color = Color.White)
                            }
                        }
                    }
                    Row {
                        TextButton(onClick = { isRegistration = false; error = "" }) { Text("Войти") }
                        TextButton(onClick = { isRegistration = true; error = "" }, enabled = role != "Приёмная комиссия") { Text("Создать аккаунт") }
                    }
                    OutlinedTextField(login, { login = it; error = "" }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Логин") })
                    OutlinedTextField(password, { password = it; error = "" }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Пароль") }, visualTransformation = PasswordVisualTransformation())

                    if (isRegistration && role != "Приёмная комиссия") {
                        OutlinedTextField(fio, { fio = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("ФИО") })
                        if (role == "Студент") {
                            OutlinedTextField(birthDate, { birthDate = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Дата рождения (дд.мм.гггг)") })
                            OutlinedTextField(group, { group = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Группа") })
                            OutlinedTextField(course, { course = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Курс (1–4)") })
                        }
                        ExposedDropdownMenuBox(expanded = specialtyMenu, onExpandedChange = { specialtyMenu = it }) {
                            OutlinedTextField(value = specialty, onValueChange = {}, readOnly = true, label = { Text("Специальность") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = specialtyMenu) }, modifier = Modifier.menuAnchor().fillMaxWidth())
                            ExposedDropdownMenu(expanded = specialtyMenu, onDismissRequest = { specialtyMenu = false }) {
                                collegeSpecialties.forEach { item -> DropdownMenuItem(text = { Text(item) }, onClick = { specialty = item; specialtyMenu = false }) }
                            }
                        }
                        if (role == "Студент") {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(isBudget, { isBudget = true }); Text("Бюджет", color = Color.White)
                                Spacer(Modifier.width(12.dp)); RadioButton(!isBudget, { isBudget = false }); Text("Внебюджет", color = Color.White)
                            }
                        } else {
                            OutlinedTextField(hours, { hours = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Годовая нагрузка, часов") })
                            OutlinedTextField(salary, { salary = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Зарплата") })
                        }
                    }
                    if (role == "Приёмная комиссия" && !isRegistration) Text("Демо-доступ: admin / cosmos123", color = Color(0xFFB8D9FF), fontSize = 12.sp)
                    if (error.isNotBlank()) Text(error, color = Color(0xFFFF9C9C))
                    Button(onClick = {
                        if (busy) return@Button
                        error = ""
                        if (login.isBlank() || password.isBlank()) error = "Введите логин и пароль"
                        else if (isRegistration && role != "Приёмная комиссия") {
                            val c = course.toIntOrNull(); val h = hours.toIntOrNull(); val s = salary.toIntOrNull()
                            when {
                                fio.isBlank() -> error = "Введите ФИО"
                                specialty.isBlank() -> error = "Выберите специальность из списка"
                                role == "Студент" && (birthDate.isBlank() || group.isBlank() || c == null || c !in 1..4) -> error = "Заполните дату рождения, группу и корректный курс"
                                role == "Преподаватель" && (h == null || h < 0 || s == null || s < 0) -> error = "Проверьте нагрузку и зарплату"
                                else -> {
                                    busy = true
                                    scope.launch {
                                        val newId = if (role == "Студент") repository.addStudent(StudentEntity(fio = fio.trim(), birthDate = birthDate.trim(), groupName = group.trim(), course = c!!, specialtyCode = specialty, isBudget = isBudget))
                                        else repository.addTeacher(TeacherEntity(fio = fio.trim(), specialties = specialty, hours = h!!, salary = s!!))
                                        val registrationError = SessionManager.registerAccount(context, login, password, role, newId)
                                        if (registrationError != null) {
                                            if (role == "Студент") repository.studentById(newId)?.let { repository.deleteStudent(it) }
                                            else repository.teacherById(newId)?.let { repository.deleteTeacher(it) }
                                            error = registrationError; busy = false
                                        } else {
                                            SessionManager.saveSession(context, login.trim(), role, newId)
                                            onLogin(role, newId)
                                        }
                                    }
                                }
                            }
                        } else if (SessionManager.authenticate(context, login, password, role, null)) {
                            val accountId = SessionManager.accountProfileId(context, login)
                            SessionManager.saveSession(context, login.trim(), role, accountId)
                            onLogin(role, accountId)
                        } else error = "Неверный логин или пароль"
                    }, Modifier.fillMaxWidth().height(52.dp), enabled = !busy, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF66D2FF))) {
                        Text(if (busy) "СОЗДАНИЕ..." else if (isRegistration) "СОЗДАТЬ АККАУНТ" else "ВОЙТИ", color = Color(0xFF101A36), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
