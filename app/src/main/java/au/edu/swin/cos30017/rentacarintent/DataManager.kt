package au.edu.swin.cos30017.rentacarintent

object DataManager {
    // Master list of all 15 cars
    val cars = mutableListOf<Car>()

    // Credit limits for the logic check (Step 3)
    const val MAX_CREDIT_PER_CAR = 400
    const val MAX_TOTAL_CREDIT = 500
    var currentBalance = 500

    init {
        loadCars()
    }

    private fun loadCars() {
        // We use a helper list for the 3 placeholder images
        val placeholders = listOf(
            android.R.drawable.ic_menu_gallery,
            android.R.drawable.ic_menu_camera,
            android.R.drawable.ic_menu_slideshow
        )

        // Adding 15 cars to satisfy the project rubric
        cars.add(Car(1, "Toyota", "Supra", 2023, 4.8f, 5000, 150, placeholders))
        cars.add(Car(2, "Nissan", "GT-R", 2022, 4.9f, 12000, 200, placeholders))
        cars.add(Car(3, "Ford", "F-150", 2021, 4.2f, 45000, 80, placeholders))
        cars.add(Car(4, "Tesla", "Model S", 2024, 4.8f, 2000, 120, placeholders))
        cars.add(Car(5, "Honda", "Civic", 2020, 3.5f, 60000, 45, placeholders))
        cars.add(Car(6, "BMW", "M4", 2023, 4.7f, 8000, 180, placeholders))
        cars.add(Car(7, "Audi", "RS6", 2022, 4.9f, 15000, 220, placeholders))
        cars.add(Car(8, "Mazda", "RX-7", 1998, 4.6f, 95000, 70, placeholders))
        cars.add(Car(9, "Subaru", "WRX STI", 2021, 4.4f, 30000, 90, placeholders))
        cars.add(Car(10, "Porsche", "911", 2024, 5.0f, 500, 350, placeholders))
        cars.add(Car(11, "Hyundai", "Ioniq 5", 2023, 4.3f, 10000, 110, placeholders))
        cars.add(Car(12, "Kia", "EV6", 2023, 4.4f, 9000, 105, placeholders))
        cars.add(Car(13, "Lexus", "LC500", 2022, 4.7f, 11000, 190, placeholders))
        cars.add(Car(14, "Chevrolet", "Corvette", 2023, 4.8f, 4000, 210, placeholders))
        cars.add(Car(15, "Volkswagen", "Golf R", 2021, 4.1f, 25000, 85, placeholders))
    }

    // Helper functions for filters
    fun getFavoriteCars() = cars.filter { it.isFavorite }
    fun getRentedCars() = cars.filter { it.isRented }
}