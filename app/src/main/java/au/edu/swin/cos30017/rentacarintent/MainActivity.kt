package au.edu.swin.cos30017.rentacarintent

import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SearchView
import au.edu.swin.cos30017.rentacarintent.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var currentIndex = 0
    private var currentBalance = 500

    // We keep a local filtered list for the Search/Sort functionality
    private var displayedCars = DataManager.cars.toMutableList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initial UI State
        setInitialThemeIcon()
        updateCarDisplay()
        setupConveyorBelt()

        // 1. Navigation: Progress through cars one by one
        binding.btnNext.setOnClickListener {
            if (displayedCars.isNotEmpty()) {
                currentIndex = (currentIndex + 1) % displayedCars.size
                updateCarDisplay()
            }
        }

        binding.btnPrev.setOnClickListener {
            if (displayedCars.isNotEmpty()) {
                currentIndex = if (currentIndex > 0) currentIndex - 1 else displayedCars.size - 1
                updateCarDisplay()
            }
        }

        // 2. Dark Mode Toggle (Flipped Logic: Show destination icon)
        binding.btnModeToggle.setOnClickListener {
            val isNight = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
            if (isNight) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                binding.btnModeToggle.setImageResource(R.drawable.moon_theme)
                Toast.makeText(this, "Light Mode On", Toast.LENGTH_SHORT).show()
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                binding.btnModeToggle.setImageResource(R.drawable.sun_theme)
                Toast.makeText(this, "Dark Mode On", Toast.LENGTH_SHORT).show()
            }
        }

        // 3. Search Functionality (Official Widget)
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                filterCars(newText ?: "")
                return true
            }
        })

        // 4. Favorites Logic
        binding.btnFavToggle.setOnClickListener {
            if (displayedCars.isNotEmpty()) {
                val car = displayedCars[currentIndex]
                car.isFavorite = !car.isFavorite
                updateCarDisplay()
                setupConveyorBelt()
            }
        }

        // 5. Rent Action (Moving to BookingActivity with Parcelable)
        binding.btnRent.setOnClickListener {
            if (displayedCars.isNotEmpty()) {
                val selectedCar = displayedCars[currentIndex]
                // Intent logic will go here once BookingActivity is created:
                // val intent = Intent(this, BookingActivity::class.java)
                // intent.putExtra("EXTRA_CAR", selectedCar)
                // startActivity(intent)
                Toast.makeText(this, "Renting ${selectedCar.name}...", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setInitialThemeIcon() {
        val isNight = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
        // If it's night, show sun (to go light). If it's light, show moon (to go dark).
        binding.btnModeToggle.setImageResource(if (isNight) R.drawable.sun_theme else R.drawable.moon_theme)
    }

    private fun updateCarDisplay() {
        if (displayedCars.isEmpty()) {
            binding.tvCarName.text = "No Cars Found"
            binding.tvCarInfo.text = ""
            return
        }

        val car = displayedCars[currentIndex]
        binding.tvCarName.text = "${car.name} ${car.model}"
        binding.tvCarInfo.text = "${car.year} | ${car.costPerDay} Credits/Day"
        binding.tvBalance.text = "C: $currentBalance"

        val favIcon = if (car.isFavorite) android.R.drawable.btn_star_big_on else android.R.drawable.btn_star_big_off
        binding.btnFavToggle.setImageResource(favIcon)
    }

    private fun setupConveyorBelt() {
        binding.llConveyorItems.removeAllViews()
        for (car in DataManager.cars) {
            val tv = TextView(this)
            val favMarker = if (car.isFavorite) "❤️ " else ""
            tv.text = "$favMarker${car.name} ★${car.rating}   |   "

            // Fix for the .textSize error: Use TypedValue for SP
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            tv.setPadding(32, 16, 32, 16)
            binding.llConveyorItems.addView(tv)
        }
    }

    private fun filterCars(query: String) {
        displayedCars = if (query.isEmpty()) {
            DataManager.cars.toMutableList()
        } else {
            DataManager.cars.filter {
                it.name.contains(query, ignoreCase = true) || it.model.contains(query, ignoreCase = true)
            }.toMutableList()
        }
        currentIndex = 0 // Reset to first result
        updateCarDisplay()
    }
}