package es.ullr.finetryx.ui.transaction

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import es.ullr.finetryx.domain.model.TransactionModel
import es.ullr.finetryx.domain.model.TransactionType
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

private val tagSuggestions = listOf("Comida", "Transporte", "Ocio", "Trabajo")
private val sectionOptions = listOf("Vivienda", "Alimentación", "Transporte", "Ocio", "Otros")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionForm(
    modifier: Modifier = Modifier,
    tags: List<String> = tagSuggestions,
    sections: List<String> = sectionOptions,
    onSubmit: (TransactionModel) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var selectedTag by remember { mutableStateOf<String?>(null) }
    var tagInput by remember { mutableStateOf("") }
    var tagsExpanded by remember { mutableStateOf(false) }
    var selectedSection by remember { mutableStateOf<Long?>(null) }
    var sectionExpanded by remember { mutableStateOf(false) }
    var datePickerOpen by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())

    val amount = amountText.replace(',', '.').toFloatOrNull()
    val canSubmit = name.isNotBlank() && amount != null && amount >= 0f && datePickerState.selectedDateMillis != null

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Nuevo ${selectedType.label()}")

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nombre") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        )

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.toCurrencyInput() },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Importe") },
            suffix = { Text("€ ") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
        )

        OutlinedTextField(
            value = datePickerState.selectedDateMillis?.toDisplayDate().orEmpty(),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Fecha") },
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { datePickerOpen = true }) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Seleccionar fecha",
                    )
                }
            },
        )

        if (datePickerOpen) {
            DatePickerDialog(
                onDismissRequest = { datePickerOpen = false },
                confirmButton = {
                    Button(onClick = { datePickerOpen = false }) {
                        Text("Aceptar")
                    }
                },
                dismissButton = {
                    Button(onClick = { datePickerOpen = false }) {
                        Text("Cancelar")
                    }
                },
            ) {
                DatePicker(state = datePickerState)
            }
        }

        Text("Tipo")
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            TransactionType.entries.forEachIndexed { index, type ->
                SegmentedButton(
                    selected = selectedType == type,
                    onClick = { selectedType = type },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = TransactionType.entries.size),
                ) {
                    Text(type.label())
                }
            }
        }

        ExposedDropdownMenuBox(
            expanded = tagsExpanded,
            onExpandedChange = { tagsExpanded = !tagsExpanded },
        ) {
            OutlinedTextField(
                value = tagInput,
                onValueChange = {
                    tagInput = it
                    tagsExpanded = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                label = { Text("Etiqueta") },
                placeholder = { Text("Escribe o elige una etiqueta") },
                singleLine = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tagsExpanded) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        tagInput.trim().takeIf(String::isNotEmpty)?.let {
                            selectedTag = it
                            tagInput = ""
                            tagsExpanded = false
                        }
                    },
                ),
            )
            ExposedDropdownMenu(
                expanded = tagsExpanded,
                onDismissRequest = { tagsExpanded = false },
            ) {
                tagSuggestions
                    .filter { it.contains(tagInput, ignoreCase = true) }
                    .forEach { suggestion ->
                        AssistChip(
                            onClick = {
                                selectedTag = suggestion
                                tagInput = ""
                                tagsExpanded = false
                            },
                            label = { Text(suggestion) },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
            }
        }
        selectedTag?.let { tag ->
            InputChip(
                selected = true,
                onClick = { selectedTag = null },
                label = { Text(tag) },
                trailingIcon = { Text("×") },
            )
        }

        ExposedDropdownMenuBox(
            expanded = sectionExpanded,
            onExpandedChange = { sectionExpanded = !sectionExpanded },
        ) {
            OutlinedTextField(
                value = selectedSection?.toString() ?: "",
                onValueChange = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                label = { Text("Sección") },
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sectionExpanded) },
            )
            ExposedDropdownMenu(
                expanded = sectionExpanded,
                onDismissRequest = { sectionExpanded = false },
            ) {
                sectionOptions.forEach { section ->
//                    FilterChip(
//                        selected = selectedSection == section,
//                        onClick = {
//                            selectedSection = section
//                            sectionExpanded = false
//                        },
//                        label = { Text(section) },
//                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
//                    )
                }
            }
        }

        Button(
            onClick = {
                onSubmit(
                    TransactionModel(
                        name = name.trim(),
                        amount = amount!!,
                        date = Instant.fromEpochMilliseconds(datePickerState.selectedDateMillis ?: 0L)
                            .toLocalDateTime(TimeZone.UTC)
                            .date,
                        tag = selectedTag,
                        sectionId = selectedSection,
                        type = selectedType,
                    ),
                )
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = canSubmit,
        ) {
            Text("Guardar transacción")
        }
    }

}

private fun String.toCurrencyInput(): String {
    val normalized = replace(',', '.').filter { it.isDigit() || it == '.' }
    val separatorIndex = normalized.indexOf('.')
    if (separatorIndex < 0) return normalized

    return normalized.substring(0, separatorIndex + 1) +
        normalized.substring(separatorIndex + 1).replace(".", "").take(2)
}

private fun Long.toDisplayDate(): String {
    val days = this / 86_400_000L
    val adjustedDays = days + 719468L
    val era = (if (adjustedDays >= 0) adjustedDays else adjustedDays - 146096L) / 146097L
    val dayOfEra = adjustedDays - era * 146097L
    val yearOfEra = (dayOfEra - dayOfEra / 1460L + dayOfEra / 36524L - dayOfEra / 146096L) / 365L
    var year = yearOfEra + era * 400L
    val dayOfYear = dayOfEra - (365L * yearOfEra + yearOfEra / 4L - yearOfEra / 100L)
    val monthPart = (5L * dayOfYear + 2L) / 153L
    val day = dayOfYear - (153L * monthPart + 2L) / 5L + 1L
    val month = monthPart + if (monthPart < 10L) 3L else -9L
    year += if (month <= 2L) 1L else 0L

    return "${day.toString().padStart(2, '0')}/${month.toString().padStart(2, '0')}/$year"
}

private fun TransactionType.label(): String = when (this) {
    TransactionType.INCOME -> "Ingreso"
    TransactionType.EXPENSE -> "Gasto"
    TransactionType.DEBT -> "Deuda"
}
