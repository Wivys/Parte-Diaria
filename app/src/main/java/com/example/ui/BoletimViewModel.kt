package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityCodeEntity
import com.example.data.BoletimDrafts
import com.example.data.BoletimRepository
import com.example.data.CodeCategory
import com.example.data.DailyEntryEntity
import com.example.data.DraftStorage
import com.example.data.FrontalDraft
import com.example.data.FrontalEntryEntity
import com.example.data.ProductionDraft
import com.example.data.ProductionEntryEntity
import com.example.data.SbCodeEntity
import com.example.data.TimeEntryDraft
import com.example.domain.FieldCalculations
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

data class CodeTimeSummary(
    val code: String,
    val label: String,
    val category: CodeCategory,
    val totalMinutes: Int,
    val count: Int
)

data class DailySheetUiState(
    val selectedDateIso: String = FieldCalculations.todayDateIso(),
    val isToday: Boolean = true,
    val entries: List<DailyEntryEntity> = emptyList(),
    val productions: List<ProductionEntryEntity> = emptyList(),
    val timeSummaries: List<CodeTimeSummary> = emptyList(),
    val totalDurationMinutes: Int = 0,
    val totalProductionKm: Double = 0.0,
    val lastEntryEndMinutes: Int? = null,
    val isLoading: Boolean = true
)

data class FrontalUiState(
    val selectedDateIso: String = FieldCalculations.todayDateIso(),
    val isToday: Boolean = true,
    val entries: List<FrontalEntryEntity> = emptyList(),
    val totalVmKm: Double = 0.0,
    val totalSocariaKm: Double = 0.0,
    val totalCombinedKm: Double = 0.0,
    val isLoading: Boolean = true
)

data class DayHistorySummary(
    val dateIso: String,
    val entryCount: Int,
    val productionCount: Int,
    val frontalCount: Int,
    val totalDurationMinutes: Int,
    val totalProductionKm: Double,
    val topCodeSummaries: List<CodeTimeSummary>
)

sealed interface SaveCodeResult {
    data object Success : SaveCodeResult
    data object DuplicateSigla : SaveCodeResult
}

@OptIn(ExperimentalCoroutinesApi::class)
class BoletimViewModel(
    private val repository: BoletimRepository,
    private val draftStorage: DraftStorage? = null
) : ViewModel() {

    private val selectedDateIso = MutableStateFlow(FieldCalculations.todayDateIso())
    private val _drafts = MutableStateFlow(draftStorage?.load() ?: BoletimDrafts())
    val draftsUiState: StateFlow<BoletimDrafts> = _drafts.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultsSeeded()
        }
    }

    fun updateTimeEntryDraft(draft: TimeEntryDraft) {
        if (_drafts.value.timeEntry == draft) return
        _drafts.value = _drafts.value.copy(timeEntry = draft)
        draftStorage?.saveTimeEntryDraft(draft)
    }

    fun updateProductionDraft(draft: ProductionDraft) {
        if (_drafts.value.production == draft) return
        _drafts.value = _drafts.value.copy(production = draft)
        draftStorage?.saveProductionDraft(draft)
    }

    fun updateFrontalDraft(draft: FrontalDraft) {
        if (_drafts.value.frontal == draft) return
        _drafts.value = _drafts.value.copy(frontal = draft)
        draftStorage?.saveFrontalDraft(draft)
    }

    val codesUiState: StateFlow<List<ActivityCodeEntity>> = repository.allCodes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val sbsUiState: StateFlow<List<SbCodeEntity>> = repository.allSbs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val entriesForSelectedDate = selectedDateIso.flatMapLatest { dateIso ->
        repository.observeEntriesForDate(dateIso)
    }

    private val productionsForSelectedDate = selectedDateIso.flatMapLatest { dateIso ->
        repository.observeProductionsForDate(dateIso)
    }

    private val frontalsForSelectedDate = selectedDateIso.flatMapLatest { dateIso ->
        repository.observeFrontalsForDate(dateIso)
    }

    val sheetUiState: StateFlow<DailySheetUiState> = combine(
        selectedDateIso,
        entriesForSelectedDate,
        productionsForSelectedDate
    ) { dateIso, entries, productions ->
        buildDailySheetState(dateIso, entries, productions)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DailySheetUiState()
    )

    val frontalUiState: StateFlow<FrontalUiState> = combine(
        selectedDateIso,
        frontalsForSelectedDate
    ) { dateIso, frontals ->
        buildFrontalState(dateIso, frontals)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FrontalUiState()
    )

    val historyUiState: StateFlow<List<DayHistorySummary>> = combine(
        repository.allEntries,
        repository.allProductions,
        repository.allFrontals
    ) { allEntries, allProductions, allFrontals ->
        buildHistorySummaries(allEntries, allProductions, allFrontals)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun selectDate(dateIso: String) {
        selectedDateIso.value = dateIso
    }

    fun shiftDate(daysDelta: Int) {
        selectedDateIso.value = FieldCalculations.shiftDateIso(selectedDateIso.value, daysDelta)
    }

    fun jumpToToday() {
        selectedDateIso.value = FieldCalculations.todayDateIso()
    }

    fun saveEntry(entry: DailyEntryEntity) {
        viewModelScope.launch {
            repository.saveEntry(entry)
        }
    }

    fun deleteEntry(entry: DailyEntryEntity) {
        viewModelScope.launch {
            repository.deleteEntryById(entry.id)
        }
    }

    fun restoreEntry(entry: DailyEntryEntity) {
        viewModelScope.launch {
            repository.restoreEntry(entry.copy(id = 0))
        }
    }

    fun saveProduction(production: ProductionEntryEntity) {
        viewModelScope.launch {
            repository.saveProduction(production)
        }
    }

    fun deleteProduction(production: ProductionEntryEntity) {
        viewModelScope.launch {
            repository.deleteProductionById(production.id)
        }
    }

    fun restoreProduction(production: ProductionEntryEntity) {
        viewModelScope.launch {
            repository.restoreProduction(production.copy(id = 0))
        }
    }

    fun saveFrontal(frontal: FrontalEntryEntity) {
        viewModelScope.launch {
            repository.saveFrontal(frontal)
        }
    }

    fun deleteFrontal(frontal: FrontalEntryEntity) {
        viewModelScope.launch {
            repository.deleteFrontalById(frontal.id)
        }
    }

    fun restoreFrontal(frontal: FrontalEntryEntity) {
        viewModelScope.launch {
            repository.restoreFrontal(frontal.copy(id = 0))
        }
    }

    fun saveCode(
        existingId: Long,
        sigla: String,
        label: String,
        category: CodeCategory,
        onResult: (SaveCodeResult) -> Unit
    ) {
        viewModelScope.launch {
            val normalizedSigla = sigla.trim().uppercase()
            val duplicate = repository.findCodeBySigla(normalizedSigla)
            if (duplicate != null && duplicate.id != existingId) {
                onResult(SaveCodeResult.DuplicateSigla)
                return@launch
            }
            val nextOrder = if (existingId == 0L) {
                (codesUiState.value.maxOfOrNull { it.sortOrder } ?: 0) + 1
            } else {
                codesUiState.value.firstOrNull { it.id == existingId }?.sortOrder ?: 99
            }
            repository.saveCode(
                ActivityCodeEntity(
                    id = existingId,
                    code = normalizedSigla,
                    label = label.trim(),
                    category = category.key,
                    sortOrder = nextOrder
                )
            )
            onResult(SaveCodeResult.Success)
        }
    }

    fun moveCodeToPosition(codeId: Long, targetIndex: Int) {
        val current = codesUiState.value.toMutableList()
        val fromIndex = current.indexOfFirst { it.id == codeId }
        if (fromIndex == -1 || current.size <= 1) return
        val clampedTarget = targetIndex.coerceIn(0, current.lastIndex)
        if (fromIndex == clampedTarget) return
        val item = current.removeAt(fromIndex)
        current.add(clampedTarget, item)
        viewModelScope.launch {
            repository.reorderCodes(current)
        }
    }

    fun deleteCode(code: ActivityCodeEntity) {
        viewModelScope.launch {
            repository.deleteCode(code)
        }
    }

    fun saveSb(
        existingId: Long,
        code: String,
        label: String,
        onResult: (SaveCodeResult) -> Unit
    ) {
        viewModelScope.launch {
            val normalizedCode = code.trim().uppercase()
            val duplicate = repository.findSbByCode(normalizedCode)
            if (duplicate != null && duplicate.id != existingId) {
                onResult(SaveCodeResult.DuplicateSigla)
                return@launch
            }
            val nextOrder = if (existingId == 0L) {
                (sbsUiState.value.maxOfOrNull { it.sortOrder } ?: 0) + 1
            } else {
                sbsUiState.value.firstOrNull { it.id == existingId }?.sortOrder ?: 99
            }
            repository.saveSb(
                SbCodeEntity(
                    id = existingId,
                    code = normalizedCode,
                    label = label.trim(),
                    sortOrder = nextOrder
                )
            )
            onResult(SaveCodeResult.Success)
        }
    }

    fun moveSbToPosition(sbId: Long, targetIndex: Int) {
        val current = sbsUiState.value.toMutableList()
        val fromIndex = current.indexOfFirst { it.id == sbId }
        if (fromIndex == -1 || current.size <= 1) return
        val clampedTarget = targetIndex.coerceIn(0, current.lastIndex)
        if (fromIndex == clampedTarget) return
        val item = current.removeAt(fromIndex)
        current.add(clampedTarget, item)
        viewModelScope.launch {
            repository.reorderSbs(current)
        }
    }

    fun deleteSb(sb: SbCodeEntity) {
        viewModelScope.launch {
            repository.deleteSb(sb)
        }
    }

    companion object {
        private fun round3(value: Double): Double = (value * 1000.0).roundToLong() / 1000.0

        fun buildDailySheetState(
            dateIso: String,
            entries: List<DailyEntryEntity>,
            productions: List<ProductionEntryEntity>
        ): DailySheetUiState {
            val groupedSummaries = summarizeByCode(entries)
            val totalMinutes = entries.sumOf { it.durationMinutes }
            val totalKmRounded = round3(productions.sumOf { it.kmTotal })

            return DailySheetUiState(
                selectedDateIso = dateIso,
                isToday = dateIso == FieldCalculations.todayDateIso(),
                entries = entries,
                productions = productions,
                timeSummaries = groupedSummaries,
                totalDurationMinutes = totalMinutes,
                totalProductionKm = totalKmRounded,
                lastEntryEndMinutes = entries.lastOrNull()?.endMinutes,
                isLoading = false
            )
        }

        fun buildFrontalState(
            dateIso: String,
            frontals: List<FrontalEntryEntity>
        ): FrontalUiState {
            val totalVm = round3(frontals.sumOf { it.vmKmTotal })
            val totalSocaria = round3(frontals.sumOf { it.socariaKmTotal })
            val combined = round3(totalVm + totalSocaria)
            return FrontalUiState(
                selectedDateIso = dateIso,
                isToday = dateIso == FieldCalculations.todayDateIso(),
                entries = frontals,
                totalVmKm = totalVm,
                totalSocariaKm = totalSocaria,
                totalCombinedKm = combined,
                isLoading = false
            )
        }

        fun summarizeByCode(entries: List<DailyEntryEntity>): List<CodeTimeSummary> {
            return entries
                .groupBy { it.code }
                .map { (code, group) ->
                    val first = group.first()
                    CodeTimeSummary(
                        code = code,
                        label = first.codeLabel,
                        category = first.categoryEnum(),
                        totalMinutes = group.sumOf { it.durationMinutes },
                        count = group.size
                    )
                }
        }

        fun draftToDailyEntryOrNull(
            dateIso: String,
            draft: TimeEntryDraft,
            codes: List<ActivityCodeEntity> = emptyList()
        ): DailyEntryEntity? {
            val cleanCode = draft.code.trim().uppercase()
            if (cleanCode.isEmpty()) return null
            val startMin = FieldCalculations.parseClockInput(draft.startTime) ?: return null
            val endMin = FieldCalculations.parseClockInput(draft.endTime) ?: return null
            val duration = FieldCalculations.calculateDuration(startMin, endMin) ?: return null
            val matchedCode = codes.firstOrNull { it.code.equals(cleanCode, ignoreCase = true) }
            return DailyEntryEntity(
                id = 0L,
                dateIso = dateIso,
                code = matchedCode?.code ?: cleanCode,
                codeLabel = matchedCode?.label.orEmpty(),
                codeCategory = matchedCode?.category ?: CodeCategory.APOIO.key,
                description = draft.description.trim(),
                startMinutes = startMin,
                endMinutes = endMin,
                durationMinutes = duration.minutes,
                crossesMidnight = duration.crossesMidnight
            )
        }

        fun buildHistorySummaries(
            allEntries: List<DailyEntryEntity>,
            allProductions: List<ProductionEntryEntity>,
            allFrontals: List<FrontalEntryEntity> = emptyList()
        ): List<DayHistorySummary> {
            val entriesByDate = allEntries.groupBy { it.dateIso }
            val prodsByDate = allProductions.groupBy { it.dateIso }
            val frontalsByDate = allFrontals.groupBy { it.dateIso }
            val allDates = (entriesByDate.keys + prodsByDate.keys + frontalsByDate.keys).sortedDescending()

            return allDates.map { dateIso ->
                val dayEntries = entriesByDate[dateIso].orEmpty()
                val dayProds = prodsByDate[dateIso].orEmpty()
                val dayFrontals = frontalsByDate[dateIso].orEmpty()
                val kmRaw = dayProds.sumOf { it.kmTotal } + dayFrontals.sumOf { it.socariaKmTotal }
                DayHistorySummary(
                    dateIso = dateIso,
                    entryCount = dayEntries.size,
                    productionCount = dayProds.size,
                    frontalCount = dayFrontals.size,
                    totalDurationMinutes = dayEntries.sumOf { it.durationMinutes },
                    totalProductionKm = round3(kmRaw),
                    topCodeSummaries = summarizeByCode(dayEntries).take(4)
                )
            }
        }
    }
}

class BoletimViewModelFactory(
    private val repository: BoletimRepository,
    private val draftStorage: DraftStorage? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BoletimViewModel::class.java)) {
            return BoletimViewModel(repository, draftStorage) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
