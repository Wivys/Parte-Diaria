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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.BoletimViewModel
import com.example.ui.CodeTimeSummary
import com.example.ui.DailySheetUiState
import com.example.ui.components.ProductionTableInputSection
import com.example.ui.components.RowActionDialog
import com.example.ui.components.TimeTableInputSection
import com.example.ui.theme.BoletimThemeTokens
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailySheetScreen(
    uiState: DailySheetUiState,
    codes: List<ActivityCodeEntity>,
    sbs: List<SbCodeEntity>,
    timeDraft: TimeEntryDraft,
    productionDraft: ProductionDraft,
    onTimeDraftChange: (TimeEntryDraft) -> Unit,
    onProductionDraftChange: (ProductionDraft) -> Unit,
    editingEntry: DailyEntryEntity?,
    editingProduction: ProductionEntryEntity?,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onSelectDate: (String) -> Unit,
    onJumpToToday: () -> Unit,
    onSaveEntry: (DailyEntryEntity) -> Unit,
    onEditEntry: (DailyEntryEntity) -> Unit,
    onCancelEditEntry: () -> Unit,
    onDeleteEntry: (DailyEntryEntity) -> Unit,
    onSaveProduction: (ProductionEntryEntity) -> Unit,
    onEditProduction: (ProductionEntryEntity) -> Unit,
    onCancelEditProduction: () -> Unit,
    onDeleteProduction: (ProductionEntryEntity) -> Unit,
    onManageCodes: () -> Unit,
    onManageSbs: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var entryForAction by remember { mutableStateOf<DailyEntryEntity?>(null) }
    var productionForAction by remember { mutableStateOf<ProductionEntryEntity?>(null) }

    val liveEntriesForSummary = remember(
        uiState.entries,
        uiState.selectedDateIso,
        timeDraft,
        codes,
        editingEntry
    ) {
        if (editingEntry != null) {
            uiState.entries
        } else {
            val draftEntry = BoletimViewModel.draftToDailyEntryOrNull(
                dateIso = uiState.selectedDateIso,
                draft = timeDraft,
                codes = codes
            )
            if (draftEntry != null) uiState.entries + draftEntry else uiState.entries
        }
    }
    val liveTimeSummaries = remember(liveEntriesForSummary) {
        BoletimViewModel.summarizeByCode(liveEntriesForSummary)
    }
    val liveTotalDurationMinutes = remember(liveEntriesForSummary) {
        liveEntriesForSummary.sumOf { it.durationMinutes }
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
                .testTag("daily_sheet_list"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // TABELA 1: INFORMAÇÕES + COD. | DESCRIÇÃO | INÍCIO | FINAL | TOTAL
            item(key = "time_table_block") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = 2.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onPreviousDay,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("previous_day_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = stringResource(R.string.cd_previous_day)
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("date_picker_trigger")
                                    .clickable { showDatePicker = true }
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.sheet_header_banner,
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
                                            .testTag("jump_today_button")
                                            .clickable { onJumpToToday() }
                                            .padding(top = 2.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = onNextDay,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("next_day_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = stringResource(R.string.cd_next_day)
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        // Cabeçalho limpo de 4 colunas (igual à foto): COD | DESCRIÇÃO | HORÁRIO | TOTAL
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.col_cod_short),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    letterSpacing = 0.4.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(0.68f)
                            )
                            Text(
                                text = stringResource(R.string.col_descricao),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    letterSpacing = 0.4.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1.42f)
                            )
                            Text(
                                text = stringResource(R.string.col_horario),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    letterSpacing = 0.4.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1.14f)
                            )
                            Text(
                                text = stringResource(R.string.col_total),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    letterSpacing = 0.4.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.76f)
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        uiState.entries.forEach { entry ->
                            val isSelected = editingEntry?.id == entry.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .background(
                                        if (isSelected) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        }
                                    )
                                    .testTag("entry_row_${entry.id}")
                                    .clickable { entryForAction = entry }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = entry.code,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(0.68f)
                                )
                                Text(
                                    text = entry.description.ifBlank { "—" },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                                    color = if (entry.description.isNotBlank()) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                    },
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1.42f)
                                )
                                Row(
                                    modifier = Modifier.weight(1.14f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                        Text(
                                            text = FieldCalculations.formatMinutesAsClock(entry.startMinutes),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = MonoFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 13.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = FieldCalculations.formatMinutesAsClock(entry.endMinutes),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = MonoFontFamily,
                                                fontWeight = FontWeight.Normal,
                                                fontSize = 12.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Outlined.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(
                                    text = FieldCalculations.formatDurationCompact(entry.durationMinutes),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    modifier = Modifier.weight(0.76f)
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }

                        TimeTableInputSection(
                            dateIso = uiState.selectedDateIso,
                            codes = codes,
                            draft = timeDraft,
                            onDraftChange = onTimeDraftChange,
                            editingEntry = editingEntry,
                            lastEntryEndMinutes = uiState.lastEntryEndMinutes,
                            onManageCodes = onManageCodes,
                            onCancelEdit = onCancelEditEntry,
                            onSave = onSaveEntry
                        )
                    }
                }
            }

            // TABELA 2: SB | KM INICIAL | KM FINAL | TOTAL (separação clara acima e abaixo)
            item(key = "production_table_block") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .background(headerBg),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TableHeaderCell(
                                text = stringResource(R.string.col_sb),
                                modifier = Modifier.weight(0.95f)
                            )
                            VerticalDivider(color = borderColor)
                            TableHeaderCell(
                                text = stringResource(R.string.col_km_inicial),
                                modifier = Modifier.weight(1.05f)
                            )
                            VerticalDivider(color = borderColor)
                            TableHeaderCell(
                                text = stringResource(R.string.col_km_final),
                                modifier = Modifier.weight(1.05f)
                            )
                            VerticalDivider(color = borderColor)
                            TableHeaderCell(
                                text = stringResource(R.string.col_total),
                                modifier = Modifier.weight(0.95f)
                            )
                        }

                        HorizontalDivider(color = borderColor)

                        uiState.productions.forEach { prod ->
                            val isSelected = editingProduction?.id == prod.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .background(
                                        if (isSelected) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        }
                                    )
                                    .testTag("production_row_${prod.id}")
                                    .clickable { productionForAction = prod },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TableValueCell(
                                    text = prod.sb.ifBlank { "-" },
                                    bold = true,
                                    modifier = Modifier.weight(0.95f)
                                )
                                VerticalDivider(color = borderColor)
                                TableValueCell(
                                    text = FieldCalculations.formatKm(prod.kmInitial),
                                    modifier = Modifier.weight(1.05f)
                                )
                                VerticalDivider(color = borderColor)
                                TableValueCell(
                                    text = FieldCalculations.formatKm(prod.kmFinal),
                                    modifier = Modifier.weight(1.05f)
                                )
                                VerticalDivider(color = borderColor)
                                TableValueCell(
                                    text = FieldCalculations.formatKmTotal(prod.kmTotal),
                                    bold = true,
                                    modifier = Modifier.weight(0.95f)
                                )
                            }
                            HorizontalDivider(color = borderColor)
                        }

                        ProductionTableInputSection(
                            dateIso = uiState.selectedDateIso,
                            sbs = sbs,
                            draft = productionDraft,
                            onDraftChange = onProductionDraftChange,
                            editingProduction = editingProduction,
                            onManageSbs = onManageSbs,
                            onCancelEdit = onCancelEditProduction,
                            onSave = onSaveProduction
                        )

                        if (uiState.productions.isNotEmpty()) {
                            HorizontalDivider(color = borderColor)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .background(BoletimThemeTokens.colors.productionHighlightBg)
                                    .testTag("production_table_subtotal_row"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(3.05f)
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = stringResource(R.string.table_km_subtotal_label),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                VerticalDivider(color = borderColor)
                                Box(
                                    modifier = Modifier
                                        .weight(0.95f)
                                        .padding(horizontal = 4.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = FieldCalculations.formatKmTotal(uiState.totalProductionKm),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = BoletimThemeTokens.colors.productionHighlightAccent,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // BLOCO 3: RESUMO DOS TEMPOS (separado visualmente)
            item(key = "time_summary_block") {
                TimeSummaryCard(
                    timeSummaries = liveTimeSummaries,
                    totalDurationMinutes = liveTotalDurationMinutes,
                    borderColor = borderColor
                )
            }

            // BLOCO 4: RESUMO DA PRODUÇÃO (KM) + PRODUÇÃO TOTAL (KM) (separado visualmente)
            item(key = "production_summary_block") {
                ProductionSummaryCard(
                    productions = uiState.productions,
                    totalProductionKm = uiState.totalProductionKm,
                    borderColor = borderColor
                )
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    entryForAction?.let { selected ->
        RowActionDialog(
            title = "${selected.code} — ${FieldCalculations.formatMinutesAsClock(selected.startMinutes)} → ${FieldCalculations.formatMinutesAsClock(selected.endMinutes)}",
            subtitle = selected.description.ifBlank {
                "Total: ${FieldCalculations.formatDurationAsClock(selected.durationMinutes)}"
            },
            onEdit = {
                onEditEntry(selected)
                entryForAction = null
            },
            onDelete = {
                onDeleteEntry(selected)
                entryForAction = null
            },
            onDismiss = { entryForAction = null }
        )
    }

    productionForAction?.let { selected ->
        RowActionDialog(
            title = "${selected.sb.ifBlank { "SB" }} — ${FieldCalculations.formatKm(selected.kmInitial)} → ${FieldCalculations.formatKm(selected.kmFinal)}",
            subtitle = "Total: ${FieldCalculations.formatKmTotal(selected.kmTotal)} km",
            onEdit = {
                onEditProduction(selected)
                productionForAction = null
            },
            onDelete = {
                onDeleteProduction(selected)
                productionForAction = null
            },
            onDismiss = { productionForAction = null }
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
private fun TableHeaderCell(
    text: String,
    modifier: Modifier = Modifier,
    alignStart: Boolean = false
) {
    Box(
        modifier = modifier
            .heightIn(min = 38.dp)
            .padding(horizontal = if (alignStart) 6.dp else 2.dp, vertical = 6.dp),
        contentAlignment = if (alignStart) Alignment.CenterStart else Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = if (alignStart) TextAlign.Start else TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TableValueCell(
    text: String,
    modifier: Modifier = Modifier,
    bold: Boolean = false
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .heightIn(min = 38.dp)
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
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TimeSummaryCard(
    timeSummaries: List<CodeTimeSummary>,
    totalDurationMinutes: Int,
    borderColor: androidx.compose.ui.graphics.Color
) {
    val headerBg = MaterialTheme.colorScheme.surfaceContainerLow

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("time_summary_card"),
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
                    text = stringResource(R.string.summary_table_header),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = borderColor)

            if (timeSummaries.isEmpty()) {
                Text(
                    text = stringResource(R.string.summary_no_times),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            } else {
                val pairs = timeSummaries.chunked(2)
                pairs.forEach { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val left = pair[0]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("summary_code_${left.code.lowercase()}")
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = "${left.code}: ${FieldCalculations.formatDurationAsClock(left.totalMinutes)}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        VerticalDivider(color = borderColor)

                        val right = pair.getOrNull(1)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (right != null) {
                                        Modifier.testTag("summary_code_${right.code.lowercase()}")
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (right != null) {
                                Text(
                                    text = "${right.code}: ${FieldCalculations.formatDurationAsClock(right.totalMinutes)}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = borderColor)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerBg)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.summary_total_time_label),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = FieldCalculations.formatDurationAsClock(totalDurationMinutes),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductionSummaryCard(
    productions: List<ProductionEntryEntity>,
    totalProductionKm: Double,
    borderColor: androidx.compose.ui.graphics.Color
) {
    val headerBg = MaterialTheme.colorScheme.surfaceContainerLow

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("final_summary_section"),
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
                    text = stringResource(R.string.summary_km_header),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = borderColor)

            if (productions.isEmpty()) {
                Text(
                    text = stringResource(R.string.summary_no_km),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            } else {
                productions.forEach { prod ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .testTag("summary_km_${prod.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.95f)
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = prod.sb.ifBlank { "SB" },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        VerticalDivider(color = borderColor)
                        Row(
                            modifier = Modifier
                                .weight(3.05f)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${FieldCalculations.formatKm(prod.kmInitial)} → ${FieldCalculations.formatKm(prod.kmFinal)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${FieldCalculations.formatKmTotal(prod.kmTotal)} km",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    HorizontalDivider(color = borderColor)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BoletimThemeTokens.colors.productionHighlightBg)
                    .testTag("production_total_card")
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.production_total_table_label),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${FieldCalculations.formatKmTotal(totalProductionKm)} km",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    ),
                    color = BoletimThemeTokens.colors.productionHighlightAccent,
                    modifier = Modifier.testTag("production_total_value")
                )
            }
        }
    }
}
