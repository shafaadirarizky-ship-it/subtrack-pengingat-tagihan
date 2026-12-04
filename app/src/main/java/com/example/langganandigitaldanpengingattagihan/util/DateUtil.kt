package com.example.langganandigitaldanpengingattagihan.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtil {

    fun formatDateIndonesian(timeInMillis: Long): String {
        val sdf = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
        return sdf.format(Date(timeInMillis))
    }

    fun formatDate(timeInMillis: Long): String {
        return formatDateIndonesian(timeInMillis)
    }

    fun getRemainingDays(billingDateMillis: Long): Int {
        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val targetCal = Calendar.getInstance().apply {
            timeInMillis = billingDateMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val diffInMillis = targetCal.timeInMillis - todayCal.timeInMillis
        return TimeUnit.MILLISECONDS.toDays(diffInMillis).toInt()
    }

    fun calculateNextBillingDate(currentMillis: Long, cycle: String): Long {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val cal = Calendar.getInstance().apply {
            timeInMillis = currentMillis
        }

        while (cal.timeInMillis < today) {
            when (cycle) {
                "Mingguan" -> cal.add(Calendar.DAY_OF_YEAR, 7)
                "Bulanan" -> cal.add(Calendar.MONTH, 1)
                "Triwulan" -> cal.add(Calendar.MONTH, 3)
                "Tahunan" -> cal.add(Calendar.YEAR, 1)
                else -> cal.add(Calendar.MONTH, 1)
            }
        }
        return cal.timeInMillis
    }

    fun advanceOneCycle(currentMillis: Long, cycle: String): Long {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val cal = Calendar.getInstance().apply {
            timeInMillis = currentMillis
        }

        do {
            when (cycle) {
                "Mingguan" -> cal.add(Calendar.DAY_OF_YEAR, 7)
                "Bulanan" -> cal.add(Calendar.MONTH, 1)
                "Triwulan" -> cal.add(Calendar.MONTH, 3)
                "Tahunan" -> cal.add(Calendar.YEAR, 1)
                else -> cal.add(Calendar.MONTH, 1)
            }
        } while (cal.timeInMillis <= today)

        return cal.timeInMillis
    }
}
