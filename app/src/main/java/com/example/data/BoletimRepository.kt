package com.example.data

import kotlinx.coroutines.flow.Flow

class BoletimRepository(private val dao: BoletimDao) {

    val allCodes: Flow<List<ActivityCodeEntity>> = dao.observeAllCodes()

    val allSbs: Flow<List<SbCodeEntity>> = dao.observeAllSbs()

    val allEntries: Flow<List<DailyEntryEntity>> = dao.observeAllEntries()

    val allProductions: Flow<List<ProductionEntryEntity>> = dao.observeAllProductions()

    val allFrontals: Flow<List<FrontalEntryEntity>> = dao.observeAllFrontals()

    fun observeEntriesForDate(dateIso: String): Flow<List<DailyEntryEntity>> =
        dao.observeEntriesByDate(dateIso)

    fun observeProductionsForDate(dateIso: String): Flow<List<ProductionEntryEntity>> =
        dao.observeProductionsByDate(dateIso)

    fun observeFrontalsForDate(dateIso: String): Flow<List<FrontalEntryEntity>> =
        dao.observeFrontalsByDate(dateIso)

    suspend fun ensureDefaultsSeeded() {
        if (dao.countCodes() == 0) {
            dao.insertCodes(DEFAULT_CODES)
        }
        if (dao.countSbs() == 0) {
            dao.insertSbs(DEFAULT_SBS)
        }
    }

    // Tabela 1: Horários
    suspend fun saveEntry(entry: DailyEntryEntity): Long {
        return if (entry.id == 0L) {
            dao.insertEntry(entry)
        } else {
            dao.updateEntry(entry)
            entry.id
        }
    }

    suspend fun restoreEntry(entry: DailyEntryEntity): Long = dao.insertEntry(entry)

    suspend fun deleteEntryById(id: Long) = dao.deleteEntryById(id)

    // Tabela 2: Produção SB / KM
    suspend fun saveProduction(production: ProductionEntryEntity): Long {
        return if (production.id == 0L) {
            dao.insertProduction(production)
        } else {
            dao.updateProduction(production)
            production.id
        }
    }

    suspend fun restoreProduction(production: ProductionEntryEntity): Long =
        dao.insertProduction(production)

    suspend fun deleteProductionById(id: Long) = dao.deleteProductionById(id)

    // Frontal (VM + Socaria + OBS)
    suspend fun saveFrontal(frontal: FrontalEntryEntity): Long {
        return if (frontal.id == 0L) {
            dao.insertFrontal(frontal)
        } else {
            dao.updateFrontal(frontal)
            frontal.id
        }
    }

    suspend fun restoreFrontal(frontal: FrontalEntryEntity): Long = dao.insertFrontal(frontal)

    suspend fun deleteFrontalById(id: Long) = dao.deleteFrontalById(id)

    // Códigos
    suspend fun findCodeBySigla(sigla: String): ActivityCodeEntity? = dao.findCodeBySigla(sigla)

    suspend fun saveCode(code: ActivityCodeEntity): Long {
        val normalized = code.copy(
            code = code.code.trim().uppercase(),
            label = code.label.trim()
        )
        return if (normalized.id == 0L) {
            dao.insertCode(normalized)
        } else {
            dao.updateCode(normalized)
            normalized.id
        }
    }

    suspend fun reorderCodes(reordered: List<ActivityCodeEntity>) {
        val updated = reordered.mapIndexed { index, item ->
            item.copy(sortOrder = index + 1)
        }
        dao.updateCodes(updated)
    }

    suspend fun deleteCode(code: ActivityCodeEntity) = dao.deleteCode(code)

    // SB's
    suspend fun findSbByCode(code: String): SbCodeEntity? = dao.findSbByCode(code)

    suspend fun saveSb(sb: SbCodeEntity): Long {
        val normalized = sb.copy(
            code = sb.code.trim().uppercase(),
            label = sb.label.trim()
        )
        return if (normalized.id == 0L) {
            dao.insertSb(normalized)
        } else {
            dao.updateSb(normalized)
            normalized.id
        }
    }

    suspend fun reorderSbs(reordered: List<SbCodeEntity>) {
        val updated = reordered.mapIndexed { index, item ->
            item.copy(sortOrder = index + 1)
        }
        dao.updateSbs(updated)
    }

    suspend fun deleteSb(sb: SbCodeEntity) = dao.deleteSb(sb)

    companion object {
        val DEFAULT_CODES = listOf(
            ActivityCodeEntity(code = "PC", label = "", category = CodeCategory.APOIO.key, sortOrder = 1),
            ActivityCodeEntity(code = "FF", label = "", category = CodeCategory.PARADA.key, sortOrder = 2),
            ActivityCodeEntity(code = "HP", label = "", category = CodeCategory.PARADA.key, sortOrder = 3),
            ActivityCodeEntity(code = "HT", label = "", category = CodeCategory.PRODUCAO.key, sortOrder = 4),
            ActivityCodeEntity(code = "AV", label = "", category = CodeCategory.APOIO.key, sortOrder = 5),
            ActivityCodeEntity(code = "HI", label = "", category = CodeCategory.APOIO.key, sortOrder = 6)
        )

        val DEFAULT_SBS = listOf(
            SbCodeEntity(code = "PPF-3", label = "", sortOrder = 1)
        )
    }
}
