package com.example.domain

import com.example.data.DailyEntryEntity
import com.example.data.ProductionEntryEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

data class DurationCalculation(
    val minutes: Int,
    val crossesMidnight: Boolean
)

object FieldCalculations {

    private const val MINUTES_PER_DAY = 24 * 60
    private val ptBrLocale = Locale("pt", "BR")

    fun calculateDuration(startMinutes: Int, endMinutes: Int): DurationCalculation? {
        if (startMinutes !in 0 until MINUTES_PER_DAY || endMinutes !in 0 until MINUTES_PER_DAY) {
            return null
        }
        if (startMinutes == endMinutes) {
            return null
        }
        return if (endMinutes > startMinutes) {
            DurationCalculation(
                minutes = endMinutes - startMinutes,
                crossesMidnight = false
            )
        } else {
            DurationCalculation(
                minutes = (MINUTES_PER_DAY - startMinutes) + endMinutes,
                crossesMidnight = true
            )
        }
    }

    fun formatMinutesAsClock(totalMinutes: Int): String {
        val safe = ((totalMinutes % MINUTES_PER_DAY) + MINUTES_PER_DAY) % MINUTES_PER_DAY
        val hours = safe / 60
        val mins = safe % 60
        return String.format(Locale.US, "%02d:%02d", hours, mins)
    }

    fun formatDurationAsClock(totalMinutes: Int): String {
        val safe = totalMinutes.coerceAtLeast(0)
        val hours = safe / 60
        val mins = safe % 60
        return String.format(Locale.US, "%02d:%02d", hours, mins)
    }

    fun formatDurationCompact(totalMinutes: Int): String {
        val safe = totalMinutes.coerceAtLeast(0)
        val hours = safe / 60
        val mins = safe % 60
        return String.format(Locale.US, "%02dh%02d", hours, mins)
    }

    fun parseClockInput(raw: String): Int? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val hours: Int
        val mins: Int
        if (trimmed.contains(":")) {
            val parts = trimmed.split(":")
            if (parts.size != 2) return null
            if (parts[0].isEmpty() || parts[1].length != 2) return null
            hours = parts[0].toIntOrNull() ?: return null
            mins = parts[1].toIntOrNull() ?: return null
        } else {
            val digits = trimmed.filter { it.isDigit() }
            if (digits.length != trimmed.length) return null
            when (digits.length) {
                3 -> {
                    hours = digits.substring(0, 1).toIntOrNull() ?: return null
                    mins = digits.substring(1, 3).toIntOrNull() ?: return null
                }
                4 -> {
                    hours = digits.substring(0, 2).toIntOrNull() ?: return null
                    mins = digits.substring(2, 4).toIntOrNull() ?: return null
                }
                else -> return null
            }
        }
        if (hours !in 0..23 || mins !in 0..59) return null
        return hours * 60 + mins
    }

    fun formatDuration(totalMinutes: Int): String {
        if (totalMinutes <= 0) return "0min"
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        return when {
            hours == 0 -> "${mins}min"
            mins == 0 -> "${hours}h"
            else -> "${hours}h ${mins}min"
        }
    }

    fun parseKmInput(raw: String): Double? {
        val cleaned = raw.trim().replace(" ", "")
        if (cleaned.isEmpty()) return null
        if (cleaned.contains("+")) {
            val parts = cleaned.split("+")
            if (parts.size != 2) return null
            val kmDigits = parts[0].filter { it.isDigit() }
            val mDigits = parts[1].filter { it.isDigit() }
            if (kmDigits.isEmpty() || kmDigits.length != parts[0].length || mDigits.length != parts[1].length) {
                return null
            }
            if (mDigits.length > 3) return null
            val km = kmDigits.toLongOrNull() ?: return null
            val meters = if (mDigits.isEmpty()) {
                0L
            } else {
                mDigits.padEnd(3, '0').toLongOrNull() ?: return null
            }
            return (km * 1000L + meters) / 1000.0
        }
        if (cleaned.contains(".") || cleaned.contains(",")) {
            val parsed = cleaned.replace(",", ".").toDoubleOrNull() ?: return null
            if (parsed.isNaN() || parsed.isInfinite() || parsed < 0.0) return null
            return (parsed * 1000.0).roundToLong() / 1000.0
        }
        if (!cleaned.all { it.isDigit() }) return null
        val kmPart: Long
        val metersPart: Long
        when {
            cleaned.length <= 3 -> {
                kmPart = cleaned.toLongOrNull() ?: return null
                metersPart = 0L
            }
            cleaned.length <= 6 -> {
                kmPart = cleaned.substring(0, 3).toLongOrNull() ?: return null
                metersPart = cleaned.substring(3).padEnd(3, '0').toLongOrNull() ?: return null
            }
            else -> {
                val split = cleaned.length - 3
                kmPart = cleaned.substring(0, split).toLongOrNull() ?: return null
                metersPart = cleaned.substring(split).toLongOrNull() ?: return null
            }
        }
        return (kmPart * 1000L + metersPart) / 1000.0
    }

    fun calculateKmTotal(kmInitial: Double, kmFinal: Double): Double {
        val initialMeters = (kotlin.math.abs(kmInitial) * 1000.0).roundToLong()
        val finalMeters = (kotlin.math.abs(kmFinal) * 1000.0).roundToLong()
        return kotlin.math.abs(finalMeters - initialMeters) / 1000.0
    }

    fun formatKm(value: Double): String {
        val totalMeters = (kotlin.math.abs(value) * 1000.0).roundToLong()
        val kmPart = totalMeters / 1000L
        val metersPart = totalMeters % 1000L
        return String.format(Locale.US, "%03d+%03d", kmPart, metersPart)
    }

    fun formatKmTotal(value: Double): String {
        val rounded = (kotlin.math.abs(value) * 1000.0).roundToLong() / 1000.0
        return String.format(Locale.US, "%.3f", rounded)
    }

    fun kmToRawDigits(value: Double): String {
        val totalMeters = (kotlin.math.abs(value) * 1000.0).roundToLong()
        val kmPart = totalMeters / 1000L
        val metersPart = totalMeters % 1000L
        return String.format(Locale.US, "%03d%03d", kmPart, metersPart)
    }

    fun formatKmDigitsForDisplay(digits: String): String {
        val clean = digits.filter { it.isDigit() }
        return when {
            clean.length <= 3 -> clean
            clean.length <= 6 -> "${clean.substring(0, 3)}+${clean.substring(3)}"
            else -> {
                val split = clean.length - 3
                "${clean.substring(0, split)}+${clean.substring(split)}"
            }
        }
    }

    fun currentTimeMinutes(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun todayDateIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun dateMillisToIsoUtc(utcMillis: Long): String {
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun dateIsoToUtcMillis(dateIso: String): Long {
        val parts = dateIso.split("-")
        if (parts.size != 3) return System.currentTimeMillis()
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
        }
        return cal.timeInMillis
    }

    fun shiftDateIso(dateIso: String, daysDelta: Int): String {
        val parts = dateIso.split("-")
        if (parts.size != 3) return todayDateIso()
        val cal = Calendar.getInstance().apply {
            clear()
            set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
            add(Calendar.DAY_OF_MONTH, daysDelta)
        }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun formatDateFriendly(dateIso: String): String {
        val parts = dateIso.split("-")
        if (parts.size != 3) return dateIso
        val cal = Calendar.getInstance().apply {
            clear()
            set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
        }
        val sdf = SimpleDateFormat("EEE, dd/MM/yyyy", ptBrLocale)
        return sdf.format(cal.time).replaceFirstChar { it.titlecase(ptBrLocale) }
    }

    fun formatDateNumeric(dateIso: String): String {
        val parts = dateIso.split("-")
        if (parts.size != 3) return dateIso
        return "${parts[2]}/${parts[1]}/${parts[0]}"
    }

    fun formatProductionShareText(
        dateIso: String,
        entries: List<DailyEntryEntity>,
        productions: List<ProductionEntryEntity>,
        totalProductionKm: Double
    ): String = buildString {
        appendLine("INFORMAÇÕES REFERENTES A PRODUÇÃO DIA ${formatDateNumeric(dateIso)}")
        appendLine()
        if (entries.isEmpty()) {
            appendLine("Nenhum apontamento registrado.")
        } else {
            entries.forEach { entry ->
                val start = formatMinutesAsClock(entry.startMinutes)
                val end = formatMinutesAsClock(entry.endMinutes)
                val nextDay = if (entry.crossesMidnight) " (+1d)" else ""
                val duration = formatDurationCompact(entry.durationMinutes)
                val codeAndDesc = if (entry.description.isNotBlank()) {
                    "${entry.code} - ${entry.description.trim()}"
                } else {
                    entry.code
                }
                appendLine("$codeAndDesc | $start - $end$nextDay | $duration")
            }
        }
        appendLine()
        appendLine("RESUMO DA PRODUÇÃO (KM)")
        if (productions.isEmpty()) {
            appendLine("Nenhum trecho de KM registrado.")
        } else {
            productions.forEach { prod ->
                val sb = prod.sb.ifBlank { "SB" }
                appendLine(
                    "$sb | ${formatKm(prod.kmInitial)} → ${formatKm(prod.kmFinal)} | ${formatKmTotal(prod.kmTotal)} km"
                )
            }
        }
        append("PRODUÇÃO TOTAL (KM): ${formatKmTotal(totalProductionKm)} km")
    }
}
