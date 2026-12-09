package com.example

import com.example.data.CodeCategory
import com.example.data.DailyEntryEntity
import com.example.data.FrontalEntryEntity
import com.example.data.ProductionEntryEntity
import com.example.data.TimeEntryDraft
import com.example.domain.FieldCalculations
import com.example.ui.BoletimViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FieldCalculationsTest {

    @Test
    fun `calcula duracao normal e formata em HH_mm como na folha`() {
        val pc = FieldCalculations.calculateDuration(19 * 60 + 10, 19 * 60 + 20)
        assertNotNull(pc)
        assertEquals(10, pc!!.minutes)
        assertFalse(pc.crossesMidnight)
        assertEquals("00:10", FieldCalculations.formatDurationAsClock(pc.minutes))
        assertEquals("00h10", FieldCalculations.formatDurationCompact(pc.minutes))
        assertEquals("10min", FieldCalculations.formatDuration(pc.minutes))

        val ff = FieldCalculations.calculateDuration(19 * 60 + 20, 21 * 60)
        assertNotNull(ff)
        assertEquals(100, ff!!.minutes)
        assertEquals("01:40", FieldCalculations.formatDurationAsClock(ff.minutes))
        assertEquals("01h40", FieldCalculations.formatDurationCompact(ff.minutes))
    }

    @Test
    fun `calcula duracao atravessando meia noite`() {
        val result = FieldCalculations.calculateDuration(21 * 60 + 45, 1 * 60 + 20)
        assertNotNull(result)
        assertEquals(215, result!!.minutes)
        assertTrue(result.crossesMidnight)
        assertEquals("03:35", FieldCalculations.formatDurationAsClock(result.minutes))
    }

    @Test
    fun `horario igual retorna nulo`() {
        assertNull(FieldCalculations.calculateDuration(9 * 60, 9 * 60))
    }

    @Test
    fun `parse de horario digitado suporta HHmm e HH_colon_mm`() {
        assertEquals(19 * 60 + 10, FieldCalculations.parseClockInput("19:10"))
        assertEquals(8 * 60 + 15, FieldCalculations.parseClockInput("8:15"))
        assertEquals(19 * 60 + 20, FieldCalculations.parseClockInput("1920"))
        assertNull(FieldCalculations.parseClockInput("25:00"))
        assertNull(FieldCalculations.parseClockInput(""))
    }

    @Test
    fun `calculo de KM sempre subtrai sem negativo e formata total sem mais`() {
        val km1 = FieldCalculations.parseKmInput("001000")!!
        val km2 = FieldCalculations.parseKmInput("002000")!!
        assertEquals("001+000", FieldCalculations.formatKm(km1))
        assertEquals("002+000", FieldCalculations.formatKm(km2))
        assertEquals("001+000", FieldCalculations.formatKmDigitsForDisplay("001000"))
        assertEquals("1.000", FieldCalculations.formatKmTotal(FieldCalculations.calculateKmTotal(km1, km2)))
        assertEquals("1.000", FieldCalculations.formatKmTotal(FieldCalculations.calculateKmTotal(km2, km1)))

        val ini = FieldCalculations.parseKmInput("187+312")!!
        val fin = FieldCalculations.parseKmInput("195+000")!!

        val forward = FieldCalculations.calculateKmTotal(ini, fin)
        val reverse = FieldCalculations.calculateKmTotal(fin, ini)

        assertEquals(7.688, forward, 0.0001)
        assertEquals(7.688, reverse, 0.0001)
        assertEquals("7.688", FieldCalculations.formatKmTotal(reverse))
        assertEquals("187312", FieldCalculations.kmToRawDigits(ini))
        assertEquals("1234+567", FieldCalculations.formatKmDigitsForDisplay("1234567"))
    }

    @Test
    fun `resumo agrupa tempos por codigo e soma producao total da tabela SB_KM`() {
        val entries = listOf(
            DailyEntryEntity(
                id = 1,
                dateIso = "2026-11-16",
                code = "PC",
                codeCategory = CodeCategory.APOIO.key,
                startMinutes = 19 * 60 + 10,
                endMinutes = 19 * 60 + 20,
                durationMinutes = 10
            ),
            DailyEntryEntity(
                id = 2,
                dateIso = "2026-11-16",
                code = "FF",
                codeCategory = CodeCategory.PARADA.key,
                startMinutes = 19 * 60 + 20,
                endMinutes = 21 * 60,
                durationMinutes = 100
            ),
            DailyEntryEntity(
                id = 3,
                dateIso = "2026-11-16",
                code = "FF",
                codeCategory = CodeCategory.PARADA.key,
                startMinutes = 2 * 60,
                endMinutes = 4 * 60,
                durationMinutes = 120
            )
        )
        val productions = listOf(
            ProductionEntryEntity(
                id = 1,
                dateIso = "2026-11-16",
                sb = "PPF-3",
                kmInitial = 187.312,
                kmFinal = 195.000,
                kmTotal = 7.688
            ),
            ProductionEntryEntity(
                id = 2,
                dateIso = "2026-11-16",
                sb = "PPF-3",
                kmInitial = 195.000,
                kmFinal = 190.000,
                kmTotal = FieldCalculations.calculateKmTotal(195.000, 190.000)
            )
        )

        val sheet = BoletimViewModel.buildDailySheetState("2026-11-16", entries, productions)
        val ffSummary = sheet.timeSummaries.first { it.code == "FF" }

        assertEquals(220, ffSummary.totalMinutes)
        assertEquals("03:40", FieldCalculations.formatDurationAsClock(ffSummary.totalMinutes))
        assertEquals(230, sheet.totalDurationMinutes)
        assertEquals(12.688, sheet.totalProductionKm, 0.0001)
        assertEquals("12.688", FieldCalculations.formatKmTotal(sheet.totalProductionKm))
    }

    @Test
    fun `frontal soma apenas Socaria entre blocos e mantem VM separado`() {
        val frontals = listOf(
            FrontalEntryEntity(
                id = 1,
                dateIso = "2026-11-26",
                vmSb = "",
                vmKmInitial = 190.0,
                vmKmFinal = 280.0,
                vmKmTotal = FieldCalculations.calculateKmTotal(190.0, 280.0),
                socariaSb = "",
                socariaKmInitial = 2.0,
                socariaKmFinal = 1.0,
                socariaKmTotal = FieldCalculations.calculateKmTotal(2.0, 1.0),
                obs = "Bloco 1"
            ),
            FrontalEntryEntity(
                id = 2,
                dateIso = "2026-11-26",
                vmSb = "",
                vmKmInitial = 10.0,
                vmKmFinal = 5.0,
                vmKmTotal = FieldCalculations.calculateKmTotal(10.0, 5.0),
                socariaSb = "",
                socariaKmInitial = 1.0,
                socariaKmFinal = 3.5,
                socariaKmTotal = FieldCalculations.calculateKmTotal(1.0, 3.5),
                obs = "Bloco 2"
            )
        )
        val state = BoletimViewModel.buildFrontalState("2026-11-26", frontals)
        assertEquals(95.0, state.totalVmKm, 0.0001)
        assertEquals(3.5, state.totalSocariaKm, 0.0001)
        assertEquals("3.500", FieldCalculations.formatKmTotal(state.totalSocariaKm))

        val history = BoletimViewModel.buildHistorySummaries(emptyList(), emptyList(), frontals)
        assertEquals(3.5, history.first().totalProductionKm, 0.0001)
    }

    @Test
    fun `gera texto de compartilhamento com informacoes de producao e resumo KM`() {
        val entries = listOf(
            DailyEntryEntity(
                id = 1,
                dateIso = "2026-12-05",
                code = "PR",
                description = "Socaria trecho",
                startMinutes = 7 * 60,
                endMinutes = 11 * 60,
                durationMinutes = 240
            ),
            DailyEntryEntity(
                id = 2,
                dateIso = "2026-12-05",
                code = "FF",
                description = "",
                startMinutes = 11 * 60,
                endMinutes = 12 * 60 + 30,
                durationMinutes = 90
            )
        )
        val productions = listOf(
            ProductionEntryEntity(
                id = 1,
                dateIso = "2026-12-05",
                sb = "SB-01",
                kmInitial = 2.0,
                kmFinal = 1.0,
                kmTotal = 1.0
            )
        )

        val text = FieldCalculations.formatProductionShareText(
            dateIso = "2026-12-05",
            entries = entries,
            productions = productions,
            totalProductionKm = 1.0
        )

        assertTrue(text.contains("INFORMAÇÕES REFERENTES A PRODUÇÃO DIA 05/12/2026"))
        assertTrue(text.contains("PR - Socaria trecho | 07:00 - 11:00 | 04h00"))
        assertTrue(text.contains("FF | 11:00 - 12:30 | 01h30"))
        assertTrue(text.contains("RESUMO DA PRODUÇÃO (KM)"))
        assertTrue(text.contains("SB-01 | 002+000 → 001+000 | 1.000 km"))
        assertTrue(text.contains("PRODUÇÃO TOTAL (KM): 1.000 km"))
    }

    @Test
    fun `rascunho com hora final preenchida ja entra no resumo dos tempos`() {
        val saved = listOf(
            DailyEntryEntity(
                id = 1,
                dateIso = "2026-12-08",
                code = "PR",
                startMinutes = 7 * 60,
                endMinutes = 9 * 60,
                durationMinutes = 120
            )
        )
        val draft = TimeEntryDraft(
            code = "PR",
            description = "Socaria",
            startTime = "09:00",
            endTime = "10:30"
        )
        val draftEntry = BoletimViewModel.draftToDailyEntryOrNull("2026-12-08", draft)
        assertNotNull(draftEntry)
        assertEquals(90, draftEntry!!.durationMinutes)

        val liveSummary = BoletimViewModel.summarizeByCode(saved + draftEntry)
        assertEquals(210, liveSummary.first { it.code == "PR" }.totalMinutes)
    }
}
