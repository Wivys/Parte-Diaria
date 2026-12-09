package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ActivityCodeEntity
import com.example.data.DailyEntryEntity
import com.example.data.ProductionDraft
import com.example.data.ProductionEntryEntity
import com.example.data.SbCodeEntity
import com.example.data.TimeEntryDraft
import com.example.domain.FieldCalculations
import com.example.ui.theme.MonoFontFamily

@Composable
fun TimeTableInputSection(
    dateIso: String,
    codes: List<ActivityCodeEntity>,
    draft: TimeEntryDraft,
    onDraftChange: (TimeEntryDraft) -> Unit,
    editingEntry: DailyEntryEntity?,
    lastEntryEndMinutes: Int?,
    onManageCodes: () -> Unit,
    onCancelEdit: () -> Unit,
    onSave: (DailyEntryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var editCodeText by remember { mutableStateOf("") }
    var editDescription by remember { mutableStateOf("") }
    var editStartTimeText by remember { mutableStateOf("") }
    var editEndTimeText by remember { mutableStateOf("") }

    var codeMenuExpanded by remember { mutableStateOf(false) }
    var activeTimePicker by remember { mutableStateOf<TableTimeTarget?>(null) }
    var attemptedSubmit by remember { mutableStateOf(false) }

    val isEditing = editingEntry != null

    LaunchedEffect(editingEntry) {
        if (editingEntry != null) {
            editCodeText = editingEntry.code
            editDescription = editingEntry.description
            editStartTimeText = FieldCalculations.formatMinutesAsClock(editingEntry.startMinutes)
            editEndTimeText = FieldCalculations.formatMinutesAsClock(editingEntry.endMinutes)
            attemptedSubmit = false
        }
    }

    // Pré-preenche hora início com a hora final do último registro apenas quando o rascunho está vazio
    LaunchedEffect(dateIso, lastEntryEndMinutes, editingEntry) {
        if (editingEntry == null && lastEntryEndMinutes != null && draft.isEmpty) {
            onDraftChange(
                TimeEntryDraft(
                    startTime = FieldCalculations.formatMinutesAsClock(lastEntryEndMinutes)
                )
            )
        }
    }

    val activeCodeText = if (isEditing) editCodeText else draft.code
    val selectedCode: ActivityCodeEntity? = remember(activeCodeText, codes, editingEntry) {
        if (activeCodeText.isBlank()) {
            null
        } else {
            codes.firstOrNull { it.code.equals(activeCodeText, ignoreCase = true) }
                ?: if (editingEntry != null && editingEntry.code.equals(activeCodeText, ignoreCase = true)) {
                    ActivityCodeEntity(
                        id = 0,
                        code = editingEntry.code,
                        label = editingEntry.codeLabel,
                        category = editingEntry.codeCategory
                    )
                } else {
                    ActivityCodeEntity(
                        id = 0,
                        code = activeCodeText.trim().uppercase(),
                        label = ""
                    )
                }
        }
    }
    val description = if (isEditing) editDescription else draft.description
    val startTimeText = if (isEditing) editStartTimeText else draft.startTime
    val endTimeText = if (isEditing) editEndTimeText else draft.endTime

    fun updateCode(codeValue: String) {
        if (isEditing) editCodeText = codeValue
        else onDraftChange(draft.copy(code = codeValue))
    }

    fun updateDescription(value: String) {
        if (isEditing) editDescription = value
        else onDraftChange(draft.copy(description = value))
    }

    fun updateStartTime(value: String) {
        if (isEditing) editStartTimeText = value
        else onDraftChange(draft.copy(startTime = value))
    }

    fun updateEndTime(value: String) {
        if (isEditing) editEndTimeText = value
        else onDraftChange(draft.copy(endTime = value))
    }

    val startMinutes = remember(startTimeText) { FieldCalculations.parseClockInput(startTimeText) }
    val endMinutes = remember(endTimeText) { FieldCalculations.parseClockInput(endTimeText) }
    val durationCalc = remember(startMinutes, endMinutes) {
        if (startMinutes != null && endMinutes != null) {
            FieldCalculations.calculateDuration(startMinutes, endMinutes)
        } else null
    }

    val startFormatInvalid = startTimeText.isNotBlank() && startMinutes == null &&
        (attemptedSubmit || startTimeText.length >= 4)
    val endFormatInvalid = endTimeText.isNotBlank() && endMinutes == null &&
        (attemptedSubmit || endTimeText.length >= 4)

    val errorMessage = when {
        attemptedSubmit && selectedCode == null -> stringResource(R.string.error_code_required)
        startFormatInvalid || endFormatInvalid -> stringResource(R.string.error_time_format)
        attemptedSubmit && startMinutes == null -> stringResource(R.string.error_start_required)
        attemptedSubmit && startMinutes != null && endMinutes == null -> stringResource(R.string.error_end_required)
        startMinutes != null && endMinutes != null && startMinutes == endMinutes ->
            stringResource(R.string.error_same_time)
        else -> null
    }

    val dividerColor = MaterialTheme.colorScheme.outlineVariant

    fun submitCurrentEntry() {
        attemptedSubmit = true
        val code = selectedCode
        val s = startMinutes
        val e = endMinutes
        val dur = durationCalc
        if (code != null && s != null && e != null && dur != null) {
            val isNewEntry = editingEntry == null
            onSave(
                DailyEntryEntity(
                    id = editingEntry?.id ?: 0L,
                    dateIso = editingEntry?.dateIso ?: dateIso,
                    code = code.code,
                    codeLabel = code.label,
                    codeCategory = code.category,
                    description = description.trim(),
                    startMinutes = s,
                    endMinutes = e,
                    durationMinutes = dur.minutes,
                    crossesMidnight = dur.crossesMidnight,
                    createdAt = editingEntry?.createdAt ?: System.currentTimeMillis()
                )
            )
            attemptedSubmit = false
            if (isNewEntry) {
                onDraftChange(
                    TimeEntryDraft(
                        startTime = FieldCalculations.formatMinutesAsClock(e)
                    )
                )
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .testTag("time_table_input_section")
    ) {
        // Linha limpa com as mesmas 4 colunas do cabeçalho: COD | DESCRIÇÃO | HORÁRIO | TOTAL
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Coluna 1: COD
            Box(
                modifier = Modifier
                    .weight(0.68f)
                    .heightIn(min = 48.dp)
                    .testTag("code_selector_field")
                    .clickable { codeMenuExpanded = true },
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = selectedCode?.code ?: stringResource(R.string.col_cod_short),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = if (selectedCode != null) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 14.sp
                        ),
                        color = if (selectedCode != null) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = stringResource(R.string.picker_code_title),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        modifier = Modifier.size(16.dp)
                    )
                }

                DropdownMenu(
                    expanded = codeMenuExpanded,
                    onDismissRequest = { codeMenuExpanded = false },
                    modifier = Modifier.testTag("code_dropdown_menu")
                ) {
                    codes.forEach { item ->
                        val isSelected = item.code.equals(selectedCode?.code, ignoreCase = true)
                        DropdownMenuItem(
                            modifier = Modifier.testTag("code_option_${item.code.lowercase()}"),
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = item.code,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (item.label.isNotBlank()) {
                                        Text(
                                            text = "— ${item.label}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            },
                            onClick = {
                                updateCode(item.code)
                                codeMenuExpanded = false
                            }
                        )
                    }
                    HorizontalDivider()
                    DropdownMenuItem(
                        modifier = Modifier.testTag("manage_codes_from_dropdown"),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        text = {
                            Text(
                                text = stringResource(R.string.picker_code_manage_link),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        },
                        onClick = {
                            codeMenuExpanded = false
                            onManageCodes()
                        }
                    )
                }
            }

            // Coluna 2: DESCRIÇÃO
            Box(
                modifier = Modifier
                    .weight(1.42f)
                    .heightIn(min = 48.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (description.isEmpty()) {
                    Text(
                        text = stringResource(R.string.hint_description_short),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = description,
                    onValueChange = { updateDescription(it) },
                    maxLines = 2,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("description_input")
                )
            }

            // Coluna 3: HORÁRIO (Início + Final com ícone de relógio limpo ao lado)
            Column(
                modifier = Modifier.weight(1.14f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CleanInlineTimeField(
                    value = startTimeText,
                    placeholder = stringResource(R.string.hint_time_start),
                    onValueChange = { updateStartTime(it.filter { c -> c.isDigit() || c == ':' }.take(5)) },
                    onPickClock = { activeTimePicker = TableTimeTarget.START },
                    inputTag = "start_time_input",
                    pickerTag = "start_time_picker_button"
                )
                CleanInlineTimeField(
                    value = endTimeText,
                    placeholder = stringResource(R.string.hint_time_end),
                    onValueChange = { updateEndTime(it.filter { c -> c.isDigit() || c == ':' }.take(5)) },
                    onPickClock = { activeTimePicker = TableTimeTarget.END },
                    inputTag = "end_time_input",
                    pickerTag = "end_time_picker_button",
                    imeAction = ImeAction.Done,
                    onImeDone = {
                        if (selectedCode != null && startMinutes != null && endMinutes != null && durationCalc != null) {
                            submitCurrentEntry()
                        }
                    }
                )
            }

            // Coluna 4: TOTAL (ex.: 06h30)
            Column(
                modifier = Modifier
                    .weight(0.76f)
                    .heightIn(min = 48.dp)
                    .testTag("calculated_time_total"),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = durationCalc?.let { FieldCalculations.formatDurationCompact(it.minutes) }
                        ?: "--h--",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = if (durationCalc != null) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 14.sp
                    ),
                    color = if (durationCalc != null) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    },
                    textAlign = TextAlign.End,
                    maxLines = 1
                )
                if (durationCalc?.crossesMidnight == true) {
                    Text(
                        text = stringResource(R.string.next_day_badge),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (lastEntryEndMinutes != null && startTimeText.isBlank() && editingEntry == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = stringResource(
                        R.string.action_use_last_end,
                        FieldCalculations.formatMinutesAsClock(lastEntryEndMinutes)
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .testTag("use_last_end_chip")
                        .clickable {
                            updateStartTime(FieldCalculations.formatMinutesAsClock(lastEntryEndMinutes))
                        }
                        .padding(vertical = 4.dp, horizontal = 4.dp)
                )
            }
        }

        if (errorMessage != null) {
            HorizontalDivider(color = dividerColor)
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }

        SheetAddFooterBar(
            isEditing = editingEntry != null,
            onSubmit = { submitCurrentEntry() },
            onCancelEdit = {
                attemptedSubmit = false
                onCancelEdit()
            },
            submitTestTag = "save_entry_button",
            cancelTestTag = "cancel_edit_button"
        )
    }

    activeTimePicker?.let { target ->
        val defaultMinutes = when (target) {
            TableTimeTarget.START ->
                startMinutes ?: lastEntryEndMinutes ?: FieldCalculations.currentTimeMinutes()
            TableTimeTarget.END ->
                endMinutes ?: startMinutes ?: FieldCalculations.currentTimeMinutes()
        }
        SheetClockPickerDialog(
            title = stringResource(
                if (target == TableTimeTarget.START) R.string.time_picker_start_title
                else R.string.time_picker_end_title
            ),
            initialMinutes = defaultMinutes,
            onConfirm = { picked ->
                val formatted = FieldCalculations.formatMinutesAsClock(picked)
                when (target) {
                    TableTimeTarget.START -> updateStartTime(formatted)
                    TableTimeTarget.END -> updateEndTime(formatted)
                }
                activeTimePicker = null
            },
            onDismiss = { activeTimePicker = null }
        )
    }
}

@Composable
fun SbDropdownCell(
    selectedSb: String,
    sbs: List<SbCodeEntity>,
    onSelectSb: (String) -> Unit,
    onManageSbs: () -> Unit,
    placeholder: String = "-",
    testTagName: String = "sb_selector_field",
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTagName)
            .clickable { expanded = true }
            .padding(horizontal = 4.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = selectedSb.ifBlank { placeholder },
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = if (selectedSb.isNotBlank()) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 13.sp
                ),
                color = if (selectedSb.isNotBlank()) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = stringResource(R.string.picker_sb_title),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.testTag("${testTagName}_menu")
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(R.string.picker_sb_none),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                onClick = {
                    onSelectSb("")
                    expanded = false
                }
            )
            if (sbs.isNotEmpty()) {
                HorizontalDivider()
            }
            sbs.forEach { sbItem ->
                val isSelected = sbItem.code.equals(selectedSb, ignoreCase = true)
                DropdownMenuItem(
                    modifier = Modifier.testTag("sb_option_${sbItem.code.lowercase()}"),
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = sbItem.code,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (sbItem.label.isNotBlank()) {
                                Text(
                                    text = "— ${sbItem.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        onSelectSb(sbItem.code)
                        expanded = false
                    }
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                modifier = Modifier.testTag("manage_sbs_from_dropdown"),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.picker_sb_manage_link),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                onClick = {
                    expanded = false
                    onManageSbs()
                }
            )
        }
    }
}

@Composable
fun ProductionTableInputSection(
    dateIso: String,
    sbs: List<SbCodeEntity>,
    draft: ProductionDraft,
    onDraftChange: (ProductionDraft) -> Unit,
    editingProduction: ProductionEntryEntity?,
    onManageSbs: () -> Unit,
    onCancelEdit: () -> Unit,
    onSave: (ProductionEntryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var editSbText by remember { mutableStateOf("") }
    var editKmInitialText by remember { mutableStateOf("") }
    var editKmFinalText by remember { mutableStateOf("") }
    var attemptedSubmit by remember { mutableStateOf(false) }

    val isEditing = editingProduction != null

    LaunchedEffect(editingProduction) {
        if (editingProduction != null) {
            editSbText = editingProduction.sb
            editKmInitialText = FieldCalculations.kmToRawDigits(editingProduction.kmInitial)
            editKmFinalText = FieldCalculations.kmToRawDigits(editingProduction.kmFinal)
            attemptedSubmit = false
        }
    }

    val sbText = if (isEditing) editSbText else draft.sb
    val kmInitialText = if (isEditing) editKmInitialText else draft.kmInitialDigits
    val kmFinalText = if (isEditing) editKmFinalText else draft.kmFinalDigits

    fun updateSb(value: String) {
        if (isEditing) editSbText = value
        else onDraftChange(draft.copy(sb = value))
    }

    fun updateKmInitial(value: String) {
        val clean = value.filter { it.isDigit() }.take(7)
        if (isEditing) editKmInitialText = clean
        else onDraftChange(draft.copy(kmInitialDigits = clean))
    }

    fun updateKmFinal(value: String) {
        val clean = value.filter { it.isDigit() }.take(7)
        if (isEditing) editKmFinalText = clean
        else onDraftChange(draft.copy(kmFinalDigits = clean))
    }

    val kmInitialParsed = remember(kmInitialText) { FieldCalculations.parseKmInput(kmInitialText) }
    val kmFinalParsed = remember(kmFinalText) { FieldCalculations.parseKmInput(kmFinalText) }
    val kmTotal = remember(kmInitialParsed, kmFinalParsed) {
        if (kmInitialParsed != null && kmFinalParsed != null) {
            FieldCalculations.calculateKmTotal(kmInitialParsed, kmFinalParsed)
        } else null
    }

    val errorMessage = when {
        attemptedSubmit && (kmInitialText.isBlank() || kmFinalText.isBlank()) ->
            stringResource(R.string.error_km_pair_required)
        (kmInitialText.isNotBlank() && kmInitialParsed == null) ||
            (kmFinalText.isNotBlank() && kmFinalParsed == null) ->
            stringResource(R.string.error_km_invalid_number)
        else -> null
    }

    val borderColor = MaterialTheme.colorScheme.outline

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .testTag("production_table_input_section")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SbDropdownCell(
                selectedSb = sbText,
                sbs = sbs,
                onSelectSb = { updateSb(it) },
                onManageSbs = onManageSbs,
                placeholder = sbs.firstOrNull()?.code ?: "-",
                testTagName = "sb_input",
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight()
            )

            VerticalDivider(color = borderColor)

            TableTextCellInput(
                value = kmInitialText,
                onValueChange = { updateKmInitial(it) },
                placeholder = "000+000",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = KmPlusVisualTransformation,
                testTagName = "km_initial_input",
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight()
            )

            VerticalDivider(color = borderColor)

            TableTextCellInput(
                value = kmFinalText,
                onValueChange = { updateKmFinal(it) },
                placeholder = "000+000",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = KmPlusVisualTransformation,
                testTagName = "km_final_input",
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight()
            )

            VerticalDivider(color = borderColor)

            Box(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight()
                    .heightIn(min = 48.dp)
                    .testTag("calculated_km_total")
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = kmTotal?.let { FieldCalculations.formatKmTotal(it) } ?: "0.000",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (kmTotal != null) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    textAlign = TextAlign.Center
                )
            }
        }

        if (errorMessage != null) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }

        SheetAddFooterBar(
            isEditing = editingProduction != null,
            onSubmit = {
                attemptedSubmit = true
                val ini = kmInitialParsed
                val fin = kmFinalParsed
                val total = kmTotal
                if (ini != null && fin != null && total != null) {
                    val isNewProduction = editingProduction == null
                    onSave(
                        ProductionEntryEntity(
                            id = editingProduction?.id ?: 0L,
                            dateIso = editingProduction?.dateIso ?: dateIso,
                            sb = sbText.trim().uppercase(),
                            kmInitial = ini,
                            kmFinal = fin,
                            kmTotal = total,
                            createdAt = editingProduction?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                    attemptedSubmit = false
                    if (isNewProduction) {
                        onDraftChange(ProductionDraft())
                    }
                }
            },
            onCancelEdit = {
                attemptedSubmit = false
                onCancelEdit()
            },
            submitTestTag = "save_production_button",
            cancelTestTag = "cancel_production_edit_button"
        )
    }
}

@Composable
fun SheetAddFooterBar(
    isEditing: Boolean,
    onSubmit: () -> Unit,
    onCancelEdit: () -> Unit,
    submitTestTag: String,
    cancelTestTag: String,
    modifier: Modifier = Modifier
) {
    val dividerColor = MaterialTheme.colorScheme.outlineVariant
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        )
        if (!isEditing) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .background(MaterialTheme.colorScheme.surface)
                    .testTag(submitTestTag)
                    .clickable(onClick = onSubmit)
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.action_add_uppercase),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp,
                        fontSize = 15.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .background(MaterialTheme.colorScheme.surface),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag(cancelTestTag)
                        .clickable(onClick = onCancelEdit)
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.action_cancel_uppercase),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.8.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                VerticalDivider(color = dividerColor)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag(submitTestTag)
                        .clickable(onClick = onSubmit)
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.action_save_uppercase),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun CleanInlineTimeField(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    onPickClock: () -> Unit,
    inputTag: String,
    pickerTag: String,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Next,
    onImeDone: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 26.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = MonoFontFamily,
                        fontSize = 13.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    maxLines = 1
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = imeAction
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onImeDone?.invoke() }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(inputTag)
            )
        }
        Box(
            modifier = Modifier
                .size(28.dp)
                .testTag(pickerTag)
                .clickable(onClick = onPickClock),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = stringResource(R.string.cd_pick_time),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

object KmPlusVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val formatted = FieldCalculations.formatKmDigitsForDisplay(raw)
        val plusIndex = formatted.indexOf('+')
        if (plusIndex == -1) {
            return TransformedText(AnnotatedString(formatted), OffsetMapping.Identity)
        }
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safe = offset.coerceIn(0, raw.length)
                return if (safe <= plusIndex) safe else safe + 1
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safe = offset.coerceIn(0, formatted.length)
                return if (safe <= plusIndex) safe else (safe - 1).coerceIn(0, raw.length)
            }
        }
        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}

@Composable
fun TableTextCellInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardOptions: KeyboardOptions,
    testTagName: String,
    modifier: Modifier = Modifier,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = MonoFontFamily,
                    fontSize = 13.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                textAlign = TextAlign.Center
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            visualTransformation = visualTransformation,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = keyboardOptions,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTagName)
        )
    }
}

private enum class TableTimeTarget { START, END }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SheetClockPickerDialog(
    title: String,
    initialMinutes: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val safeMinutes = ((initialMinutes % 1440) + 1440) % 1440
    val pickerState = rememberTimePickerState(
        initialHour = safeMinutes / 60,
        initialMinute = safeMinutes % 60,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(state = pickerState)
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(pickerState.hour * 60 + pickerState.minute) },
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.testTag("confirm_time_picker_button")
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
fun RowActionDialog(
    title: String,
    subtitle: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = MaterialTheme.typography.titleMedium) },
        text = { Text(text = subtitle, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onEdit,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(stringResource(R.string.action_edit))
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onDelete) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
                TextButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    )
}
