package com.example.myapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val smsId: Long,
    val bank: String,
    val amountMinor: Long,
    val isCredit: Boolean,
    val timestampMillis: Long,
    val category: String
)
