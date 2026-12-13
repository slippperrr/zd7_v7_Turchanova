package com.example.cosmos.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cosmos.entities.StudentEntity
import com.example.cosmos.entities.SpecialtyCatalog
import com.example.cosmos.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentFormScreen(
    student: StudentEntity? = null,
    onSave: (StudentEntity) -> Unit,
    onBack: () -> Unit
) {
    var fio by remember(student?.studentId) { mutableStateOf(student?.fio ?: "") }
    var birth by remember(student?.studentId) { mutableStateOf(student?.birthDate ?: "") }
    var group by remember(student?.studentId) { mutableStateOf(student?.groupName ?: "") }
    var course by remember(student?.studentId) { mutableStateOf(student?.course?.toString() ?: "1") }
    var specialty by remember(student?.studentId) { mutableStateOf(SpecialtyCatalog.display(student?.specialtyCode ?: "")) }
    var specialtyMenu by remember { mutableStateOf(false) }
    var isBudget by remember(student?.studentId) { mutableStateOf(student?.isBudget ?: true) }
    var error by remember { mutableStateOf("") }

    // Форма находится внутри прокручиваемого StudentsScreen — отдельный scroll не нужен.
    Column(Modifier.fillMaxWidth()) {
        OutlinedTextField(fio, { fio = it }, label = { Text("ФИО") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(birth, { birth = it }, label = { Text("Дата рождения (дд.мм.гггг)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(group, { group = it }, label = { Text("Группа") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(course, { course = it }, label = { Text("Курс") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        ExposedDropdownMenuBox(expanded = specialtyMenu, onExpandedChange = { specialtyMenu = it }) {
            OutlinedTextField(
                value = specialty, onValueChange = {}, readOnly = true,
                label = { Text("Специальность") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = specialtyMenu) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = specialtyMenu, onDismissRequest = { specialtyMenu = false }) {
                SpecialtyCatalog.names.forEach { item ->
                    DropdownMenuItem(text = { Text(item) }, onClick = { specialty = item; specialtyMenu = false })
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row {
            RadioButton(isBudget, { isBudget = true }, colors = RadioButtonDefaults.colors(selectedColor = AccentColor))
            Text("Бюджет", color = MainTextColor)
            Spacer(Modifier.width(12.dp))
            RadioButton(!isBudget, { isBudget = false }, colors = RadioButtonDefaults.colors(selectedColor = AccentColor))
            Text("Внебюджет", color = MainTextColor)
        }
        if (error.isNotEmpty()) Text(error, color = ErrorColor)
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                val c = course.toIntOrNull()
                when {
                    fio.isBlank() -> error = "Введите ФИО"
                    group.isBlank() -> error = "Введите группу"
                    c == null || c !in 1..4 -> error = "Курс 1–4"
                    specialty.isBlank() -> error = "Укажите специальность"
                    else -> onSave(
                        StudentEntity(
                            studentId = student?.studentId ?: 0,
                            fio = fio.trim(), birthDate = birth.trim(),
                            groupName = group.trim(), course = c,
                            specialtyCode = specialty.trim(), isBudget = isBudget
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = AccentColor)
        ) { Text("СОХРАНИТЬ", color = BackgroundColor) }
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Отмена") }
    }
}
