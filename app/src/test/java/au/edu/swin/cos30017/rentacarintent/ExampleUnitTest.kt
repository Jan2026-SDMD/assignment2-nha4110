package au.edu.swin.cos30017.rentacarintent

import org.junit.Test
import org.junit.Assert.*

class RentalLogicTest {

    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun testCreditCalculation() {
        val dailyRate = 100
        val days = 3
        val totalCost = dailyRate * days

        val userBalance = 500

        // Assert that the user has enough credits
        assertTrue("User should have enough credits", userBalance >= totalCost)

        // Assert that a 6-day rental would fail
        val expensiveDays = 6
        val failCost = dailyRate * expensiveDays
        assertFalse("User should NOT have enough credits", userBalance >= failCost)
    }
}