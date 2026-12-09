package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FrontalDraft
import com.example.data.FrontalEntryEntity
import com.example.domain.FieldCalculations
import com.example.ui.FrontalUiState
import com.example.ui.components.KmPlusVisualTransformation
import com.example.ui.components.RowActionDialog
import com.example.ui.components.SheetAddFooterBar
import com.example.ui.components.TableTextCellInput
import com.example.ui.theme.BoletimThemeTokens
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FrontalScreen(
    uiState: FrontalUiState,
    draft: FrontalDraft,
    onDraftChange: (FrontalDraft) -> Unit,
    editingFrontal: FrontalEntryEntity?,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onSelectDate: (String) -> Unit,
    onJumpToToday: () -> Unit,
    onSaveFrontal: (FrontalEntryEntity) -> Unit,
    onEditFrontal: (FrontalEntryEntity) -> Unit,
    onCancelEditFrontal: () -> Unit,
    onDeleteFrontal: (FrontalEntryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var frontalForAction by remember { mutableStateOf<FrontalEntryEntity?>(null) }

    // Estado local apenas quando editando um bloco já salvo; novos blocos salvam direto no rascunho persistente
    var editVmKmInitialText by remember { mutableStateOf("") }
    var editVmKmFinalText by remember { mutableStateOf("") }
    var editSocariaKmInitialText by remember { mutableStateOf("") }
    var editSocariaKmFinalText by remember { mutableStateOf("") }
    var editObsText by remember { mutableStateOf("") }
    var attemptedSubmit by remember { mutableStateOf(false) }

    val isEditing = editingFrontal != null

    LaunchedEffect(editingFrontal) {
        if (editingFrontal != null) {
            editVmKmInitialText = editingFrontal.vmKmInitial?.let { FieldCalculations.kmToRawDigits(it) }.orEmpty()
            editVmKmFinalText = editingFrontal.vmKmFinal?.let { FieldCalculations.kmToRawDigits(it) }.orEmpty()
            editSocariaKmInitialText = editingFrontal.socariaKmInitial?.let { FieldCalculations.kmToRawDigits(it) }.orEmpty()
            editSocariaKmFinalText = editingFrontal.socariaKmFinal?.let { FieldCalculations.kmToRawDigits(it) }.orEmpty()
            editObsText = editingFrontal.obs
            attemptedSubmit = false
        }
    }

    val vmKmInitialText = if (isEditing) editVmKmInitialText else draft.vmKmInitialDigits
    val vmKmFinalText = if (isEditing) editVmKmFinalText else draft.vmKmFinalDigits
    val socariaKmInitialText = if (isEditing) editSocariaKmInitialText else draft.socariaKmInitialDigits
    val socariaKmFinalText = if (isEditing) editSocariaKmFinalText else draft.socariaKmFinalDigits
    val obsText = if (isEditing) editObsText else draft.obs

    fun updateVmKmInitial(value: String) {
        val clean = value.filter { it.isDigit() }.take(7)
        if (isEditing) editVmKmInitialText = clean
        else onDraftChange(draft.copy(vmKmInitialDigits = clean))
    }

    fun updateVmKmFinal(value: String) {
        val clean = value.filter { it.isDigit() }.take(7)
        if (isEditing) editVmKmFinalText = clean
        else onDraftChange(draft.copy(vmKmFinalDigits = clean))
    }

    fun updateSocariaKmInitial(value: String) {
        val clean = value.filter { it.isDigit() }.take(7)
        if (isEditing) editSocariaKmInitialText = clean
        else onDraftChange(draft.copy(socariaKmInitialDigits = clean))
    }

    fun updateSocariaKmFinal(value: String) {
        val clean = value.filter { it.isDigit() }.take(7)
        if (isEditing) editSocariaKmFinalText = clean
        else onDraftChange(draft.copy(socariaKmFinalDigits = clean))
    }

    fun updateObs(value: String) {
        if (isEditing) editObsText = value
        else onDraftChange(draft.copy(obs = value))
    }

    val vmIniParsed = remember(vmKmInitialText) { FieldCalculations.parseKmInput(vmKmInitialText) }
    val vmFinParsed = remember(vmKmFinalText) { FieldCalculations.parseKmInput(vmKmFinalText) }
    val vmHasAny = vmKmInitialText.isNotBlank() || vmKmFinalText.isNotBlank()
    val vmTotal = remember(vmIniParsed, vmFinParsed) {
        if (vmIniParsed != null && vmFinParsed != null) {
            FieldCalculations.calculateKmTotal(vmIniParsed, vmFinParsed)
        } else null
    }

    val socIniParsed = remember(socariaKmInitialText) { FieldCalculations.parseKmInput(socariaKmInitialText) }
    val socFinParsed = remember(socariaKmFinalText) { FieldCalculations.parseKmInput(socariaKmFinalText) }
    val socHasAny = socariaKmInitialText.isNotBlank() || socariaKmFinalText.isNotBlank()
    val socTotal = remember(socIniParsed, socFinParsed) {
        if (socIniParsed != null && socFinParsed != null) {
            FieldCalculations.calculateKmTotal(socIniParsed, socFinParsed)
        } else null
    }

    val vmPairIncomplete = vmHasAny && (vmIniParsed == null || vmFinParsed == null)
    val socPairIncomplete = socHasAny && (socIniParsed == null || socFinParsed == null)

    val errorMessage = when {
        attemptedSubmit && vmPairIncomplete -> stringResource(R.string.error_km_pair_required)
        attemptedSubmit && socPairIncomplete -> stringResource(R.string.error_km_pair_required)
        attemptedSubmit && vmTotal == null && socTotal == null ->
            stringResource(R.string.error_frontal_empty)
        else -> null
    }

    // Blocos numerados em ordem de criação (#1, #2...), exibidos do mais recente para baixo logo abaixo do bloco ativo
    val indexedBlocksDesc = remember(uiState.entries) {
        uiState.entries.mapIndexed { index, entry -> (index + 1) to entry }.reversed()
    }
    val indexedBlocksAsc = remember(uiState.entries) {
        uiState.entries.mapIndexed { index, entry -> (index + 1) to entry }
    }

    val borderColor = MaterialTheme.colorScheme.outline
    val headerBg = MaterialTheme.colorScheme.surfaceContainerLow

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .testTag("frontal_list"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Cabeçalho de data
            item(key = "frontal_date_bar") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onPreviousDay,
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("frontal_previous_day_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = stringResource(R.string.cd_previous_day)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("frontal_date_picker_trigger")
                                .clickable { showDatePicker = true }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.frontal_header_banner,
                                    FieldCalculations.formatDateNumeric(uiState.selectedDateIso)
                                ),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            if (!uiState.isToday) {
                                Text(
                                    text = stringResource(R.string.action_back_to_today),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clickable { onJumpToToday() }
                                        .padding(top = 2.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onNextDay,
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("frontal_next_day_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = stringResource(R.string.cd_next_day)
                            )
                        }
                    }
                }
            }

            // Bloco ativo para preenchimento (ao clicar em + Adicionar, ele baixa para a lista e abre um bloco limpo aqui)
            item(key = "frontal_active_block") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("frontal_table_card"),
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Cabeçalho: [label] | KM INICIAL | KM FINAL | TOTAL (sem coluna SB)
                        FrontalBlockHeaderRow(
                            cornerLabel = if (editingFrontal != null) {
                                stringResource(R.string.action_edit)
                            } else {
                                stringResource(R.string.frontal_block_tag, uiState.entries.size + 1)
                            },
                            borderColor = borderColor,
                            headerBg = headerBg
                        )

                        HorizontalDivider(color = borderColor)

                        // Linha 1: VM
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .background(MaterialTheme.colorScheme.surfaceContainerLow),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FrontalRowLabelCell(
                                text = stringResource(R.string.frontal_row_vm),
                                headerBg = headerBg
                            )
                            VerticalDivider(color = borderColor)
                            TableTextCellInput(
                                value = vmKmInitialText,
                                onValueChange = { updateVmKmInitial(it) },
                                placeholder = "000+000",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                visualTransformation = KmPlusVisualTransformation,
                                testTagName = "frontal_vm_km_initial_input",
                                modifier = Modifier
                                    .weight(1.05f)
                                    .fillMaxHeight()
                            )
                            VerticalDivider(color = borderColor)
                            TableTextCellInput(
                                value = vmKmFinalText,
                                onValueChange = { updateVmKmFinal(it) },
                                placeholder = "000+000",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                visualTransformation = KmPlusVisualTransformation,
                                testTagName = "frontal_vm_km_final_input",
                                modifier = Modifier
                                    .weight(1.05f)
                                    .fillMaxHeight()
                            )
                            VerticalDivider(color = borderColor)
                            FrontalTotalPreviewCell(
                                value = vmTotal,
                                testTagName = "frontal_vm_km_total",
                                modifier = Modifier
                                    .weight(0.95f)
                                    .fillMaxHeight()
                            )
                        }

                        HorizontalDivider(color = borderColor)

                        // Linha 2: Socaria
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .background(MaterialTheme.colorScheme.surfaceContainerLow),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FrontalRowLabelCell(
                                text = stringResource(R.string.frontal_row_socaria),
                                headerBg = headerBg,
                                compactFont = true
                            )
                            VerticalDivider(color = borderColor)
                            TableTextCellInput(
                                value = socariaKmInitialText,
                                onValueChange = { updateSocariaKmInitial(it) },
                                placeholder = "000+000",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                visualTransformation = KmPlusVisualTransformation,
                                testTagName = "frontal_socaria_km_initial_input",
                                modifier = Modifier
                                    .weight(1.05f)
                                    .fillMaxHeight()
                            )
                            VerticalDivider(color = borderColor)
                            TableTextCellInput(
                                value = socariaKmFinalText,
                                onValueChange = { updateSocariaKmFinal(it) },
                                placeholder = "000+000",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                visualTransformation = KmPlusVisualTransformation,
                                testTagName = "frontal_socaria_km_final_input",
                                modifier = Modifier
                                    .weight(1.05f)
                                    .fillMaxHeight()
                            )
                            VerticalDivider(color = borderColor)
                            FrontalTotalPreviewCell(
                                value = socTotal,
                                testTagName = "frontal_socaria_km_total",
                                modifier = Modifier
                                    .weight(0.95f)
                                    .fillMaxHeight()
                            )
                        }

                        HorizontalDivider(color = borderColor)

                        // Linha OBS: (sem escrever "opcional")
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = stringResource(R.string.frontal_obs_label),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            BasicTextField(
                                value = obsText,
                                onValueChange = { updateObs(it) },
                                maxLines = 3,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 26.dp)
                                    .testTag("frontal_obs_input")
                            )
                        }

                        if (errorMessage != null) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }

                        SheetAddFooterBar(
                            isEditing = editingFrontal != null,
                            onSubmit = {
                                attemptedSubmit = true
                                val validVm = !vmPairIncomplete
                                val validSoc = !socPairIncomplete
                                val hasAtLeastOne = vmTotal != null || socTotal != null
                                if (validVm && validSoc && hasAtLeastOne) {
                                    val isNewBlock = editingFrontal == null
                                    onSaveFrontal(
                                        FrontalEntryEntity(
                                            id = editingFrontal?.id ?: 0L,
                                            dateIso = editingFrontal?.dateIso ?: uiState.selectedDateIso,
                                            vmSb = "",
                                            vmKmInitial = vmIniParsed,
                                            vmKmFinal = vmFinParsed,
                                            vmKmTotal = vmTotal ?: 0.0,
                                            socariaSb = "",
                                            socariaKmInitial = socIniParsed,
                                            socariaKmFinal = socFinParsed,
                                            socariaKmTotal = socTotal ?: 0.0,
                                            obs = obsText.trim(),
                                            createdAt = editingFrontal?.createdAt
                                                ?: System.currentTimeMillis()
                                        )
                                    )
                                    attemptedSubmit = false
                                    if (isNewBlock) {
                                        onDraftChange(FrontalDraft())
                                    }
                                }
                            },
                            onCancelEdit = {
                                attemptedSubmit = false
                                onCancelEditFrontal()
                            },
                            submitTestTag = "save_frontal_button",
                            cancelTestTag = "cancel_frontal_edit_button"
                        )
                    }
                }
            }

            // Blocos já adicionados (cada bloco baixado como um card próprio logo abaixo)
            items(
                items = indexedBlocksDesc,
                key = { (_, entry) -> "frontal_block_${entry.id}" }
            ) { (blockNumber, entry) ->
                val isSelected = editingFrontal?.id == entry.id
                FrontalSavedBlockCard(
                    blockNumber = blockNumber,
                    entry = entry,
                    isSelected = isSelected,
                    borderColor = borderColor,
                    headerBg = headerBg,
                    onClick = { frontalForAction = entry }
                )
            }

            // Resultado final: soma APENAS o total de Socaria de cada bloco adicionado
            item(key = "frontal_socaria_summary_card") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("frontal_summary_card"),
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(headerBg)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.frontal_summary_header),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider(color = borderColor)

                        if (indexedBlocksAsc.isEmpty()) {
                            Text(
                                text = stringResource(R.string.frontal_summary_empty),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        } else {
                            indexedBlocksAsc.forEach { (blockNumber, entry) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = stringResource(R.string.frontal_block_socaria_item, blockNumber),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${FieldCalculations.formatKmTotal(entry.socariaKmTotal)} km",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                HorizontalDivider(color = borderColor)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(BoletimThemeTokens.colors.productionHighlightBg)
                                .testTag("frontal_subtotal_row")
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.frontal_total_label),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${FieldCalculations.formatKmTotal(uiState.totalSocariaKm)} km",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp
                                ),
                                color = BoletimThemeTokens.colors.productionHighlightAccent,
                                modifier = Modifier.testTag("frontal_subtotal_value")
                            )
                        }
                    }
                }
            }

            item(key = "frontal_bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    frontalForAction?.let { selected ->
        RowActionDialog(
            title = "VM: ${FieldCalculations.formatKmTotal(selected.vmKmTotal)} km | Socaria: ${FieldCalculations.formatKmTotal(selected.socariaKmTotal)} km",
            subtitle = selected.obs.ifBlank {
                "Socaria: ${FieldCalculations.formatKmTotal(selected.socariaKmTotal)} km"
            },
            onEdit = {
                onEditFrontal(selected)
                frontalForAction = null
            },
            onDelete = {
                onDeleteFrontal(selected)
                frontalForAction = null
            },
            onDismiss = { frontalForAction = null }
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = FieldCalculations.dateIsoToUtcMillis(uiState.selectedDateIso)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onSelectDate(FieldCalculations.dateMillisToIsoUtc(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun FrontalSavedBlockCard(
    blockNumber: Int,
    entry: FrontalEntryEntity,
    isSelected: Boolean,
    borderColor: androidx.compose.ui.graphics.Color,
    headerBg: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    val rowBg = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("frontal_entry_${entry.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(6.dp),
        color = rowBg,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else borderColor
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            FrontalBlockHeaderRow(
                cornerLabel = stringResource(R.string.frontal_block_tag, blockNumber),
                borderColor = borderColor,
                headerBg = headerBg
            )
            HorizontalDivider(color = borderColor)
            FrontalSavedPairRow(
                rowLabel = stringResource(R.string.frontal_row_vm),
                kmInitial = entry.vmKmInitial,
                kmFinal = entry.vmKmFinal,
                kmTotal = entry.vmKmTotal,
                borderColor = borderColor,
                headerBg = headerBg
            )
            HorizontalDivider(color = borderColor)
            FrontalSavedPairRow(
                rowLabel = stringResource(R.string.frontal_row_socaria),
                kmInitial = entry.socariaKmInitial,
                kmFinal = entry.socariaKmFinal,
                kmTotal = entry.socariaKmTotal,
                borderColor = borderColor,
                headerBg = headerBg,
                compactFont = true,
                highlightTotal = true
            )
            if (entry.obs.isNotBlank()) {
                HorizontalDivider(color = borderColor)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${stringResource(R.string.frontal_obs_label)} ",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = entry.obs,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun FrontalBlockHeaderRow(
    cornerLabel: String,
    borderColor: androidx.compose.ui.graphics.Color,
    headerBg: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(headerBg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(72.dp)
                .heightIn(min = 38.dp)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = cornerLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                ),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
        }
        VerticalDivider(color = borderColor)
        FrontalHeaderCell(
            text = stringResource(R.string.col_km_inicial),
            modifier = Modifier.weight(1.05f)
        )
        VerticalDivider(color = borderColor)
        FrontalHeaderCell(
            text = stringResource(R.string.col_km_final),
            modifier = Modifier.weight(1.05f)
        )
        VerticalDivider(color = borderColor)
        FrontalHeaderCell(
            text = stringResource(R.string.col_total),
            modifier = Modifier.weight(0.95f)
        )
    }
}

@Composable
private fun FrontalRowLabelCell(
    text: String,
    headerBg: androidx.compose.ui.graphics.Color,
    compactFont: Boolean = false
) {
    Box(
        modifier = Modifier
            .width(72.dp)
            .fillMaxHeight()
            .heightIn(min = 48.dp)
            .background(headerBg)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (compactFont) 12.sp else 13.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun FrontalTotalPreviewCell(
    value: Double?,
    testTagName: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTagName)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value?.let { FieldCalculations.formatKmTotal(it) } ?: "0.000",
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            ),
            color = if (value != null) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FrontalHeaderCell(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 38.dp)
            .padding(horizontal = 2.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FrontalSavedPairRow(
    rowLabel: String,
    kmInitial: Double?,
    kmFinal: Double?,
    kmTotal: Double,
    borderColor: androidx.compose.ui.graphics.Color,
    headerBg: androidx.compose.ui.graphics.Color,
    compactFont: Boolean = false,
    highlightTotal: Boolean = false
) {
    val hasValues = kmInitial != null && kmFinal != null
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(72.dp)
                .fillMaxHeight()
                .heightIn(min = 42.dp)
                .background(headerBg)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = rowLabel,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compactFont) 12.sp else 13.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
        VerticalDivider(color = borderColor)
        FrontalSavedCell(
            text = kmInitial?.let { FieldCalculations.formatKm(it) } ?: "-",
            muted = !hasValues,
            modifier = Modifier.weight(1.05f)
        )
        VerticalDivider(color = borderColor)
        FrontalSavedCell(
            text = kmFinal?.let { FieldCalculations.formatKm(it) } ?: "-",
            muted = !hasValues,
            modifier = Modifier.weight(1.05f)
        )
        VerticalDivider(color = borderColor)
        FrontalSavedCell(
            text = if (hasValues) FieldCalculations.formatKmTotal(kmTotal) else "-",
            bold = hasValues,
            muted = !hasValues,
            accent = highlightTotal && hasValues,
            modifier = Modifier.weight(0.95f)
        )
    }
}

@Composable
private fun FrontalSavedCell(
    text: String,
    modifier: Modifier = Modifier,
    bold: Boolean = false,
    muted: Boolean = false,
    accent: Boolean = false
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .heightIn(min = 42.dp)
            .padding(horizontal = 3.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = MonoFontFamily,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.sp
            ),
            color = when {
                accent -> BoletimThemeTokens.colors.productionHighlightAccent
                muted -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                else -> MaterialTheme.colorScheme.onSurface
            },
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
