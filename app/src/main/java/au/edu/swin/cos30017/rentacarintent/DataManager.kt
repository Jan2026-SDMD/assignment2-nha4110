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
        // Car 1
        cars.add(Car(1, "Aether", "Stratus", 2024, 4.85f, 1200, 85,
            listOf(R.drawable.car1_a, R.drawable.car1_b, R.drawable.car1_c)))

        // Car 2
        cars.add(Car(2, "Apex", "G-Force", 2023, 4.92f, 5400, 75,
            listOf(R.drawable.car2_a, R.drawable.car2_b, R.drawable.car2_c)))

        // Car 3
        cars.add(Car(3, "Titan", "Ridge", 2022, 4.15f, 42000, 55,
            listOf(R.drawable.car3_a, R.drawable.car3_b, R.drawable.car3_c)))

        // Car 4
        cars.add(Car(4, "Volt", "Nexus", 2024, 4.48f, 3100, 95,
            listOf(R.drawable.car4_a, R.drawable.car4_b, R.drawable.car4_c)))

        // Car 5
        cars.add(Car(5, "Zenith", "Eco", 2021, 3.75f, 58000, 35,
            listOf(R.drawable.car5_a, R.drawable.car5_b, R.drawable.car5_c)))

        // Car 6
        cars.add(Car(6, "Saito", "Ronin", 2023, 4.62f, 8200, 70,
            listOf(R.drawable.car6_a, R.drawable.car6_b, R.drawable.car6_c)))

        // Car 7
        cars.add(Car(7, "Luna", "Eclipse", 2024, 4.78f, 1500, 110,
            listOf(R.drawable.car7_a, R.drawable.car7_b, R.drawable.car7_c)))

        // Car 8
        cars.add(Car(8, "Vantage", "Heritage", 1998, 4.95f, 92000, 65,
            listOf(R.drawable.car8_a, R.drawable.car8_b, R.drawable.car8_c)))

        // Car 9
        cars.add(Car(9, "Icarus", "Drift", 2022, 4.23f, 28000, 52,
            listOf(R.drawable.car9_a, R.drawable.car9_b, R.drawable.car9_c)))

        // Car 10
        cars.add(Car(10, "Kinetik", "Mach 1", 2025, 5.00f, 450, 150,
            listOf(R.drawable.car10_a, R.drawable.car10_b, R.drawable.car10_c)))

        // Car 11
        cars.add(Car(11, "Nebula", "Flow", 2023, 4.05f, 11000, 48,
            listOf(R.drawable.car11_a, R.drawable.car11_b, R.drawable.car11_c)))

        // Car 12
        cars.add(Car(12, "Sol", "Horizon", 2024, 3.92f, 9200, 47,
            listOf(R.drawable.car12_a, R.drawable.car12_b, R.drawable.car12_c)))

        // Car 13
        cars.add(Car(13, "Argentum", "Luxe", 2022, 4.41f, 13500, 88,
            listOf(R.drawable.car13_a, R.drawable.car13_b, R.drawable.car13_c)))

        // Car 14
        cars.add(Car(14, "Velocity", "Sting", 2023, 4.36f, 5100, 78,
            listOf(R.drawable.car14_a, R.drawable.car14_b, R.drawable.car14_c)))

        // Car 15
        cars.add(Car(15, "Urban", "Mite", 2021, 4.18f, 26000, 32,
            listOf(R.drawable.car15_a, R.drawable.car15_b, R.drawable.car15_c)))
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