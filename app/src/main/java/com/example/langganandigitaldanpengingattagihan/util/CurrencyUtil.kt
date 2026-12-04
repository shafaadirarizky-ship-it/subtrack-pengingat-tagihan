package com.example.langganandigitaldanpengingattagihan.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyUtil {
    fun formatRupiah(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        formatter.maximumFractionDigits = 0
        return formatter.format(amount)
    }

    fun parseRupiah(input: String): Double {
        val cleanString = input.replace("[^0-9]".toRegex(), "")
        if (cleanString.isEmpty()) return 0.0
        return cleanString.toDoubleOrNull() ?: 0.0
    }

    fun toMonthlyCost(cost: Double, cycle: String): Double {
        return when (cycle) {
            "Mingguan" -> cost * (52.0 / 12.0)
            "Bulanan" -> cost
            "Triwulan" -> cost / 3.0
            "Tahunan" -> cost / 12.0
            else -> cost
        }
    }
}
