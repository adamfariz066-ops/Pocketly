package com.example.poketly

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SavedRecord(
    val balance: Double,
    val fixedCosts: Double,
    val nextIncomeEpochDay: Long,
    val spent: Double,
    val savingMode: Boolean,
    val daysRemaining: Int,
    val dailyBudget: Double,
    val remainingToday: Double,
    val status: String,
    val emergencyFund: Double?,
    val newBudget: Double?,
    val timestamp: Long
) {
    // Teks untuk share: tiada baki, tiada data peribadi
    fun shareText(): String {
        val dayWord = if (daysRemaining == 1) "day" else "days"
        return "My daily budget is ${BudgetCalculator.money(dailyBudget)} for $daysRemaining $dayWord. Status: $status."
    }

    fun timeText(): String =
        SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.ENGLISH).format(Date(timestamp))
}

object RecordStore {
    private const val PREFS = "budget_prefs"

    fun save(context: Context, r: SavedRecord) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("balance", r.balance.toString())
            .putString("fixed", r.fixedCosts.toString())
            .putLong("nextIncome", r.nextIncomeEpochDay)
            .putString("spent", r.spent.toString())
            .putBoolean("saving", r.savingMode)
            .putInt("days", r.daysRemaining)
            .putString("daily", r.dailyBudget.toString())
            .putString("remaining", r.remainingToday.toString())
            .putString("status", r.status)
            .putString("emergency", r.emergencyFund?.toString())
            .putString("newBudget", r.newBudget?.toString())
            .putLong("time", r.timestamp)
            .putBoolean("exists", true)
            .apply()
    }

    // Pulang null kalau belum ada rekod atau data rosak (tak crash)
    fun load(context: Context): SavedRecord? {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!p.getBoolean("exists", false)) return null
        return try {
            SavedRecord(
                balance = p.getString("balance", null)!!.toDouble(),
                fixedCosts = p.getString("fixed", null)!!.toDouble(),
                nextIncomeEpochDay = p.getLong("nextIncome", 0L),
                spent = p.getString("spent", null)!!.toDouble(),
                savingMode = p.getBoolean("saving", false),
                daysRemaining = p.getInt("days", 1),
                dailyBudget = p.getString("daily", null)!!.toDouble(),
                remainingToday = p.getString("remaining", null)!!.toDouble(),
                status = p.getString("status", "")!!,
                emergencyFund = p.getString("emergency", null)?.toDouble(),
                newBudget = p.getString("newBudget", null)?.toDouble(),
                timestamp = p.getLong("time", 0L)
            )
        } catch (e: Exception) {
            null
        }
    }
}