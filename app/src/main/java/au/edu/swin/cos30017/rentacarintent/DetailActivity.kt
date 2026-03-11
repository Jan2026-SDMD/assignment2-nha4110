package au.edu.swin.cos30017.rentacarintent

import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import au.edu.swin.cos30017.rentacarintent.databinding.ActivityDetailBinding
import com.google.android.material.snackbar.Snackbar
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

        binding.btnDetailBack.setOnClickListener {
            // Requirement: "pressing 'Back' should be considered a cancellation"
            Toast.makeText(this, "Booking Cancelled", Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.sliderDays.addOnChangeListener { _, value, _ ->
            selectedDays = value.toInt()
            updatePrice(car)
        }

        binding.btnFinalRent.setOnClickListener {
            processRental(car)
        }
    }

    private fun setupUI(car: Car) {
        val locale = Locale.getDefault()
        binding.tvDetailName.text = String.format(locale, "%s %s", car.name, car.model)
        binding.tvDetailSpecs.text = String.format(locale, "Year: %d | KM: %d", car.year, car.km)
        binding.rbDetailStars.rating = car.rating
        binding.tvDetailBalance.text = String.format(locale, "C: %d", DataManager.currentBalance)

        binding.vpDetailImages.adapter = DetailImageAdapter(car.images)
        updatePrice(car)
    }

    private fun updatePrice(car: Car) {
        val totalCost = car.costPerDay * selectedDays
        val locale = Locale.getDefault()

        binding.tvDetailPrice.text = String.format(locale, "Total: %d Credits", totalCost)

        // Requirement Check: "each car rental should not exceed 400 credits"
        if (totalCost > DataManager.MAX_CREDIT_PER_CAR) {
            binding.tvDetailPrice.setTextColor(android.graphics.Color.RED)
            binding.tvDetailPrice.text = String.format(locale, "Limit Exceeded (Max 400): %d", totalCost)
            binding.btnFinalRent.isEnabled = false
        } else if (totalCost > DataManager.currentBalance) {
            binding.tvDetailPrice.setTextColor(android.graphics.Color.RED)
            binding.tvDetailPrice.text = String.format(locale, "Insufficient Balance: %d", totalCost)
            binding.btnFinalRent.isEnabled = false
        } else {
            binding.tvDetailPrice.setTextColor(android.graphics.Color.BLACK)
            binding.btnFinalRent.isEnabled = true
        }
    }

    private fun processRental(car: Car) {
        val totalCost = car.costPerDay * selectedDays

        // Final enforcement of Rule: Combined Total Check
        if (totalCost <= DataManager.currentBalance && totalCost <= DataManager.MAX_CREDIT_PER_CAR) {
            DataManager.currentBalance -= totalCost
            car.isRented = true

            // Requirement: Toast denoting booking success
            Toast.makeText(this, "Rented ${car.name} for $selectedDays days", Toast.LENGTH_LONG).show()
            finish()
        } else {
            // Requirement: Snackbar for errors
            Snackbar.make(binding.root, "Error: Check limits and balance", Snackbar.LENGTH_LONG).show()
        }
    }

    inner class DetailImageAdapter(private val images: List<Int>) :
        RecyclerView.Adapter<DetailImageAdapter.ViewHolder>() {
        inner class ViewHolder(val img: ImageView) : RecyclerView.ViewHolder(img)
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = ImageView(parent.context).apply {
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
            return ViewHolder(view)
        }
        override fun onBindViewHolder(holder: ViewHolder, position: Int) { holder.img.setImageResource(images[position]) }
        override fun getItemCount() = images.size
    }
}