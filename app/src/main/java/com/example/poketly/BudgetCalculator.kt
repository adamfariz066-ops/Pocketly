package com.example.poketly
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale
enum class BudgetStatus(val label: String) {
    SAFE("Safe"),
    BE_CAREFUL("Be Careful"),
    EXCEEDED("Exceeded")
}

data class BudgetResult(
    val usableBalance: Double,
    val dailyBudget: Double,
    val remainingToday: Double,
    val status: BudgetStatus,
    val emergencyFund: Double?,   // null kalau saving mode off
    val newBudget: Double?,       // null kalau tak Exceeded atau tiada hari lagi
    val isLastDay: Boolean,
    val onlyCoversFixedCosts: Boolean
)
data class ValidationResult(
    val balanceError: String? = null,
    val fixedError: String? = null,
    val dateError: String? = null,
    val spentError: String? = null
) {
    val isValid: Boolean
        get() = balanceError == null && fixedError == null &&
                dateError == null && spentError == null
}
object BudgetCalculator {

    private const val EPS = 1e-9  // toleransi untuk ketepatan Double
    private val NUMBER = Regex("^-?\\d+(\\.\\d+)?$")

    fun money(v: Double): String = String.format(Locale.US, "RM%.2f", v)

    // Pulang null kalau kosong atau bukan nombor
    fun parseAmount(text: String?): Double? {
        val t = text?.trim()?.replace(',', '.') ?: return null
        if (t.isEmpty() || !NUMBER.matches(t)) return null
        return t.toDoubleOrNull()
    }

    fun daysUntil(today: LocalDate, next: LocalDate): Int =
        ChronoUnit.DAYS.between(today, next).toInt()

    private fun checkAmount(text: String?, name: String, example: String): String? {
        if (text.isNullOrBlank()) return "Enter $name in RM (example: $example)"
        val v = parseAmount(text) ?: return "$name must be a valid number, e.g. $example"
        if (v < 0) return "$name cannot be negative"
        if (v > 1_000_000) return "$name is too large (maximum RM1,000,000)"
        return null
    }

    fun validate(
        balanceText: String?, fixedText: String?, spentText: String?,
        nextIncome: LocalDate?, today: LocalDate
    ): ValidationResult {
        val balanceErr = checkAmount(balanceText, "Current balance", "300")
        var fixedErr = checkAmount(fixedText, "Fixed costs", "100")
        val spentErr = checkAmount(spentText, "Today's spending", "0 if you have not spent yet")

        if (balanceErr == null && fixedErr == null) {
            val b = parseAmount(balanceText)!!
            val f = parseAmount(fixedText)!!
            if (f > b) fixedErr = "Fixed costs (${money(f)}) are more than your balance (${money(b)})"
        }

        val dateErr = when {
            nextIncome == null -> "Select your next income date"
            !nextIncome.isAfter(today) -> "Next income date must be after today"
            daysUntil(today, nextIncome) > 365 -> "Next income date must be within 1 year"
            else -> null
        }
        return ValidationResult(balanceErr, fixedErr, dateErr, spentErr)
    }

    fun calculate(
        balance: Double,
        fixedCosts: Double,
        daysRemaining: Int,
        spent: Double,
        savingMode: Boolean
    ): BudgetResult {
        // Rule 1: usable balance
        val usable = balance - fixedCosts

        // Rule 2: base budget, dan saving mode
        val base = usable / daysRemaining
        val daily = if (savingMode) base * 0.9 else base
        val emergency = if (savingMode) usable * 0.1 else null

        // Rule 3: status
        val status = when {
            daily <= EPS -> if (spent > EPS) BudgetStatus.EXCEEDED else BudgetStatus.SAFE
            spent <= daily * 0.8 + EPS -> BudgetStatus.SAFE
            spent <= daily + EPS -> BudgetStatus.BE_CAREFUL
            else -> BudgetStatus.EXCEEDED
        }

        // Rule 4: new budget bila Exceeded
        val newBudget = if (status == BudgetStatus.EXCEEDED && daysRemaining > 1) {
            ((usable - spent) / (daysRemaining - 1)).coerceAtLeast(0.0)
        } else null

        // Rule 5: notis
        return BudgetResult(
            usableBalance = usable,
            dailyBudget = daily,
            remainingToday = daily - spent,
            status = status,
            emergencyFund = emergency,
            newBudget = newBudget,
            isLastDay = daysRemaining == 1,
            onlyCoversFixedCosts = usable <= EPS
        )
    }
}