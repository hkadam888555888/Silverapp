package com.chandilab.app.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object Formatters {
    private val inLocale = Locale("en", "IN")

    fun rupees(amount: Double, showDecimals: Boolean = false): String {
        if (!amount.isFinite()) return "₹0"
        val isNeg = amount < -0.004
        val absVal = abs(amount).coerceAtMost(999_999_999_999.0)
        val formatted = if (showDecimals) {
            val whole = absVal.toLong()
            val dec = ((absVal - whole) * 100.0).roundToLong().coerceIn(0, 99)
            "${formatIndianInteger(whole)}.${dec.toString().padStart(2, '0')}"
        } else {
            formatIndianInteger(absVal.roundToLong())
        }
        return if (isNeg) "-₹$formatted" else "₹$formatted"
    }

    private fun formatIndianInteger(value: Long): String {
        val str = value.toString()
        if (str.length <= 3) return str
        val last3 = str.takeLast(3)
        val rest = str.dropLast(3)
        val sb = StringBuilder()
        var count = 0
        for (i in rest.length - 1 downTo 0) {
            sb.append(rest[i])
            count++
            if (count % 2 == 0 && i != 0) sb.append(',')
        }
        return "${sb.reverse()},$last3"
    }

    fun grams(value: Double): String = if (!value.isFinite()) "0.000 g" else String.format(Locale.US, "%.3f g", value)
    fun gramsPlain(value: Double): String = if (!value.isFinite()) "0.000" else String.format(Locale.US, "%.3f", value)
    fun plainNumber(value: Double): String {
        if (!value.isFinite()) return "0"
        val formatted = String.format(Locale.US, "%.4f", value)
        val trimmed = formatted.trimEnd('0').trimEnd('.')
        return if (trimmed.isEmpty() || trimmed == "-0") "0" else trimmed
    }
    fun kg(grams: Double): String = if (!grams.isFinite()) "0.000 kg" else String.format(Locale.US, "%.3f kg", grams / 1000.0)
    fun purity(value: Double): String = if (!value.isFinite()) "0.00%" else String.format(Locale.US, "%.2f%%", value)
    fun purityShort(value: Double): String = if (!value.isFinite()) "0.0" else String.format(Locale.US, "%.1f", value)

    fun date(millis: Long): String = SimpleDateFormat("dd MMM yyyy", inLocale).format(Date(millis))
    fun dateShort(millis: Long): String = SimpleDateFormat("dd MMM", inLocale).format(Date(millis))
    fun dateTime(millis: Long): String = SimpleDateFormat("dd MMM yyyy, hh:mm a", inLocale).format(Date(millis))
    fun dayKey(millis: Long): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
    fun monthKey(millis: Long): String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date(millis))
    fun monthLabel(millis: Long): String = SimpleDateFormat("MMM yyyy", inLocale).format(Date(millis))

    fun greetingForHour(hour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): String = when {
        hour < 12 -> "Good Morning"
        hour < 17 -> "Good Afternoon"
        else -> "Good Evening"
    }

    fun daysAgo(millis: Long, nowMillis: Long = System.currentTimeMillis()): Int =
        ((nowMillis - millis).coerceAtLeast(0L) / 86_400_000L).toInt()

    fun startOfDay(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun endOfDay(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59); set(Calendar.MILLISECOND, 999)
    }.timeInMillis

    fun periodRange(
        type: PeriodType,
        customStart: Long? = null,
        customEnd: Long? = null,
        nowMillis: Long = System.currentTimeMillis()
    ): DateRange {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return when (type) {
            PeriodType.TODAY -> DateRange(startOfDay(nowMillis), endOfDay(nowMillis), "Today")
            PeriodType.YESTERDAY -> {
                cal.add(Calendar.DAY_OF_YEAR, -1)
                DateRange(startOfDay(cal.timeInMillis), endOfDay(cal.timeInMillis), "Yesterday")
            }
            PeriodType.THIS_WEEK -> {
                cal.firstDayOfWeek = Calendar.MONDAY
                cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                val start = startOfDay(cal.timeInMillis)
                cal.add(Calendar.DAY_OF_YEAR, 6)
                DateRange(start, endOfDay(cal.timeInMillis), "This Week")
            }
            PeriodType.THIS_MONTH -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                val start = startOfDay(cal.timeInMillis)
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
                DateRange(start, endOfDay(cal.timeInMillis), "This Month")
            }
            PeriodType.LAST_MONTH -> {
                cal.add(Calendar.MONTH, -1)
                cal.set(Calendar.DAY_OF_MONTH, 1)
                val start = startOfDay(cal.timeInMillis)
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
                DateRange(start, endOfDay(cal.timeInMillis), "Last Month")
            }
            PeriodType.THIS_YEAR -> {
                cal.set(Calendar.DAY_OF_YEAR, 1)
                val start = startOfDay(cal.timeInMillis)
                cal.set(Calendar.MONTH, Calendar.DECEMBER); cal.set(Calendar.DAY_OF_MONTH, 31)
                DateRange(start, endOfDay(cal.timeInMillis), "This Year")
            }
            PeriodType.ALL_TIME -> DateRange(0L, endOfDay(nowMillis), "All Time")
            PeriodType.CUSTOM -> {
                val s = startOfDay(customStart ?: (nowMillis - 30L * 86_400_000L))
                val e = endOfDay(customEnd ?: nowMillis)
                DateRange(minOf(s, e), maxOf(s, e), "${dateShort(minOf(s, e))} – ${dateShort(maxOf(s, e))}")
            }
        }
    }

    fun previousEqualRange(current: DateRange, type: PeriodType): DateRange? {
        if (type == PeriodType.ALL_TIME) return null
        val duration = (current.endMillis - current.startMillis).coerceAtLeast(86_400_000L)
        return if (type == PeriodType.THIS_MONTH || type == PeriodType.LAST_MONTH) {
            val cal = Calendar.getInstance().apply {
                timeInMillis = current.startMillis
                add(Calendar.MONTH, -1)
                set(Calendar.DAY_OF_MONTH, 1)
            }
            val s = startOfDay(cal.timeInMillis)
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
            DateRange(s, endOfDay(cal.timeInMillis), "Prev Month")
        } else {
            val prevEnd = current.startMillis - 1L
            DateRange(prevEnd - duration, prevEnd, "Previous")
        }
    }

    fun growthText(result: GrowthResult): String = when (result) {
        is GrowthResult.Percent -> "${if (result.value >= 0) "+" else ""}${String.format(Locale.US, "%.1f", result.value)}%"
        GrowthResult.New -> "New"
        GrowthResult.Flat -> "0%"
    }
}
