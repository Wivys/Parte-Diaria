package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.DailyEntryEntity
import com.example.data.FrontalEntryEntity
import com.example.data.ProductionEntryEntity
import com.example.domain.FieldCalculations
import com.example.ui.screens.CodeDialogState
import com.example.ui.screens.CodesScreen
import com.example.ui.screens.CodesTabSection
import com.example.ui.screens.DailySheetScreen
import com.example.ui.screens.FrontalScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SbDialogState
import kotlinx.coroutines.launch

const val ROUTE_SHEET = "daily_sheet"
const val ROUTE_FRONTAL = "frontal_sheet"
const val ROUTE_HISTORY = "daily_history"
const val ROUTE_CODES = "activity_codes"

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopDestinations = listOf(
    NavDestination(
        route = ROUTE_SHEET,
        labelRes = R.string.nav_sheet,
        selectedIcon = Icons.Filled.Assignment,
        unselectedIcon = Icons.Outlined.Assignment,
        testTag = "nav_sheet"
    ),
    NavDestination(
        route = ROUTE_FRONTAL,
        labelRes = R.string.nav_frontal,
        selectedIcon = Icons.Filled.Layers,
        unselectedIcon = Icons.Outlined.Layers,
        testTag = "nav_frontal"
    ),
    NavDestination(
        route = ROUTE_HISTORY,
        labelRes = R.string.nav_history,
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_history"
    ),
    NavDestination(
        route = ROUTE_CODES,
        labelRes = R.string.nav_codes,
        selectedIcon = Icons.Filled.Tune,
        unselectedIcon = Icons.Outlined.Tune,
        testTag = "nav_codes"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoletimApp(
    viewModel: BoletimViewModel,
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_SHEET

    val sheetState by viewModel.sheetUiState.collectAsStateWithLifecycle()
    val frontalState by viewModel.frontalUiState.collectAsStateWithLifecycle()
    val historyState by viewModel.historyUiState.collectAsStateWithLifecycle()
    val codesState by viewModel.codesUiState.collectAsStateWithLifecycle()
    val sbsState by viewModel.sbsUiState.collectAsStateWithLifecycle()
    val draftsState by viewModel.draftsUiState.collectAsStateWithLifecycle()

    var editingEntry by remember { mutableStateOf<DailyEntryEntity?>(null) }
    var editingProduction by remember { mutableStateOf<ProductionEntryEntity?>(null) }
    var editingFrontal by remember { mutableStateOf<FrontalEntryEntity?>(null) }

    var selectedCodesTab by remember { mutableStateOf(CodesTabSection.CODES) }
    var codeDialogState by remember { mutableStateOf<CodeDialogState?>(null) }
    var sbDialogState by remember { mutableStateOf<SbDialogState?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun clearAllEdits() {
        editingEntry = null
        editingProduction = null
        editingFrontal = null
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Column {
                    TopAppBar(
                        title = {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        },
                        actions = {
                            if (currentRoute == ROUTE_SHEET) {
                                IconButton(
                                    onClick = {
                                        val draftEntry = if (editingEntry == null) {
                                            BoletimViewModel.draftToDailyEntryOrNull(
                                                dateIso = sheetState.selectedDateIso,
                                                draft = draftsState.timeEntry,
                                                codes = codesState
                                            )
                                        } else {
                                            null
                                        }
                                        val entriesToShare = if (draftEntry != null) {
                                            sheetState.entries + draftEntry
                                        } else {
                                            sheetState.entries
                                        }
                                        val shareText = FieldCalculations.formatProductionShareText(
                                            dateIso = sheetState.selectedDateIso,
                                            entries = entriesToShare,
                                            productions = sheetState.productions,
                                            totalProductionKm = sheetState.totalProductionKm
                                        )
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        clipboard?.setPrimaryClip(
                                            ClipData.newPlainText("Boletim de Campo", shareText)
                                        )
                                        coroutineScope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            snackbarHostState.showSnackbar(
                                                message = context.getString(R.string.snackbar_production_copied),
                                                duration = SnackbarDuration.Short
                                            )
                                        }
                                    },
                                    modifier = Modifier.testTag("share_production_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Share,
                                        contentDescription = stringResource(R.string.cd_share_production),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            val toggleDesc = stringResource(R.string.cd_toggle_theme)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .padding(end = 10.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .heightIn(min = 40.dp)
                                    .semantics { contentDescription = toggleDesc }
                                    .testTag("theme_toggle_button")
                                    .clickable(role = Role.Switch, onClick = onToggleTheme)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = stringResource(
                                            if (isDarkTheme) R.string.theme_mode_light
                                            else R.string.theme_mode_dark
                                        ),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            TopDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(dest.route) },
                                    modifier = Modifier.testTag(dest.testTag),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) }
                                )
                            }
                        }
                    }
                }
            },
            floatingActionButton = {
                if (currentRoute == ROUTE_CODES) {
                    FloatingActionButton(
                        onClick = {
                            if (selectedCodesTab == CodesTabSection.CODES) {
                                codeDialogState = CodeDialogState(editingCode = null)
                            } else {
                                sbDialogState = SbDialogState(editingSb = null)
                            }
                        },
                        modifier = Modifier.testTag(
                            if (selectedCodesTab == CodesTabSection.CODES) "add_code_fab" else "add_sb_fab"
                        ),
                        shape = RoundedCornerShape(10.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(
                                if (selectedCodesTab == CodesTabSection.CODES) R.string.action_new_code
                                else R.string.action_new_sb
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        TopDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_SHEET,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_SHEET) {
                        DailySheetScreen(
                            uiState = sheetState,
                            codes = codesState,
                            sbs = sbsState,
                            editingEntry = editingEntry,
                            editingProduction = editingProduction,
                            timeDraft = draftsState.timeEntry,
                            productionDraft = draftsState.production,
                            onTimeDraftChange = viewModel::updateTimeEntryDraft,
                            onProductionDraftChange = viewModel::updateProductionDraft,
                            onPreviousDay = {
                                clearAllEdits()
                                viewModel.shiftDate(-1)
                            },
                            onNextDay = {
                                clearAllEdits()
                                viewModel.shiftDate(1)
                            },
                            onSelectDate = {
                                clearAllEdits()
                                viewModel.selectDate(it)
                            },
                            onJumpToToday = {
                                clearAllEdits()
                                viewModel.jumpToToday()
                            },
                            onSaveEntry = { entry ->
                                viewModel.saveEntry(entry)
                                editingEntry = null
                            },
                            onEditEntry = { entry ->
                                editingEntry = entry
                            },
                            onCancelEditEntry = {
                                editingEntry = null
                            },
                            onDeleteEntry = { entry ->
                                if (editingEntry?.id == entry.id) editingEntry = null
                                viewModel.deleteEntry(entry)
                                coroutineScope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val result = snackbarHostState.showSnackbar(
                                        message = context.getString(
                                            R.string.snackbar_entry_deleted,
                                            entry.code
                                        ),
                                        actionLabel = context.getString(R.string.action_undo),
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.restoreEntry(entry)
                                    }
                                }
                            },
                            onSaveProduction = { prod ->
                                viewModel.saveProduction(prod)
                                editingProduction = null
                            },
                            onEditProduction = { prod ->
                                editingProduction = prod
                            },
                            onCancelEditProduction = {
                                editingProduction = null
                            },
                            onDeleteProduction = { prod ->
                                if (editingProduction?.id == prod.id) editingProduction = null
                                viewModel.deleteProduction(prod)
                                coroutineScope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val result = snackbarHostState.showSnackbar(
                                        message = context.getString(
                                            R.string.snackbar_entry_deleted,
                                            prod.sb.ifBlank { "SB" }
                                        ),
                                        actionLabel = context.getString(R.string.action_undo),
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.restoreProduction(prod)
                                    }
                                }
                            },
                            onManageCodes = {
                                selectedCodesTab = CodesTabSection.CODES
                                navigateToTab(ROUTE_CODES)
                            },
                            onManageSbs = {
                                selectedCodesTab = CodesTabSection.SBS
                                navigateToTab(ROUTE_CODES)
                            }
                        )
                    }

                    composable(ROUTE_FRONTAL) {
                        FrontalScreen(
                            uiState = frontalState,
                            editingFrontal = editingFrontal,
                            draft = draftsState.frontal,
                            onDraftChange = viewModel::updateFrontalDraft,
                            onPreviousDay = {
                                clearAllEdits()
                                viewModel.shiftDate(-1)
                            },
                            onNextDay = {
                                clearAllEdits()
                                viewModel.shiftDate(1)
                            },
                            onSelectDate = {
                                clearAllEdits()
                                viewModel.selectDate(it)
                            },
                            onJumpToToday = {
                                clearAllEdits()
                                viewModel.jumpToToday()
                            },
                            onSaveFrontal = { frontal ->
                                viewModel.saveFrontal(frontal)
                                editingFrontal = null
                            },
                            onEditFrontal = { frontal ->
                                editingFrontal = frontal
                            },
                            onCancelEditFrontal = {
                                editingFrontal = null
                            },
                            onDeleteFrontal = { frontal ->
                                if (editingFrontal?.id == frontal.id) editingFrontal = null
                                viewModel.deleteFrontal(frontal)
                                coroutineScope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val result = snackbarHostState.showSnackbar(
                                        message = context.getString(R.string.snackbar_frontal_deleted),
                                        actionLabel = context.getString(R.string.action_undo),
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.restoreFrontal(frontal)
                                    }
                                }
                            }
                        )
                    }

                    composable(ROUTE_HISTORY) {
                        HistoryScreen(
                            days = historyState,
                            onOpenDay = { dateIso ->
                                clearAllEdits()
                                viewModel.selectDate(dateIso)
                                navigateToTab(ROUTE_SHEET)
                            }
                        )
                    }

                    composable(ROUTE_CODES) {
                        CodesScreen(
                            selectedTab = selectedCodesTab,
                            onSelectTab = { selectedCodesTab = it },
                            codes = codesState,
                            sbs = sbsState,
                            editingCodeDialog = codeDialogState,
                            editingSbDialog = sbDialogState,
                            onEditCode = { code ->
                                codeDialogState = CodeDialogState(editingCode = code)
                            },
                            onDeleteCode = { code -> viewModel.deleteCode(code) },
                            onMoveCodeToPosition = { id, index ->
                                viewModel.moveCodeToPosition(id, index)
                            },
                            onDismissCodeDialog = { codeDialogState = null },
                            onSaveCode = { id, sigla, label, category, onResult ->
                                viewModel.saveCode(id, sigla, label, category, onResult)
                            },
                            onEditSb = { sb ->
                                sbDialogState = SbDialogState(editingSb = sb)
                            },
                            onDeleteSb = { sb -> viewModel.deleteSb(sb) },
                            onMoveSbToPosition = { id, index ->
                                viewModel.moveSbToPosition(id, index)
                            },
                            onDismissSbDialog = { sbDialogState = null },
                            onSaveSb = { id, code, label, onResult ->
                                viewModel.saveSb(id, code, label, onResult)
                            }
                        )
                    }
                }
            }
        }
    }
}
