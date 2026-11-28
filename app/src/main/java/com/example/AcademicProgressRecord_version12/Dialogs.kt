package com.example.AcademicProgressRecord_version12

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

private fun String.toDecimalOrNull(): Double? = replace(',', '.').trim().toDoubleOrNull()
private fun Double.clean(): String = if (this % 1.0 == 0.0) toInt().toString() else toString()

@Composable
fun ItemMenu(onEdit: () -> Unit, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = "Дії")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Редагувати") },
                onClick = { expanded = false; onEdit() }
            )
            DropdownMenuItem(
                text = { Text("Видалити") },
                onClick = { expanded = false; onDelete() }
            )
        }
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    text: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Видалити") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Скасувати") } }
    )
}

@Composable
fun SubjectEditorDialog(
    initial: Subject?,
    onDismiss: () -> Unit,
    onConfirm: (Subject) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var target by remember { mutableStateOf(initial?.targetScore?.toString() ?: "90") }
    var minAtt by remember { mutableStateOf(initial?.minAttendancePercent?.toString() ?: "75") }

    val targetValue = target.toIntOrNull()
    val minAttValue = minAtt.toIntOrNull()
    val valid = name.isNotBlank() && targetValue in 1..100 && minAttValue in 0..100

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Новий предмет" else "Редагування предмета") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Назва") }, singleLine = true
                )
                OutlinedTextField(
                    value = target, onValueChange = { target = it },
                    label = { Text("Цільовий бал (1-100)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = minAtt, onValueChange = { minAtt = it },
                    label = { Text("Мін. відвідуваність, % (0-100)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = {
                    val base = initial ?: Subject(id = 0, name = "", targetScore = 0)
                    onConfirm(
                        base.copy(
                            name = name.trim(),
                            targetScore = targetValue!!,
                            minAttendancePercent = minAttValue!!
                        )
                    )
                }
            ) { Text("Зберегти") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Скасувати") } }
    )
}

@Composable
fun ComponentEditorDialog(
    initial: GradeComponent?,
    subjectId: Int,
    onDismiss: () -> Unit,
    onConfirm: (GradeComponent) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var weight by remember { mutableStateOf(initial?.weight?.clean() ?: "") }
    var maxScore by remember { mutableStateOf(initial?.maxScore?.clean() ?: "100") }
    var score by remember { mutableStateOf(initial?.score?.clean() ?: "") }

    val weightValue = weight.toDecimalOrNull()
    val maxValue = maxScore.toDecimalOrNull()
    val scoreValue = score.toDecimalOrNull()

    val valid = name.isNotBlank() &&
            weightValue != null && weightValue > 0 && weightValue <= 100 &&
            maxValue != null && maxValue > 0 &&
            (score.isBlank() || (scoreValue != null && scoreValue in 0.0..maxValue))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Нова оцінка" else "Редагування оцінки") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Компонент (Лабораторні, Екзамен...)") }, singleLine = true
                )
                OutlinedTextField(
                    value = weight, onValueChange = { weight = it },
                    label = { Text("Вага, % (1-100)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = maxScore, onValueChange = { maxScore = it },
                    label = { Text("Максимальний бал") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = score, onValueChange = { score = it },
                    label = { Text("Отриманий бал (порожньо = ще не здано)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = {
                    onConfirm(
                        GradeComponent(
                            id = initial?.id ?: 0,
                            subjectId = subjectId,
                            name = name.trim(),
                            weight = weightValue!!,
                            maxScore = maxValue!!,
                            score = if (score.isBlank()) null else scoreValue
                        )
                    )
                }
            ) { Text("Зберегти") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Скасувати") } }
    )
}