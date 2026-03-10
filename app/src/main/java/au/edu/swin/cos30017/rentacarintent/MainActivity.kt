package au.edu.swin.cos30017.rentacarintent

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.transition.TransitionManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import au.edu.swin.cos30017.rentacarintent.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var currentIndex = 0
    private var displayedCars = DataManager.cars.toMutableList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupCarSwiper()
        setupSearchLogic()

        binding.btnNext.setOnClickListener { binding.vpCarSwiper.currentItem += 1 }
        binding.btnPrev.setOnClickListener { binding.vpCarSwiper.currentItem -= 1 }
    }

    private fun setupCarSwiper() {
        binding.vpCarSwiper.adapter = CarPagerAdapter(displayedCars)
        binding.vpCarSwiper.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                currentIndex = position
                updateFavoriteIcon()
            }
        })
    }

    private fun setupSearchLogic() {
        // Trigger Shopee-style expansion when clicking search
        binding.searchView.setOnQueryTextFocusChangeListener { _, hasFocus ->
            TransitionManager.beginDelayedTransition(binding.mainRoot)
            if (hasFocus) {
                // Hide components
                binding.tvBalance.visibility = View.GONE
                binding.btnModeToggle.visibility = View.GONE
                // Show Back Button
                binding.btnSearchBack.visibility = View.VISIBLE
                // Show Overlay
                binding.searchOverlay.visibility = View.VISIBLE
            }
        }

        // Back button to exit search
        binding.btnSearchBack.setOnClickListener {
            TransitionManager.beginDelayedTransition(binding.mainRoot)
            binding.searchView.clearFocus()
            binding.tvBalance.visibility = View.VISIBLE
            binding.btnModeToggle.visibility = View.VISIBLE
            binding.btnSearchBack.visibility = View.GONE
            binding.searchOverlay.visibility = View.GONE
        }
    }

    private fun updateFavoriteIcon() {
        val car = displayedCars[currentIndex]
        binding.btnFavToggle.setImageResource(
            if (car.isFavorite) android.R.drawable.btn_star_big_on else android.R.drawable.btn_star_big_off
        )
    }

    // --- OPTIMIZED ADAPTER ---
    inner class CarPagerAdapter(private val cars: List<Car>) : RecyclerView.Adapter<CarPagerAdapter.CarViewHolder>() {

        inner class CarViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val vpInner: ViewPager2 = view.findViewById(R.id.vpInnerImageLoop)
            val name: TextView = view.findViewById(R.id.tvCardCarName)
            val info: TextView = view.findViewById(R.id.tvCardCarInfo)

            private val handler = Handler(Looper.getMainLooper())
            private val loopRunnable = object : Runnable {
                override fun run() {
                    val next = (vpInner.currentItem + 1) % 3
                    vpInner.setCurrentItem(next, true)
                    handler.postDelayed(this, 5000)
                }
            }

            fun startLoop() = handler.postDelayed(loopRunnable, 5000)
            fun stopLoop() = handler.removeCallbacks(loopRunnable)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            CarViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_car_card, parent, false))

        override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
            val car = cars[position]
            holder.name.text = "${car.name} ${car.model}"
            holder.info.text = "${car.year} | ${car.costPerDay} Credits"
            holder.vpInner.isUserInputEnabled = false
            holder.vpInner.adapter = ImageSliderAdapter(car.images)
        }

        // Only loop the card currently visible on screen
        override fun onViewAttachedToWindow(holder: CarViewHolder) { holder.startLoop() }
        override fun onViewDetachedFromWindow(holder: CarViewHolder) { holder.stopLoop() }

        override fun getItemCount() = cars.size
    }

    inner class ImageSliderAdapter(private val images: List<Int>) : RecyclerView.Adapter<ImageSliderAdapter.SliderViewHolder>() {
        inner class SliderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val img: ImageView = view as ImageView
        }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = SliderViewHolder(
            ImageView(parent.context).apply {
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
        )
        override fun onBindViewHolder(holder: SliderViewHolder, position: Int) { holder.img.setImageResource(images[position]) }
        override fun getItemCount() = images.size
    }
}