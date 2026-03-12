package au.edu.swin.cos30017.rentacarintent

import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import au.edu.swin.cos30017.rentacarintent.databinding.ActivityDetailBinding
import java.util.Locale

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private var selectedDays = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val car = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("EXTRA_CAR", Car::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("EXTRA_CAR")
        }

        if (car == null) {
            finish()
            return
        }

        setupUI(car)
        setupThemeToggle()
        setupFavoriteToggle(car)

        binding.btnDetailBack.setOnClickListener { finish() }

        binding.sliderDays.addOnChangeListener { _, value, _ ->
            selectedDays = value.toInt()
            updatePrice(car)
        }

        binding.btnFinalRent.setOnClickListener {
            if (car.isRented) showCancelConfirmation(car) else showRentConfirmation(car)
        }
    }

    private fun setupThemeToggle() {
        val isDarkMode = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
        binding.btnDetailTheme.setImageResource(if (isDarkMode) R.drawable.sun_theme else R.drawable.moon_theme)

        binding.btnDetailTheme.setOnClickListener {
            val newMode = if (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES) {
                AppCompatDelegate.MODE_NIGHT_NO
            } else {
                AppCompatDelegate.MODE_NIGHT_YES
            }
            AppCompatDelegate.setDefaultNightMode(newMode)
        }
    }

    private fun setupFavoriteToggle(car: Car) {
        updateFavIcon(car.isFavorite)
        binding.btnDetailFav.setOnClickListener {
            car.isFavorite = !car.isFavorite
            // Sync with DataManager
            DataManager.cars.find { it.id == car.id }?.isFavorite = car.isFavorite
            updateFavIcon(car.isFavorite)
        }
    }

    private fun updateFavIcon(isFav: Boolean) {
        binding.btnDetailFav.setImageResource(
            if (isFav) android.R.drawable.btn_star_big_on else android.R.drawable.btn_star_big_off
        )
    }

    private fun setupUI(car: Car) {
        // Use the string resources we defined earlier
        binding.tvDetailName.text = getString(R.string.car_name_format, car.name, car.model)
        binding.tvDetailSpecs.text = getString(R.string.car_specs_format, car.year, car.km)
        binding.rbDetailStars.rating = car.rating
        binding.tvDetailBalance.text = getString(R.string.label_balance, DataManager.currentBalance)

        binding.vpDetailImages.adapter = DetailImageAdapter(car.images)

        if (car.isRented) {
            binding.btnFinalRent.text = getString(R.string.btn_cancel_rental)
            binding.sliderDays.visibility = View.GONE
            binding.tvSliderLabel.visibility = View.GONE
            binding.tvDetailPrice.text = getString(R.string.status_rented)
            // Keep status text white/black based on theme
            binding.tvDetailPrice.setTextColor(ContextCompat.getColor(this, android.R.color.tab_indicator_text))
        } else {
            binding.btnFinalRent.text = getString(R.string.btn_rent_vehicle)
            binding.sliderDays.visibility = View.VISIBLE
            binding.tvSliderLabel.visibility = View.VISIBLE
            updatePrice(car)
        }
    }

    private fun updatePrice(car: Car) {
        if (car.isRented) return
        val totalCost = car.costPerDay * selectedDays
        binding.tvDetailPrice.text = getString(R.string.price_total, totalCost)

        val canAfford = totalCost <= DataManager.currentBalance && totalCost <= DataManager.MAX_CREDIT_PER_CAR

        // FIXED: Using ContextCompat and R.color instead of hardcoded Graphics colors
        val priceColor = if (canAfford) {
            ContextCompat.getColor(this, R.color.price_red) // Always red for pricing
        } else {
            ContextCompat.getColor(this, android.R.color.holo_red_dark) // Darker red for "Error/Too Expensive"
        }

        binding.tvDetailPrice.setTextColor(priceColor)
        binding.btnFinalRent.isEnabled = canAfford
    }

    private fun showRentConfirmation(car: Car) {
        val totalCost = car.costPerDay * selectedDays
        val dialogView = layoutInflater.inflate(R.layout.dialog_confirm_action, null)

        dialogView.findViewById<TextView>(R.id.tvDialogTitle).text = getString(R.string.dialog_confirm_title)
        dialogView.findViewById<TextView>(R.id.tvDialogMessage).text =
            getString(R.string.dialog_rent_msg, car.name, selectedDays, totalCost)

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton(R.string.dialog_confirm) { _, _ ->
                DataManager.currentBalance -= totalCost
                DataManager.updateCarStatus(car.id, true)
                finish()
            }
            .setNegativeButton(R.string.dialog_back, null)
            .show()
    }

    private fun showCancelConfirmation(car: Car) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_confirm_action, null)
        val ratingBar = dialogView.findViewById<RatingBar>(R.id.dialogRatingBar)
        ratingBar.visibility = View.VISIBLE

        dialogView.findViewById<TextView>(R.id.tvDialogTitle).text = getString(R.string.dialog_cancel_title)
        dialogView.findViewById<TextView>(R.id.tvDialogMessage).text = getString(R.string.dialog_rate_msg)

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton(R.string.dialog_ok) { _, _ ->
                DataManager.updateCarRating(car.id, ratingBar.rating)
                DataManager.updateCarStatus(car.id, false)
                finish()
            }
            .setNegativeButton(R.string.dialog_back, null)
            .show()
    }

    inner class DetailImageAdapter(private val images: List<Int>) :
        RecyclerView.Adapter<DetailImageAdapter.ViewHolder>() {
        inner class ViewHolder(val img: ImageView) : RecyclerView.ViewHolder(img)
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(ImageView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            scaleType = ImageView.ScaleType.CENTER_CROP
        })
        override fun onBindViewHolder(holder: ViewHolder, position: Int) { holder.img.setImageResource(images[position]) }
        override fun getItemCount() = images.size
    }
}