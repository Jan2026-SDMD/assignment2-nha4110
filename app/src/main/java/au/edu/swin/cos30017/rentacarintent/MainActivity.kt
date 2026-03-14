package au.edu.swin.cos30017.rentacarintent

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SearchView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import au.edu.swin.cos30017.rentacarintent.databinding.ActivityMainBinding
import com.google.android.material.tabs.TabLayout
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var currentIndex = 0
    private var allCars = mutableListOf<Car>()
    private var isShowingRented = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupHomeTabs()
        updateModeIcon()
        setupSearchLogic()
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        refreshCarData()
        // Fixed: Use String Resource with placeholder for balance
        binding.tvBalance.text = getString(R.string.balance_format, DataManager.currentBalance)
    }

    private fun setupHomeTabs() {
        binding.homeTabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                isShowingRented = tab?.position == 1
                refreshCarData()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun refreshCarData() {
        allCars = if (isShowingRented) {
            DataManager.getRentedCars().toMutableList()
        } else {
            DataManager.getAvailableCars().toMutableList()
        }

        // Fixed: Use String Resources for button text
        binding.btnRent.text = if (isShowingRented) getString(R.string.view_cancel) else getString(R.string.rent_vehicle)

        setupCarSwiper()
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

        if (currentIndex < allCars.size) {
            binding.vpCarSwiper.setCurrentItem(currentIndex, false)
        } else {
            currentIndex = 0
            binding.vpCarSwiper.setCurrentItem(0, false)
        }

        binding.vpCarSwiper.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                currentIndex = position
                updateFavoriteIcon()
            }
        })
    }

    private fun setupClickListeners() {
        binding.btnModeToggle.setOnClickListener {
            val isDarkMode = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
            AppCompatDelegate.setDefaultNightMode(
                if (isDarkMode) AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES
            )
        }

        binding.btnSearchMenu.setOnClickListener {
            showSortDialog()
        }

        binding.btnFavToggle.setOnClickListener {
            if (allCars.isNotEmpty() && currentIndex in allCars.indices) {
                val car = allCars[currentIndex]
                car.isFavorite = !car.isFavorite
                updateFavoriteIcon()
            }
        }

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

        binding.btnRent.setOnClickListener {
            if (allCars.isNotEmpty() && currentIndex in allCars.indices) {
                val currentCar = allCars[currentIndex]
                val intent = Intent(this, DetailActivity::class.java)
                intent.putExtra("EXTRA_CAR", currentCar)
                startActivity(intent)
            } else {
                val msg = if (isShowingRented) getString(R.string.no_rentals) else getString(R.string.no_selection)
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun showSortDialog() {
        val dialogView = layoutInflater.inflate(R.layout.layout_sort_filter, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        val rgSort = dialogView.findViewById<RadioGroup>(R.id.rgSortOptions)
        val btnApply = dialogView.findViewById<Button>(R.id.btnApplySort)
        val btnReset = dialogView.findViewById<Button>(R.id.btnResetSort)

        btnApply.setOnClickListener {
            when (rgSort.checkedRadioButtonId) {
                R.id.rbRating -> allCars.sortByDescending { it.rating }
                R.id.rbYear   -> allCars.sortByDescending { it.year }
                R.id.rbCost   -> allCars.sortBy { it.costPerDay }
                else -> return@setOnClickListener
            }

            val currentSearchList = (binding.rvSearchContent.adapter as? SearchResultAdapter)?.getCurrentList()?.toMutableList()
            currentSearchList?.let { list ->
                when (rgSort.checkedRadioButtonId) {
                    R.id.rbRating -> list.sortByDescending { it.rating }
                    R.id.rbYear   -> list.sortByDescending { it.year }
                    R.id.rbCost   -> list.sortBy { it.costPerDay }
                }
                binding.rvSearchContent.adapter = SearchResultAdapter(list)
            }

            binding.vpCarSwiper.adapter?.notifyDataSetChanged()
            binding.vpCarSwiper.currentItem = 0

            dialog.dismiss()
            Toast.makeText(this, getString(R.string.sorted_msg), Toast.LENGTH_SHORT).show()
        }

        btnReset.setOnClickListener {
            refreshCarData()
            if (binding.searchOverlay.isVisible) {
                showRecommendations()
            }
            dialog.dismiss()
        }

        dialog.show()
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
                    // Fixed Typo: favorites
                    val favorites = DataManager.getFavoriteCars()
                    binding.rvSearchContent.adapter = SearchResultAdapter(favorites)
                } else {
                    showRecommendations()
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        binding.btnSearchBack.setOnClickListener { exitSearchMode() }
    }

    private fun showRecommendations() {
        val allAvailable = DataManager.getAvailableCars()
        binding.rvSearchContent.layoutManager = GridLayoutManager(this, 2)
        binding.rvSearchContent.adapter = SearchResultAdapter(allAvailable)
    }

    private fun filterSearch(query: String) {
        val filtered = if (query.isEmpty()) {
            DataManager.getAvailableCars()
        } else {
            DataManager.cars.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.model.contains(query, ignoreCase = true)
            }
        }
        binding.rvSearchContent.adapter = SearchResultAdapter(filtered)
    }

    private fun enterSearchMode() {
        // Fixed: Using KTX .isVisible
        binding.tvBalance.isVisible = false
        binding.btnSearchBack.isVisible = true
        binding.btnModeToggle.isVisible = false
        binding.btnSearchMenu.isVisible = true
        binding.btnNext.isVisible = false
        binding.btnPrev.isVisible = false
        binding.vpCarSwiper.isVisible = false
        binding.conveyorBelt.isVisible = false
        binding.homeTabs.isVisible = false
        binding.searchOverlay.isVisible = true
        binding.searchTabs.getTabAt(0)?.select()
        showRecommendations()
    }

    private fun exitSearchMode() {
        binding.searchView.clearFocus()
        binding.tvBalance.isVisible = true
        binding.btnSearchBack.isVisible = false
        binding.btnModeToggle.isVisible = true
        binding.btnSearchMenu.isVisible = false
        binding.btnNext.isVisible = true
        binding.btnPrev.isVisible = true
        binding.vpCarSwiper.isVisible = true
        binding.conveyorBelt.isVisible = true
        binding.homeTabs.isVisible = true
        binding.searchOverlay.isVisible = false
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
                    // Using the legacy 'adapterPosition' which works on older library versions
                    val pos = this@CarViewHolder.adapterPosition

                    if (pos != RecyclerView.NO_POSITION && pos < cars.size) {
                        val images = cars[pos].images
                        if (images.isNotEmpty()) {
                            val next = (vpInner.currentItem + 1) % images.size
                            vpInner.setCurrentItem(next, true)
                            handler.postDelayed(this, 5000)
                        }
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
            // Fixed: Locale and placeholders
            holder.name.text = String.format(Locale.getDefault(), "%s %s", car.name, car.model)
            holder.info.text = String.format(Locale.getDefault(), "%d | %d Credits/Day", car.year, car.costPerDay)
            holder.rating.text = String.format(Locale.getDefault(), "★ %.1f", car.rating)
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

        fun getCurrentList(): List<Car> = cars

        inner class SearchViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val img: ImageView = view.findViewById(R.id.ivSearchThumb)
            val name: TextView = view.findViewById(R.id.tvSearchName)
            val rating: TextView = view.findViewById(R.id.tvSearchRating)
            val year: TextView = view.findViewById(R.id.tvSearchYear)
            val price: TextView = view.findViewById(R.id.tvSearchPrice)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_search_result, parent, false)
            return SearchViewHolder(view)
        }

        override fun onBindViewHolder(holder: SearchViewHolder, position: Int) {
            val car = cars[position]
            holder.name.text = car.name
            holder.rating.text = String.format(Locale.getDefault(), "★ %.1f", car.rating)
            holder.year.text = String.format(Locale.getDefault(), "Model: %d", car.year)
            holder.price.text = String.format(Locale.getDefault(), "%d Credits", car.costPerDay)

            if (car.images.isNotEmpty()) {
                holder.img.setImageResource(car.images[0])
            }

            holder.itemView.setOnClickListener {
                val intent = Intent(this@MainActivity, DetailActivity::class.java)
                intent.putExtra("EXTRA_CAR", car)
                startActivity(intent)
            }
        }

        override fun getItemCount() = cars.size
    }
}