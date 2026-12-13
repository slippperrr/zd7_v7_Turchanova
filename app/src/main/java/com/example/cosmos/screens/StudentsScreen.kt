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
import com.example.cosmos.entities.StudentEntity
import com.example.cosmos.entities.SpecialtyCatalog
import com.example.cosmos.repos.CollegeRepository
import com.example.cosmos.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentsScreen(
    repository: CollegeRepository,
    role: String,
    profileId: Long?,       // <-- чтобы фильтровать по специальности преподавателя
    onBackClick: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var search by remember { mutableStateOf("") }
    var students by remember { mutableStateOf<List<StudentEntity>>(emptyList()) }
    var editing by remember { mutableStateOf<StudentEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<StudentEntity?>(null) }
    var specialtyFilter by remember { mutableStateOf<String?>(null) }

    // Только приёмная комиссия может добавлять/менять
    val canAdd = role == "Приёмная комиссия"
    val canManage = role == "Приёмная комиссия"

    // 🔁 Пересчитываем специальность при каждом входе (в т.ч. после смены в профиле)
    LaunchedEffect(role, profileId) {
        if (role == "Преподаватель" && profileId != null) {
            val teacher = repository.teacherById(profileId)
            specialtyFilter = teacher?.specialties
        } else {
            specialtyFilter = null
        }
    }

    LaunchedEffect(search, specialtyFilter) {
        repository.searchStudents(search).collect { list ->
            students = if (specialtyFilter != null) {
                // Разбиваем строку специальностей через запятую
                val codes = specialtyFilter!!.split(",").map { it.trim() }
                list.filter { it.specialtyCode in codes }
            } else list
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("СТУДЕНТЫ", color = AccentColor, fontWeight = FontWeight.Bold) },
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
            OutlinedTextField(
                search, { search = it },
                label = { Text("Поиск по ФИО или группе") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(12.dp))

            if (canAdd) {
                Button(
                    onClick = { editing = null; showForm = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("ДОБАВИТЬ СТУДЕНТА") }
                Spacer(Modifier.height(16.dp))
            }

            if (showForm && canAdd) {
                Text(
                    if (canManage && editing != null) "Редактирование студента" else "Новый студент",
                    color = MainTextColor, fontWeight = FontWeight.Bold, fontSize = 20.sp
                )
                Spacer(Modifier.height(8.dp))
                StudentFormScreen(
                    student = if (canManage) editing else null,
                    onSave = { student ->
                        scope.launch {
                            if (canManage && editing != null) {
                                repository.updateStudent(student.copy(studentId = editing!!.studentId))
                            } else {
                                repository.addStudent(student.copy(studentId = 0))
                            }
                            showForm = false
                            editing = null
                        }
                    },
                    onBack = { showForm = false; editing = null }
                )
            }

            students.groupBy { it.groupName }.forEach { (group, list) ->
                Text("Группа $group", color = AccentColor, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                list.forEach { student ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = CardColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(student.fio, color = MainTextColor, fontWeight = FontWeight.Bold)
                                Text(
                                    "Курс ${student.course} • ${SpecialtyCatalog.display(student.specialtyCode)}",
                                    color = SecondaryTextColor, fontSize = 12.sp
                                )
                                Text(
                                    if (student.isBudget) "Бюджет" else "Внебюджет",
                                    color = if (student.isBudget) SuccessColor else ErrorColor,
                                    fontSize = 12.sp
                                )
                            }
                            if (canManage) {
                                Column {
                                    TextButton(onClick = { editing = student; showForm = true }) { Text("Изменить") }
                                    TextButton(onClick = { deleting = student }) { Text("Удалить", color = ErrorColor) }
                                }
                            }
                        }
                    }
                }
            }
            if (students.isEmpty()) Text("Студенты не найдены", color = SecondaryTextColor)
        }
    }

    deleting?.let { student ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Удалить студента?") },
            text = { Text("Запись «${student.fio}» будет удалена без возможности восстановления.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { repository.deleteStudent(student) }
                    deleting = null
                }) { Text("Удалить", color = ErrorColor) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Отмена") } }
        )
    }
}