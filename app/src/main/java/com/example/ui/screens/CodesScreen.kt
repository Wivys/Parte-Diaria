package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityCodeEntity
import com.example.data.CodeCategory
import com.example.data.SbCodeEntity
import com.example.ui.SaveCodeResult
import com.example.ui.components.CodeBadge
import com.example.ui.components.categoryLabel
import com.example.ui.theme.MonoFontFamily

enum class CodesTabSection { CODES, SBS }

data class CodeDialogState(val editingCode: ActivityCodeEntity? = null)
data class SbDialogState(val editingSb: SbCodeEntity? = null)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CodesScreen(
    selectedTab: CodesTabSection,
    onSelectTab: (CodesTabSection) -> Unit,
    codes: List<ActivityCodeEntity>,
    sbs: List<SbCodeEntity>,
    editingCodeDialog: CodeDialogState?,
    editingSbDialog: SbDialogState?,
    onEditCode: (ActivityCodeEntity) -> Unit,
    onDeleteCode: (ActivityCodeEntity) -> Unit,
    onMoveCodeToPosition: (Long, Int) -> Unit,
    onDismissCodeDialog: () -> Unit,
    onSaveCode: (
        existingId: Long,
        sigla: String,
        label: String,
        category: CodeCategory,
        onResult: (SaveCodeResult) -> Unit
    ) -> Unit,
    onEditSb: (SbCodeEntity) -> Unit,
    onDeleteSb: (SbCodeEntity) -> Unit,
    onMoveSbToPosition: (Long, Int) -> Unit,
    onDismissSbDialog: () -> Unit,
    onSaveSb: (
        existingId: Long,
        code: String,
        label: String,
        onResult: (SaveCodeResult) -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var codeToReposition by remember { mutableStateOf<ActivityCodeEntity?>(null) }
    var sbToReposition by remember { mutableStateOf<SbCodeEntity?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            // Separação clara entre Códigos e SB's
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SectionSegmentButton(
                        label = "${stringResource(R.string.tab_codes)} (${codes.size})",
                        selected = selectedTab == CodesTabSection.CODES,
                        onClick = { onSelectTab(CodesTabSection.CODES) },
                        testTagName = "codes_section_tab",
                        modifier = Modifier.weight(1f)
                    )
                    SectionSegmentButton(
                        label = "${stringResource(R.string.tab_sbs)} (${sbs.size})",
                        selected = selectedTab == CodesTabSection.SBS,
                        onClick = { onSelectTab(CodesTabSection.SBS) },
                        testTagName = "sbs_section_tab",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Dica discreta sobre apertar e segurar para reposicionar
            Text(
                text = stringResource(R.string.reorder_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(if (selectedTab == CodesTabSection.CODES) "codes_list" else "sbs_list"),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (selectedTab == CodesTabSection.CODES) {
                    itemsIndexed(codes, key = { _, item -> item.id }) { index, item ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("code_card_${item.code.lowercase()}")
                                .combinedClickable(
                                    onClick = {},
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        codeToReposition = item
                                    }
                                ),
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DragIndicator,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    PositionIndexBadge(position = index + 1)
                                    CodeBadge(
                                        code = item.code,
                                        category = item.categoryEnum(),
                                        compact = true
                                    )
                                    Column {
                                        if (item.label.isNotBlank()) {
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = categoryLabel(item.categoryEnum()),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onEditCode(item) },
                                        modifier = Modifier.testTag("edit_code_${item.code.lowercase()}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = stringResource(R.string.cd_edit_code),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (codes.size > 1) {
                                        IconButton(
                                            onClick = { onDeleteCode(item) },
                                            modifier = Modifier.testTag("delete_code_${item.code.lowercase()}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = stringResource(R.string.cd_delete_code),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    itemsIndexed(sbs, key = { _, item -> item.id }) { index, sb ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sb_card_${sb.code.lowercase()}")
                                .combinedClickable(
                                    onClick = {},
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        sbToReposition = sb
                                    }
                                ),
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DragIndicator,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    PositionIndexBadge(position = index + 1)
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Text(
                                            text = sb.code,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = MonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    if (sb.label.isNotBlank()) {
                                        Text(
                                            text = sb.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onEditSb(sb) },
                                        modifier = Modifier.testTag("edit_sb_${sb.code.lowercase()}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = stringResource(R.string.cd_edit_sb),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteSb(sb) },
                                        modifier = Modifier.testTag("delete_sb_${sb.code.lowercase()}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_delete_sb),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Diálogo de escolha de posição para Códigos (toque longo)
    codeToReposition?.let { target ->
        val currentIndex = codes.indexOfFirst { it.id == target.id }
        if (currentIndex != -1) {
            PositionPickerDialog(
                itemName = target.code,
                currentIndex = currentIndex,
                slotLabels = codes.map { it.code },
                onPickPosition = { newIndex ->
                    onMoveCodeToPosition(target.id, newIndex)
                    codeToReposition = null
                },
                onDismiss = { codeToReposition = null }
            )
        }
    }

    // Diálogo de escolha de posição para SB's (toque longo)
    sbToReposition?.let { target ->
        val currentIndex = sbs.indexOfFirst { it.id == target.id }
        if (currentIndex != -1) {
            PositionPickerDialog(
                itemName = target.code,
                currentIndex = currentIndex,
                slotLabels = sbs.map { it.code },
                onPickPosition = { newIndex ->
                    onMoveSbToPosition(target.id, newIndex)
                    sbToReposition = null
                },
                onDismiss = { sbToReposition = null }
            )
        }
    }

    editingCodeDialog?.let { state ->
        CodeEditorDialog(
            initialCode = state.editingCode,
            onDismiss = onDismissCodeDialog,
            onSave = onSaveCode
        )
    }

    editingSbDialog?.let { state ->
        SbEditorDialog(
            initialSb = state.editingSb,
            onDismiss = onDismissSbDialog,
            onSave = onSaveSb
        )
    }
}

@Composable
private fun SectionSegmentButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 42.dp)
            .testTag(testTagName)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(4.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PositionIndexBadge(position: Int) {
    Text(
        text = "${position}º",
        style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(end = 2.dp)
    )
}

@Composable
private fun PositionPickerDialog(
    itemName: String,
    currentIndex: Int,
    slotLabels: List<String>,
    onPickPosition: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_reorder_title, itemName),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.dialog_reorder_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(slotLabels) { index, occupyingCode ->
                        val isCurrent = index == currentIndex
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 46.dp)
                                .testTag("position_slot_${index + 1}")
                                .clickable { onPickPosition(index) },
                            shape = RoundedCornerShape(6.dp),
                            color = if (isCurrent) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isCurrent) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.position_label, index + 1),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "($occupyingCode)",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = MonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (isCurrent) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.position_current_badge),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun CodeEditorDialog(
    initialCode: ActivityCodeEntity?,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long,
        sigla: String,
        label: String,
        category: CodeCategory,
        onResult: (SaveCodeResult) -> Unit
    ) -> Unit
) {
    var sigla by remember(initialCode) { mutableStateOf(initialCode?.code.orEmpty()) }
    var label by remember(initialCode) { mutableStateOf(initialCode?.label.orEmpty()) }
    var category by remember(initialCode) {
        mutableStateOf(initialCode?.categoryEnum() ?: CodeCategory.PARADA)
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val siglaEmptyError = stringResource(R.string.error_sigla_empty)
    val duplicateError = stringResource(R.string.error_sigla_duplicate)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    if (initialCode == null) R.string.dialog_new_code_title
                    else R.string.dialog_edit_code_title
                ),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = sigla,
                    onValueChange = { input ->
                        if (input.length <= 6) {
                            sigla = input.uppercase().replace(" ", "")
                            errorMessage = null
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("code_sigla_input"),
                    label = { Text(stringResource(R.string.field_code_sigla)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters)
                )

                OutlinedTextField(
                    value = label,
                    onValueChange = {
                        label = it
                        errorMessage = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("code_meaning_input"),
                    label = { Text(stringResource(R.string.field_code_meaning)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.field_code_category),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CodeCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(categoryLabel(cat)) },
                                modifier = Modifier.testTag("category_chip_${cat.key.lowercase()}")
                            )
                        }
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedSigla = sigla.trim()
                    val trimmedLabel = label.trim()
                    if (trimmedSigla.isEmpty()) {
                        errorMessage = siglaEmptyError
                    } else {
                        onSave(initialCode?.id ?: 0L, trimmedSigla, trimmedLabel, category) { res ->
                            when (res) {
                                SaveCodeResult.Success -> onDismiss()
                                SaveCodeResult.DuplicateSigla -> errorMessage = duplicateError
                            }
                        }
                    }
                },
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.testTag("save_code_dialog_button")
            ) {
                Text(stringResource(R.string.action_save))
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
private fun SbEditorDialog(
    initialSb: SbCodeEntity?,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long,
        code: String,
        label: String,
        onResult: (SaveCodeResult) -> Unit
    ) -> Unit
) {
    var sbCode by remember(initialSb) { mutableStateOf(initialSb?.code.orEmpty()) }
    var sbLabel by remember(initialSb) { mutableStateOf(initialSb?.label.orEmpty()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val sbEmptyError = stringResource(R.string.error_sb_empty)
    val sbDuplicateError = stringResource(R.string.error_sb_duplicate)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    if (initialSb == null) R.string.dialog_new_sb_title
                    else R.string.dialog_edit_sb_title
                ),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = sbCode,
                    onValueChange = { input ->
                        if (input.length <= 16) {
                            sbCode = input.uppercase()
                            errorMessage = null
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sb_code_input"),
                    label = { Text(stringResource(R.string.field_sb_code)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters)
                )

                OutlinedTextField(
                    value = sbLabel,
                    onValueChange = {
                        sbLabel = it
                        errorMessage = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sb_desc_input"),
                    label = { Text(stringResource(R.string.field_sb_desc)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedCode = sbCode.trim()
                    val trimmedLabel = sbLabel.trim()
                    if (trimmedCode.isEmpty()) {
                        errorMessage = sbEmptyError
                    } else {
                        onSave(initialSb?.id ?: 0L, trimmedCode, trimmedLabel) { res ->
                            when (res) {
                                SaveCodeResult.Success -> onDismiss()
                                SaveCodeResult.DuplicateSigla -> errorMessage = sbDuplicateError
                            }
                        }
                    }
                },
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.testTag("save_sb_dialog_button")
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
