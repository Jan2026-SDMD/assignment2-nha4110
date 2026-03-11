package au.edu.swin.cos30017.rentacarintent

object DataManager {
    // Master list of all cars
    val cars = mutableListOf<Car>()

    // Credit limits for the logic check
    const val MAX_CREDIT_PER_CAR = 400
    const val MAX_TOTAL_CREDIT = 500
    var currentBalance = 500

    init {
        loadCars()
    }

    private fun loadCars() {
        // Placeholder images
        val placeholders = listOf(
            android.R.drawable.ic_menu_gallery,
            android.R.drawable.ic_menu_camera,
            android.R.drawable.ic_menu_slideshow
        )

        // Balanced Data: Lower prices to allow 1-7 day rentals
        // Balanced Ratings: Mix of 3.0 to 5.0 for better sorting variety
        cars.add(Car(1, "Toyota", "Supra", 2023, 4.8f, 5000, 55, placeholders))
        cars.add(Car(2, "Nissan", "GT-R", 2022, 4.9f, 12000, 57, placeholders))
        cars.add(Car(3, "Ford", "F-150", 2021, 4.1f, 45000, 45, placeholders))
        cars.add(Car(4, "Tesla", "Model S", 2024, 4.5f, 2000, 56, placeholders))
        cars.add(Car(5, "Honda", "Civic", 2020, 3.8f, 60000, 35, placeholders))
        cars.add(Car(6, "BMW", "M4", 2023, 4.6f, 8000, 55, placeholders))
        cars.add(Car(7, "Audi", "RS6", 2022, 4.7f, 15000, 57, placeholders))
        cars.add(Car(8, "Mazda", "RX-7", 1998, 4.9f, 95000, 40, placeholders))
        cars.add(Car(9, "Subaru", "WRX STI", 2021, 4.2f, 30000, 42, placeholders))
        cars.add(Car(10, "Porsche", "911", 2024, 5.0f, 500, 90, placeholders)) // Luxury option
        cars.add(Car(11, "Hyundai", "Ioniq 5", 2023, 4.0f, 10000, 48, placeholders))
        cars.add(Car(12, "Kia", "EV6", 2023, 3.9f, 9000, 47, placeholders))
        cars.add(Car(13, "Lexus", "LC500", 2022, 4.4f, 11000, 54, placeholders))
        cars.add(Car(14, "Chevrolet", "Corvette", 2023, 4.3f, 4000, 56, placeholders))
        cars.add(Car(15, "Volkswagen", "Golf R", 2021, 4.1f, 25000, 38, placeholders))
    }

    // Filters used by MainActivity
    fun getAvailableCars() = cars.filter { !it.isRented }
    fun getFavoriteCars() = cars.filter { it.isFavorite && !it.isRented }
}