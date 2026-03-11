package au.edu.swin.cos30017.rentacarintent

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.PopupMenu
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import au.edu.swin.cos30017.rentacarintent.databinding.ActivityMainBinding
import com.google.android.material.tabs.TabLayout

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var currentIndex = 0
    private var allCars = mutableListOf<Car>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        updateModeIcon()
        setupSearchLogic()
        setupClickListeners()
    }

    /**
     * This refreshes the UI every time the user comes back from the Detail Screen
     */
    override fun onResume() {
        super.onResume()
        refreshCarData()
        binding.tvBalance.text = String.format("C: %d", DataManager.currentBalance)
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun refreshCarData() {
        allCars = DataManager.getAvailableCars().toMutableList()
        setupCarSwiper() // Re-bind adapter with available cars
        updateFavoriteIcon()
    }

    private fun updateModeIcon() {
        val currentMode = AppCompatDelegate.getDefaultNightMode()
        binding.btnModeToggle.setImageResource(
            if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) R.drawable.sun_theme else R.drawable.moon_theme
        )
    }

    private fun setupCarSwiper() {
        binding.vpCarSwiper.adapter = CarPagerAdapter(allCars)
        binding.vpCarSwiper.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                currentIndex = position
                updateFavoriteIcon()
            }
        })
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun setupClickListeners() {
        // Theme Toggle Logic
        binding.btnModeToggle.setOnClickListener {
            val isDarkMode = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
            if (isDarkMode) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
            // updateModeIcon() is called in onCreate/onResume,
            // but can be called here if needed for instant feedback.
        }

        // Sorting Menu Logic
        binding.btnSearchMenu.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menuInflater.inflate(R.menu.sort_menu, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.sort_rating -> allCars.sortByDescending { it.rating }
                    R.id.sort_year -> allCars.sortByDescending { it.year }
                    R.id.sort_cost -> allCars.sortBy { it.costPerDay }
                }
                binding.vpCarSwiper.adapter?.notifyDataSetChanged()
                // Reset to first item after sort to avoid index confusion
                binding.vpCarSwiper.currentItem = 0
                true
            }
            popup.show()
        }

        // Favorite Toggle Logic
        binding.btnFavToggle.setOnClickListener {
            if (allCars.isNotEmpty() && currentIndex in allCars.indices) {
                val car = allCars[currentIndex]
                car.isFavorite = !car.isFavorite
                updateFavoriteIcon()
            }
        }

        // Navigation Buttons Logic
        binding.btnNext.setOnClickListener {
            if (allCars.isNotEmpty()) {
                binding.vpCarSwiper.currentItem = (binding.vpCarSwiper.currentItem + 1) % allCars.size
            }
        }

        binding.btnPrev.setOnClickListener {
            if (allCars.isNotEmpty()) {
                val prevItem = binding.vpCarSwiper.currentItem - 1
                binding.vpCarSwiper.currentItem = if (prevItem < 0) allCars.size - 1 else prevItem
            }
        }

        // Rent Button Logic - This starts the Activity transition
        binding.btnRent.setOnClickListener {
            // Critical Safety: Check if list is empty and index is valid
            if (allCars.isNotEmpty() && currentIndex in allCars.indices) {
                val currentCar = allCars[currentIndex]
                val intent = Intent(this, DetailActivity::class.java)

                // Passing the parcelable Car object
                intent.putExtra("EXTRA_CAR", currentCar)
                startActivity(intent)
            } else {
                // Feedback if no car is selected
                android.widget.Toast.makeText(this, "No vehicle selected", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupSearchLogic() {
        binding.searchView.setOnQueryTextFocusChangeListener { _, hasFocus ->
            if (hasFocus) enterSearchMode()
        }

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                filterSearch(newText ?: "")
                return true
            }
        })

        binding.searchTabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                if (tab?.position == 1) {
                    val favs = DataManager.getFavoriteCars()
                    binding.rvSearchContent.adapter = SearchResultAdapter(favs)
                } else {
                    showRecommendations()
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        binding.btnSearchBack.setOnClickListener { exitSearchMode() }
    }

    private fun enterSearchMode() {
        binding.tvBalance.visibility = View.GONE
        binding.btnSearchBack.visibility = View.VISIBLE
        binding.btnModeToggle.visibility = View.GONE
        binding.btnSearchMenu.visibility = View.VISIBLE
        binding.btnNext.visibility = View.GONE
        binding.btnPrev.visibility = View.GONE
        binding.vpCarSwiper.visibility = View.GONE
        binding.conveyorBelt.visibility = View.GONE
        binding.searchOverlay.visibility = View.VISIBLE
        binding.searchTabs.getTabAt(0)?.select()
        showRecommendations()
    }

    private fun exitSearchMode() {
        binding.searchView.clearFocus()
        binding.tvBalance.visibility = View.VISIBLE
        binding.btnSearchBack.visibility = View.GONE
        binding.btnModeToggle.visibility = View.VISIBLE
        binding.btnSearchMenu.visibility = View.GONE
        binding.btnNext.visibility = View.VISIBLE
        binding.btnPrev.visibility = View.VISIBLE
        binding.vpCarSwiper.visibility = View.VISIBLE
        binding.conveyorBelt.visibility = View.VISIBLE
        binding.searchOverlay.visibility = View.GONE
    }

    private fun showRecommendations() {
        val randomThree = allCars.shuffled().take(3)
        binding.rvSearchContent.layoutManager = GridLayoutManager(this, 2)
        binding.rvSearchContent.adapter = SearchResultAdapter(randomThree)
    }

    private fun filterSearch(query: String) {
        if (query.isEmpty()) {
            showRecommendations()
            return
        }
        val filtered = allCars.filter {
            it.name.contains(query, ignoreCase = true) || it.model.contains(query, ignoreCase = true)
        }
        binding.rvSearchContent.adapter = SearchResultAdapter(filtered)
    }

    private fun updateFavoriteIcon() {
        if (allCars.isNotEmpty() && currentIndex < allCars.size) {
            val car = allCars[currentIndex]
            binding.btnFavToggle.setImageResource(
                if (car.isFavorite) android.R.drawable.btn_star_big_on else android.R.drawable.btn_star_big_off
            )
        }
    }

    // --- ADAPTERS ---
    inner class CarPagerAdapter(private val cars: List<Car>) : RecyclerView.Adapter<CarPagerAdapter.CarViewHolder>() {
        inner class CarViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val vpInner: ViewPager2 = view.findViewById(R.id.vpInnerImageLoop)
            val name: TextView = view.findViewById(R.id.tvCardCarName)
            val info: TextView = view.findViewById(R.id.tvCardCarInfo)
            val rating: TextView = view.findViewById(R.id.tvCardRating)
            private val handler = Handler(Looper.getMainLooper())
            private val loopRunnable = object : Runnable {
                override fun run() {
                    if (layoutPosition != RecyclerView.NO_POSITION && cars.isNotEmpty()) {
                        val next = (vpInner.currentItem + 1) % cars[layoutPosition].images.size
                        vpInner.setCurrentItem(next, true)
                        handler.postDelayed(this, 5000)
                    }
                }
            }
            fun startLoop() = handler.postDelayed(loopRunnable, 5000)
            fun stopLoop() = handler.removeCallbacks(loopRunnable)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            CarViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_car_card, parent, false))

        override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
            val car = cars[position]
            holder.name.text = String.format("%s %s", car.name, car.model)
            holder.info.text = String.format("%d | %d Credits", car.year, car.costPerDay)
            holder.rating.text = String.format("★ %.1f", car.rating)
            holder.vpInner.isUserInputEnabled = false
            holder.vpInner.adapter = ImageSliderAdapter(car.images)
        }
        override fun onViewAttachedToWindow(holder: CarViewHolder) { holder.startLoop() }
        override fun onViewDetachedFromWindow(holder: CarViewHolder) { holder.stopLoop() }
        override fun getItemCount() = cars.size
    }

    inner class ImageSliderAdapter(private val images: List<Int>) : RecyclerView.Adapter<ImageSliderAdapter.SliderViewHolder>() {
        inner class SliderViewHolder(view: View) : RecyclerView.ViewHolder(view) { val img: ImageView = view as ImageView }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = SliderViewHolder(ImageView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            scaleType = ImageView.ScaleType.CENTER_CROP
        })
        override fun onBindViewHolder(holder: SliderViewHolder, position: Int) { holder.img.setImageResource(images[position]) }
        override fun getItemCount() = images.size
    }

    inner class SearchResultAdapter(private val cars: List<Car>) : RecyclerView.Adapter<SearchResultAdapter.SearchViewHolder>() {
        inner class SearchViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val img: ImageView = view.findViewById(R.id.ivSearchThumb)
            val name: TextView = view.findViewById(R.id.tvSearchName)
            val rating: TextView = view.findViewById(R.id.tvSearchRating)
        }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            SearchViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_search_result, parent, false))

        override fun onBindViewHolder(holder: SearchViewHolder, position: Int) {
            val car = cars[position]
            holder.name.text = car.name
            holder.rating.text = String.format("★ %.1f", car.rating)
            holder.img.setImageResource(car.images[0])

            // Allow clicking search result to go to details
            holder.itemView.setOnClickListener {
                val intent = Intent(this@MainActivity, DetailActivity::class.java)
                intent.putExtra("EXTRA_CAR", car)
                startActivity(intent)
            }
        }
        override fun getItemCount() = cars.size
    }
}