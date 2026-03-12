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
        // Car 1 - Aether Stratus
        cars.add(Car(1, "Aether", "Stratus", 2024, 4.8f, 1200, 85,
            listOf(R.drawable.car1_a, R.drawable.car1_b, R.drawable.car1_c)))

        // Car 2 - Apex G-Force
        cars.add(Car(2, "Apex", "G-Force", 2023, 4.9f, 5400, 75,
            listOf(R.drawable.car2_a, R.drawable.car2_b, R.drawable.car2_c)))

        // Car 3 - Titan Ridge
        cars.add(Car(3, "Titan", "Ridge", 2022, 4.2f, 42000, 55,
            listOf(R.drawable.car3_a, R.drawable.car3_b, R.drawable.car3_c)))

        // Car 4 - Volt Nexus
        cars.add(Car(4, "Volt", "Nexus", 2024, 4.5f, 3100, 95,
            listOf(R.drawable.car4_a, R.drawable.car4_b, R.drawable.car4_c)))

        // Car 5 - Zenith Eco
        cars.add(Car(5, "Zenith", "Eco", 2021, 3.8f, 58000, 35,
            listOf(R.drawable.car5_a, R.drawable.car5_b, R.drawable.car5_c)))

        // Car 6 - Saito Ronin
        cars.add(Car(6, "Saito", "Ronin", 2023, 4.6f, 8200, 70,
            listOf(R.drawable.car6_a, R.drawable.car6_b, R.drawable.car6_c)))

        // Car 7 - Luna Eclipse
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