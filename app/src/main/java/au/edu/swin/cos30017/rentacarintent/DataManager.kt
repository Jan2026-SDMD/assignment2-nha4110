package au.edu.swin.cos30017.rentacarintent

object DataManager {
    // This is the master list that all screens will use
    val cars = mutableListOf<Car>()

    // Credit limits for the logic check in Step 3
    const val MAX_CREDIT_PER_CAR = 400
    const val MAX_TOTAL_CREDIT = 500

    init {
        loadCars()
    }

    private fun loadCars() {
        // I have added 5 cars to start. Please copy/paste the lines
        // until you reach 15 as per your project rubric!
        cars.add(Car(1, "Toyota", "Supra", 2023, 4.5f, 150, imageResId = android.R.drawable.ic_menu_gallery))
        cars.add(Car(2, "Nissan", "GT-R", 2022, 4.9f, 200, imageResId = android.R.drawable.ic_menu_gallery))
        cars.add(Car(3, "Ford", "F-150", 2021, 4.2f, 80, imageResId = android.R.drawable.ic_menu_gallery))
        cars.add(Car(4, "Tesla", "Model S", 2024, 4.8f, 120, imageResId = android.R.drawable.ic_menu_gallery))
        cars.add(Car(5, "Honda", "Civic", 2020, 3.5f, 45, imageResId = android.R.drawable.ic_menu_gallery))

        // Add 10 more here following the same pattern...
    }

    // Helper functions for your TabLayout filters
    fun getFavoriteCars() = cars.filter { it.isFavorite }
    fun getRentedCars() = cars.filter { it.isRented }
}