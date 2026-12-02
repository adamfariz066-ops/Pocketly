package com.example.poketly

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class BudgetCalculatorTest {
    private val delta = 0.005
    private val today = LocalDate.of(2026, 12, 1)

    // ---------- NORMAL (4) ----------
    @Test
    fun normal_safe() {
        val r = BudgetCalculator.calculate(300.0, 100.0, 10, 15.0, false)
        assertEquals(20.0, r.dailyBudget, delta)
        assertEquals(5.0, r.remainingToday, delta)
        assertEquals(BudgetStatus.SAFE, r.status)
    }

    @Test
    fun normal_savingMode_beCareful() {
        val r = BudgetCalculator.calculate(500.0, 150.0, 14, 20.0, true)
        assertEquals(22.5, r.dailyBudget, delta)
        assertEquals(35.0, r.emergencyFund!!, delta)
        assertEquals(2.5, r.remainingToday, delta)
        assertEquals(BudgetStatus.BE_CAREFUL, r.status)
    }

    @Test
    fun normal_exceeded_newBudget() {
        val r = BudgetCalculator.calculate(300.0, 100.0, 10, 30.0, false)
        assertEquals(BudgetStatus.EXCEEDED, r.status)
        assertEquals(18.89, r.newBudget!!, delta)
    }

    @Test
    fun normal_zeroSpending_safe() {
        val r = BudgetCalculator.calculate(1000.0, 400.0, 30, 0.0, false)
        assertEquals(20.0, r.dailyBudget, delta)
        assertEquals(20.0, r.remainingToday, delta)
        assertEquals(BudgetStatus.SAFE, r.status)
    }

    // ---------- BOUNDARY (2) ----------
    @Test
    fun boundary_lastDay_exactly80Percent() {
        val r = BudgetCalculator.calculate(80.0, 30.0, 1, 40.0, false)
        assertEquals(50.0, r.dailyBudget, delta)
        assertEquals(BudgetStatus.SAFE, r.status)
        assertTrue(r.isLastDay)
    }

    @Test
    fun boundary_usableBalanceZero() {
        val r = BudgetCalculator.calculate(200.0, 200.0, 5, 0.0, false)
        assertEquals(0.0, r.dailyBudget, delta)
        assertTrue(r.onlyCoversFixedCosts)
    }

    // ---------- INVALID (2) ----------
    @Test
    fun invalid_dateTodayOrPast() {
        val v1 = BudgetCalculator.validate("300", "100", "0", today, today)
        val v2 = BudgetCalculator.validate("300", "100", "0", today.minusDays(3), today)
        assertEquals("Next income date must be after today", v1.dateError)
        assertEquals("Next income date must be after today", v2.dateError)
    }

    @Test
    fun invalid_blankNegativeText_andFixedMoreThanBalance() {
        val v = BudgetCalculator.validate("", "-5", "abc", today.plusDays(5), today)
        assertNotNull(v.balanceError)
        assertNotNull(v.fixedError)
        assertNotNull(v.spentError)
        assertFalse(v.isValid)

        val v2 = BudgetCalculator.validate("100", "150", "0", today.plusDays(5), today)
        assertNotNull(v2.fixedError)
    }
}
