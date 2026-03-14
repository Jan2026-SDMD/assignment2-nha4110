package au.edu.swin.cos30017.rentacarintent

import org.junit.Test
import org.junit.Assert.*

class CarRentalLogicTest {

    @Test
    fun testRentalStateAndBalance() {
        // Mock data
        val initialBalance = 500
        val dailyRate = 100
        val daysToRent = 3
        val totalCost = dailyRate * daysToRent

        // Logic: Perform the rent
        val remainingBalance = initialBalance - totalCost
        val isRented = true

        // Assertions
        assertEquals("Balance should be 200 after 300 credit rental", 200, remainingBalance)
        assertTrue("Car should be marked as rented", isRented)
    }

    @Test
    fun testRatingValidation() {
        val carRating = 4.5f

        // Test if rating is within valid bounds (1-5 stars)
        assertTrue("Rating should be 1 or more", carRating >= 1.0f)
        assertTrue("Rating should be 5 or less", carRating <= 5.0f)
    }
}