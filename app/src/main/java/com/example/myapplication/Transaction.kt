package com.example.myapplication

data class Transaction(
    val id: String,
    val type: String,  // "income" 或 "expense"
    val category: String,
    val amount: Double,
    val description: String,
    val timestamp: Long,
    val isAuto: Boolean = false  // 是否是自动记账
)
