package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BoletimDao {

    // Códigos operacionais
    @Query("SELECT * FROM activity_codes ORDER BY sortOrder ASC, code ASC")
    fun observeAllCodes(): Flow<List<ActivityCodeEntity>>

    @Query("SELECT COUNT(*) FROM activity_codes")
    suspend fun countCodes(): Int

    @Query("SELECT * FROM activity_codes WHERE UPPER(code) = UPPER(:sigla) LIMIT 1")
    suspend fun findCodeBySigla(sigla: String): ActivityCodeEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCodes(codes: List<ActivityCodeEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCode(code: ActivityCodeEntity): Long

    @Update
    suspend fun updateCode(code: ActivityCodeEntity)

    @Update
    suspend fun updateCodes(codes: List<ActivityCodeEntity>)

    @Delete
    suspend fun deleteCode(code: ActivityCodeEntity)

    // SB's pré-salvas
    @Query("SELECT * FROM sb_codes ORDER BY sortOrder ASC, code ASC")
    fun observeAllSbs(): Flow<List<SbCodeEntity>>

    @Query("SELECT COUNT(*) FROM sb_codes")
    suspend fun countSbs(): Int

    @Query("SELECT * FROM sb_codes WHERE UPPER(code) = UPPER(:code) LIMIT 1")
    suspend fun findSbByCode(code: String): SbCodeEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSbs(sbs: List<SbCodeEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSb(sb: SbCodeEntity): Long

    @Update
    suspend fun updateSb(sb: SbCodeEntity)

    @Update
    suspend fun updateSbs(sbs: List<SbCodeEntity>)

    @Delete
    suspend fun deleteSb(sb: SbCodeEntity)

    // Tabela 1: Horários
    @Query(
        """
        SELECT * FROM daily_entries
        WHERE dateIso = :dateIso
        ORDER BY createdAt ASC, id ASC
        """
    )
    fun observeEntriesByDate(dateIso: String): Flow<List<DailyEntryEntity>>

    @Query("SELECT * FROM daily_entries ORDER BY dateIso DESC, createdAt ASC, id ASC")
    fun observeAllEntries(): Flow<List<DailyEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: DailyEntryEntity): Long

    @Update
    suspend fun updateEntry(entry: DailyEntryEntity)

    @Query("DELETE FROM daily_entries WHERE id = :id")
    suspend fun deleteEntryById(id: Long)

    // Tabela 2: Produção SB / KM
    @Query(
        """
        SELECT * FROM production_entries
        WHERE dateIso = :dateIso
        ORDER BY createdAt ASC, id ASC
        """
    )
    fun observeProductionsByDate(dateIso: String): Flow<List<ProductionEntryEntity>>

    @Query("SELECT * FROM production_entries ORDER BY dateIso DESC, createdAt ASC, id ASC")
    fun observeAllProductions(): Flow<List<ProductionEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduction(production: ProductionEntryEntity): Long

    @Update
    suspend fun updateProduction(production: ProductionEntryEntity)

    @Query("DELETE FROM production_entries WHERE id = :id")
    suspend fun deleteProductionById(id: Long)

    // Aba Frontal (VM + Socaria + OBS)
    @Query(
        """
        SELECT * FROM frontal_entries
        WHERE dateIso = :dateIso
        ORDER BY createdAt ASC, id ASC
        """
    )
    fun observeFrontalsByDate(dateIso: String): Flow<List<FrontalEntryEntity>>

    @Query("SELECT * FROM frontal_entries ORDER BY dateIso DESC, createdAt ASC, id ASC")
    fun observeAllFrontals(): Flow<List<FrontalEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFrontal(frontal: FrontalEntryEntity): Long

    @Update
    suspend fun updateFrontal(frontal: FrontalEntryEntity)

    @Query("DELETE FROM frontal_entries WHERE id = :id")
    suspend fun deleteFrontalById(id: Long)
}
