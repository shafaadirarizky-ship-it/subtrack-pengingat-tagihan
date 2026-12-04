package com.example.langganandigitaldanpengingattagihan.data.model

import com.google.firebase.firestore.DocumentId

data class Subscription(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val serviceName: String = "",
    val cost: Double = 0.0,
    val billingCycle: String = "Bulanan", // Mingguan, Bulanan, Triwulan, Tahunan
    val nextBillingDate: Long = System.currentTimeMillis(),
    val category: String = "Hiburan", // Hiburan, Edukasi, Utilitas, Software, Lainnya
    val paymentMethod: String = "Kartu Kredit", // Kartu Kredit, Debit, E-Wallet, Transfer Bank, Pulsa, Lainnya
    val notes: String? = null,
    @field:JvmField
    val isActive: Boolean = true
)
