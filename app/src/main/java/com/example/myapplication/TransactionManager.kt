package com.example.myapplication

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.UUID

object TransactionManager {
    private const val PREFS_NAME = "TransactionPrefs"
    private const val KEY_TRANSACTIONS = "transactions"
    
    private lateinit var sharedPreferences: SharedPreferences
    private val gson = Gson()

    fun init(context: Context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getTransactions(): List<Transaction> {
        val json = sharedPreferences.getString(KEY_TRANSACTIONS, null) ?: return emptyList()
        val type = object : TypeToken<List<Transaction>>() {}.type
        val transactions = gson.fromJson<List<Transaction>>(json, type) ?: emptyList()
        return transactions.sortedByDescending { it.timestamp }
    }

    fun addTransaction(type: String, category: String, amount: Double, description: String, isAuto: Boolean = false): Transaction {
        val transaction = Transaction(
            id = UUID.randomUUID().toString(),
            type = type,
            category = category,
            amount = amount,
            description = description,
            timestamp = System.currentTimeMillis(),
            isAuto = isAuto
        )
        
        val transactions = getTransactions().toMutableList()
        transactions.add(0, transaction)
        saveTransactions(transactions)
        
        return transaction
    }

    fun deleteTransaction(transactionId: String): Boolean {
        val transactions = getTransactions().toMutableList()
        val removed = transactions.removeAll { it.id == transactionId }
        if (removed) {
            saveTransactions(transactions)
        }
        return removed
    }

    fun clearAllTransactions() {
        sharedPreferences.edit().remove(KEY_TRANSACTIONS).apply()
    }

    fun getTotalIncome(): Double {
        return getTransactions()
            .filter { it.type == "income" }
            .sumOf { it.amount }
    }

    fun getTotalExpense(): Double {
        return getTransactions()
            .filter { it.type == "expense" }
            .sumOf { it.amount }
    }

    fun getBalance(): Double {
        return getTotalIncome() - getTotalExpense()
    }

    private fun saveTransactions(transactions: List<Transaction>) {
        val json = gson.toJson(transactions)
        sharedPreferences.edit().putString(KEY_TRANSACTIONS, json).apply()
    }
}
