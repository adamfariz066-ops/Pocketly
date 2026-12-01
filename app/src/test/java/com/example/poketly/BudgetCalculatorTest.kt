package com.example.poketly

import org.junit.Assert.*
import org.junit.Test

class BudgetCalculatorTest {
    private val delta = 0.005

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
    fun boundary_lastDay_exactly80Percent() {
        val r = BudgetCalculator.calculate(80.0, 30.0, 1, 40.0, false)
        assertEquals(50.0, r.dailyBudget, delta)
        assertEquals(BudgetStatus.SAFE, r.status)
        assertTrue(r.isLastDay)
    }
}