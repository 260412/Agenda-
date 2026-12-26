package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateFormatUtils {
    private val spanishLocale = Locale.forLanguageTag("es-AR")
    private val isoFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val dayLabelFormat get() = SimpleDateFormat("EEE d MMM", spanishLocale)
    private val fullDateFormat get() = SimpleDateFormat("EEEE d 'de' MMMM", spanishLocale)
    private val shortWeekdayFormat get() = SimpleDateFormat("EEE", spanishLocale)
    private val dayNumberFormat get() = SimpleDateFormat("d", Locale.US)
    private val monthShortFormat get() = SimpleDateFormat("MMM", spanishLocale)
    private val dateTimeFormat get() = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

    fun todayKey(): String = isoFormat.format(Date())

    fun addDays(dateKey: String, days: Int): String {
        val cal = Calendar.getInstance()
        cal.time = parseDate(dateKey) ?: Date()
        cal.add(Calendar.DAY_OF_YEAR, days)
        return isoFormat.format(cal.time)
    }

    fun parseDate(dateKey: String): Date? = runCatching { isoFormat.parse(dateKey) }.getOrNull()

    fun formatDayLabel(dateKey: String): String {
        val today = todayKey()
        val tomorrow = addDays(today, 1)
        val yesterday = addDays(today, -1)
        return when (dateKey) {
            today -> "Hoy"
            tomorrow -> "Mañana"
            yesterday -> "Ayer"
            else -> {
                val date = parseDate(dateKey) ?: return dateKey
                dayLabelFormat.format(date).replaceFirstChar { it.uppercase() }
            }
        }
    }

    fun formatFullDate(dateKey: String): String {
        val date = parseDate(dateKey) ?: return dateKey
        return fullDateFormat.format(date).replaceFirstChar { it.uppercase() }
    }

    fun formatWeekdayShort(dateKey: String): String {
        val date = parseDate(dateKey) ?: return ""
        return shortWeekdayFormat.format(date).replace(".", "").take(3).uppercase()
    }

    fun formatDayNumber(dateKey: String): String {
        val date = parseDate(dateKey) ?: return ""
        return dayNumberFormat.format(date)
    }

    fun formatMonthShort(dateKey: String): String {
        val date = parseDate(dateKey) ?: return ""
        return monthShortFormat.format(date).replace(".", "").replaceFirstChar { it.uppercase() }
    }

    fun generateDateStrip(startDaysOffset: Int = -2, count: Int = 14): List<String> {
        val today = todayKey()
        return (0 until count).map { idx -> addDays(today, startDaysOffset + idx) }
    }

    fun generateTimeSlots(openHour: Int, closeHour: Int, intervalMinutes: Int): List<String> {
        val safeOpen = openHour.coerceIn(6, 12)
        val safeClose = closeHour.coerceIn(safeOpen + 2, 22)
        val safeInterval = intervalMinutes.coerceIn(30, 120)
        val slots = mutableListOf<String>()
        var currentMinutes = safeOpen * 60
        val endMinutes = safeClose * 60
        while (currentMinutes < endMinutes) {
            val h = currentMinutes / 60
            val m = currentMinutes % 60
            slots.add(String.format(Locale.US, "%02d:%02d", h, m))
            currentMinutes += safeInterval
        }
        return slots
    }

    fun appointmentTriggerMillis(dateKey: String, timeSlot: String, minutesBefore: Int): Long {
        val parsed = runCatching { dateTimeFormat.parse("$dateKey $timeSlot") }.getOrNull() ?: return 0L
        return parsed.time - minutesBefore * 60_000L
    }

    fun parseWorkingDays(workingDaysCsv: String): Set<Int> {
        val parsed = workingDaysCsv.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in Calendar.SUNDAY..Calendar.SATURDAY }
            .toSet()
        return parsed.ifEmpty { setOf(Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY) }
    }

    fun isWorkingDay(dateKey: String, workingDaysCsv: String): Boolean {
        val date = parseDate(dateKey) ?: return true
        val cal = Calendar.getInstance().apply { time = date }
        return cal.get(Calendar.DAY_OF_WEEK) in parseWorkingDays(workingDaysCsv)
    }

    fun workingDaysLabel(dayOfWeek: Int): String = when (dayOfWeek) {
        Calendar.MONDAY -> "Lun"
        Calendar.TUESDAY -> "Mar"
        Calendar.WEDNESDAY -> "Mié"
        Calendar.THURSDAY -> "Jue"
        Calendar.FRIDAY -> "Vie"
        Calendar.SATURDAY -> "Sáb"
        Calendar.SUNDAY -> "Dom"
        else -> ""
    }

    val orderedWeekDays: List<Int> = listOf(
        Calendar.MONDAY,
        Calendar.TUESDAY,
        Calendar.WEDNESDAY,
        Calendar.THURSDAY,
        Calendar.FRIDAY,
        Calendar.SATURDAY,
        Calendar.SUNDAY
    )

    fun formatCurrency(amount: Double, symbol: String = "$"): String {
        val nf = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-AR")).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
        }
        return "$symbol${nf.format(amount)}"
    }
}
