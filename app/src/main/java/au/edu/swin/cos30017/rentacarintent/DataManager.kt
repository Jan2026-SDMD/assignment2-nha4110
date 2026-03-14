package au.edu.swin.cos30017.rentacarintent

object DataManager {
    val cars = mutableListOf<Car>()

    const val MAX_CREDIT_PER_CAR = 400
    const val MAX_TOTAL_CREDIT = 500
    var currentBalance = MAX_TOTAL_CREDIT

    init {
        loadCars()
    }

    private fun loadCars() {
        // Car 1 - Aether Stratus (Budget Option)
        // 7 days = 210 (Well within limits)
        cars.add(Car(1, "Aether", "Stratus", 2024, 4.8f, 1200, 30,
            listOf(R.drawable.car1_a, R.drawable.car1_b, R.drawable.car1_c)))

        // Car 2 - Apex G-Force (Mid-range)
        // 7 days = 350 (Fits under 400 cap, but takes most of 500 balance)
        cars.add(Car(2, "Apex", "G-Force", 2023, 4.9f, 5400, 50,
            listOf(R.drawable.car2_a, R.drawable.car2_b, R.drawable.car2_c)))

        // Car 3 - Titan Ridge (Cheap Utility)
        // 7 days = 175
        cars.add(Car(3, "Titan", "Ridge", 2022, 4.2f, 42000, 25,
            listOf(R.drawable.car3_a, R.drawable.car3_b, R.drawable.car3_c)))

        // Car 4 - Volt Nexus (Premium Electric)
        // 6 days = 390 (Valid), 7 days = 455 (Fails 400 limit check)
        cars.add(Car(4, "Volt", "Nexus", 2024, 4.5f, 3100, 65,
            listOf(R.drawable.car4_a, R.drawable.car4_b, R.drawable.car4_c)))

        // Car 5 - Zenith Eco (Economy)
        // 7 days = 140
        cars.add(Car(5, "Zenith", "Eco", 2021, 3.8f, 58000, 20,
            listOf(R.drawable.car5_a, R.drawable.car5_b, R.drawable.car5_c)))

        // Car 6 - Santo Ronin (Sport)
        // 5 days = 400 (Valid), 6 days = 480 (Fails 400 limit check)
        cars.add(Car(6, "Santo", "Ronin", 2023, 4.6f, 8200, 80,
            listOf(R.drawable.car6_a, R.drawable.car6_b, R.drawable.car6_c)))

        // Car 7 - Luna Eclipse (Luxury - The "Tutor Trap")
        // 4 days = 440 (Fails 400 limit check immediately)
        // Even 1 day (110) is fine, but you can never rent this for a full week.
        cars.add(Car(7, "Luna", "Eclipse", 2024, 4.7f, 1500, 110,
            listOf(R.drawable.car7_a, R.drawable.car7_b, R.drawable.car7_c)))
    }

    fun getAvailableCars() = cars.filter { !it.isRented }
    fun getRentedCars() = cars.filter { it.isRented }
    fun getFavoriteCars() = cars.filter { it.isFavorite }

    fun updateCarStatus(carId: Int, rented: Boolean) {
        cars.find { it.id == carId }?.isRented = rented
    }

    fun updateCarRating(carId: Int, userRating: Float) {
        cars.find { it.id == carId }?.let { car ->
            car.rating = (car.rating + userRating) / 2f
        }
    }
}