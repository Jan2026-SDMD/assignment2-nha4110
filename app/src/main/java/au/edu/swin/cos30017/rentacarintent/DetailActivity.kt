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
import com.google.android.material.tabs.TabLayoutMediator

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private var selectedDays = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get Parcelable Car object from Intent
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
        setupNavigationArrows()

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
            // Re-draw icon immediately
            binding.btnDetailTheme.setImageResource(if (newMode == AppCompatDelegate.MODE_NIGHT_YES) R.drawable.sun_theme else R.drawable.moon_theme)
        }
    }

    private fun setupFavoriteToggle(car: Car) {
        updateFavIcon(car.isFavorite)
        binding.btnDetailFav.setOnClickListener {
            car.isFavorite = !car.isFavorite
            // Sync changes back to our In-Memory DataManager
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
        // Basic Info
        binding.tvDetailName.text = getString(R.string.car_name_format, car.name, car.model)
        binding.tvDetailSpecs.text = getString(R.string.car_specs_format, car.year, car.km)
        binding.rbDetailStars.rating = car.rating
        binding.tvDetailBalance.text = getString(R.string.label_balance, DataManager.currentBalance)

        // Image ViewPager Adapter
        binding.vpDetailImages.adapter = DetailImageAdapter(car.images)

        // Attach Dot Indicators (TabLayout) to ViewPager2
        TabLayoutMediator(binding.tabIndicator, binding.vpDetailImages) { _, _ ->
            // Dots don't need text
        }.attach()

        // Logic for Available vs Rented states
        if (car.isRented) {
            binding.btnFinalRent.text = getString(R.string.btn_cancel_rental)
            binding.sliderDays.visibility = View.GONE
            binding.tvSliderLabel.visibility = View.GONE
            binding.tvDetailPrice.text = getString(R.string.status_rented)
            binding.tvDetailPrice.setTextColor(ContextCompat.getColor(this, android.R.color.tab_indicator_text))
        } else {
            binding.btnFinalRent.text = getString(R.string.btn_rent_vehicle)
            binding.sliderDays.visibility = View.VISIBLE
            binding.tvSliderLabel.visibility = View.VISIBLE
            updatePrice(car)
        }
    }

    private fun setupNavigationArrows() {
        // Previous Image Button
        binding.btnPrevImage.setOnClickListener {
            val current = binding.vpDetailImages.currentItem
            if (current > 0) {
                binding.vpDetailImages.currentItem = current - 1
            }
        }

        // Next Image Button
        binding.btnNextImage.setOnClickListener {
            val current = binding.vpDetailImages.currentItem
            val total = binding.vpDetailImages.adapter?.itemCount ?: 0
            if (current < total - 1) {
                binding.vpDetailImages.currentItem = current + 1
            }
        }
    }

    private fun updatePrice(car: Car) {
        if (car.isRented) return
        val totalCost = car.costPerDay * selectedDays
        binding.tvDetailPrice.text = getString(R.string.price_total, totalCost)

        // Requirement: Single rental check (400) and Total balance check (500)
        val canAfford = totalCost <= DataManager.currentBalance && totalCost <= DataManager.MAX_CREDIT_PER_CAR

        val priceColor = if (canAfford) {
            ContextCompat.getColor(this, R.color.price_red)
        } else {
            ContextCompat.getColor(this, android.R.color.holo_red_dark)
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
                finish() // Go back to Home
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
                // Update average rating and make car available again
                DataManager.updateCarRating(car.id, ratingBar.rating)
                DataManager.updateCarStatus(car.id, false)
                finish() // Go back to Home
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

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.img.setImageResource(images[position])
        }

        override fun getItemCount() = images.size
    }
}