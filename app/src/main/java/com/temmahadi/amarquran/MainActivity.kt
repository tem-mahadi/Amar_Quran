package com.temmahadi.amarquran

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.temmahadi.amarquran.data.local.QuranDatabase
import com.temmahadi.amarquran.data.model.Resource
import com.temmahadi.amarquran.data.model.Surah
import com.temmahadi.amarquran.data.remote.RetrofitClient
import com.temmahadi.amarquran.data.repository.QuranRepository
import com.temmahadi.amarquran.databinding.ActivityMainBinding
import com.temmahadi.amarquran.ui.MoodAyahActivity
import com.temmahadi.amarquran.ui.SurahDetailActivity
import com.temmahadi.amarquran.ui.adapter.SurahAdapter
import com.temmahadi.amarquran.ui.viewmodel.SurahListViewModel

/** Main Activity - Displays list of all 114 Surahs Entry point of the application */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Initialize ViewModel with factory
    private val viewModel: SurahListViewModel by viewModels {
        val database = QuranDatabase.getInstance(applicationContext)
        val repository = QuranRepository(RetrofitClient.quranApiService, database.surahDao())
        SurahListViewModel.Factory(repository)
    }

    private lateinit var surahAdapter: SurahAdapter
    private var allSurahs: List<Surah> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupSwipeRefresh()
        setupRetryButton()
        setupSearch()
        observeViewModel()
    }

    /** Setup toolbar */
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        // About button click listener
        binding.btnAbout.setOnClickListener { showAboutDialog() }

        // Unsubscribe button click listener
        binding.btnUnsubscribe.setOnClickListener { showUnsubscribeDialog() }

        // Notification settings button click listener
        binding.btnNotification.setOnClickListener { showNotificationSettingsDialog() }

        // Mood-Based Ayah button click listener
        binding.btnMoodAyah.setOnClickListener { openMoodAyahFinder() }
    }

    /** Open Mood-Based Ayah Finder */
    private fun openMoodAyahFinder() {
        val intent = Intent(this, MoodAyahActivity::class.java)
        startActivity(intent)
    }

    /** Show Notification Settings Dialog */
    private fun showNotificationSettingsDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_notification_settings, null)

        val dialog =
                AlertDialog.Builder(this, R.style.RoundedDialogTheme).setView(dialogView).create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Get views
        val switchNotification =
                dialogView.findViewById<com.google.android.material.switchmaterial.SwitchMaterial>(
                        R.id.switchNotification
                )
        val layoutTimePicker =
                dialogView.findViewById<android.widget.LinearLayout>(R.id.layoutTimePicker)
        val tvNotificationTime =
                dialogView.findViewById<android.widget.TextView>(R.id.tvNotificationTime)
        val tvPreviewAyah = dialogView.findViewById<android.widget.TextView>(R.id.tvPreviewAyah)
        val tvPreviewTranslation =
                dialogView.findViewById<android.widget.TextView>(R.id.tvPreviewTranslation)
        val btnClose =
                dialogView.findViewById<com.google.android.material.button.MaterialButton>(
                        R.id.btnClose
                )

        // Set current values
        val isEnabled =
                com.temmahadi.amarquran.notification.DailyAyahNotificationWorker
                        .isNotificationEnabled(this)
        switchNotification.isChecked = isEnabled
        layoutTimePicker.alpha = if (isEnabled) 1f else 0.5f

        // Get current notification time
        val prefs = getSharedPreferences("NotificationPrefs", MODE_PRIVATE)
        val hour = prefs.getInt("notification_hour", 6)
        val minute = prefs.getInt("notification_minute", 0)
        tvNotificationTime.text = formatTime(hour, minute)

        // Load daily ayah preview
        val dailyAyah = com.temmahadi.amarquran.widget.DailyAyahManager.getDailyAyah(this)
        tvPreviewAyah.text = dailyAyah.arabicText
        tvPreviewTranslation.text = dailyAyah.banglaTranslation

        // Switch listener
        switchNotification.setOnCheckedChangeListener { _, isChecked ->
            com.temmahadi.amarquran.notification.DailyAyahNotificationWorker.setNotificationEnabled(
                    this,
                    isChecked
            )
            layoutTimePicker.alpha = if (isChecked) 1f else 0.5f

            val message =
                    if (isChecked) getString(R.string.notification_enabled)
                    else getString(R.string.notification_disabled)
            com.google.android.material.snackbar.Snackbar.make(
                            binding.coordinatorLayout,
                            message,
                            com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
                    )
                    .show()
        }

        // Time picker click
        layoutTimePicker.setOnClickListener {
            if (!switchNotification.isChecked) return@setOnClickListener

            val timePicker =
                    android.app.TimePickerDialog(
                            this,
                            { _, selectedHour, selectedMinute ->
                                tvNotificationTime.text = formatTime(selectedHour, selectedMinute)
                                com.temmahadi.amarquran.notification.DailyAyahNotificationWorker
                                        .setNotificationTime(this, selectedHour, selectedMinute)
                            },
                            hour,
                            minute,
                            false
                    )
            timePicker.show()
        }

        // Close button
        btnClose.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }

    /** Format time for display in Bangla */
    private fun formatTime(hour: Int, minute: Int): String {
        val period =
                if (hour < 12) "সকাল"
                else if (hour < 17) "বিকাল" else if (hour < 20) "সন্ধ্যা" else "রাত"
        val displayHour = if (hour > 12) hour - 12 else if (hour == 0) 12 else hour
        val banglaDigits = arrayOf("০", "১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯")

        val hourStr = displayHour.toString().map { banglaDigits[it.digitToInt()] }.joinToString("")
        val minuteStr =
                minute.toString()
                        .padStart(2, '0')
                        .map { banglaDigits[it.digitToInt()] }
                        .joinToString("")

        return "$period $hourStr:$minuteStr"
    }

    /** Show Unsubscribe confirmation dialog */
    private fun showUnsubscribeDialog() {
        // Check if user is subscribed first
        if (!com.temmahadi.amarquran.BdApps_Backend.SubscriptionManager.isSubscribed(this)) {
            com.google.android.material.snackbar.Snackbar.make(
                            binding.coordinatorLayout,
                            getString(R.string.not_subscribed),
                            com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
                    )
                    .show()
            return
        }

        // Use custom dialog layout
        val dialogView = layoutInflater.inflate(R.layout.dialog_unsubscribe, null)

        val dialog =
                AlertDialog.Builder(this, R.style.RoundedDialogTheme).setView(dialogView).create()

        // Make the dialog background transparent for rounded corners
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Setup button click listeners
        dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCancel)
                .setOnClickListener { dialog.dismiss() }

        dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnConfirm)
                .setOnClickListener {
                    dialog.dismiss()
                    performUnsubscribe()
                }

        dialog.show()
    }

    /** Perform the unsubscribe API call */
    private fun performUnsubscribe() {
        val userMobile =
                com.temmahadi.amarquran.BdApps_Backend.SubscriptionManager.getUserMobile(this)

        if (userMobile.isNullOrEmpty()) {
            com.google.android.material.snackbar.Snackbar.make(
                            binding.coordinatorLayout,
                            getString(R.string.unsubscribe_failed),
                            com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
                    )
                    .show()
            return
        }

        // Show loading
        val loadingSnackbar =
                com.google.android.material.snackbar.Snackbar.make(
                        binding.coordinatorLayout,
                        getString(R.string.unsubscribing),
                        com.google.android.material.snackbar.Snackbar.LENGTH_INDEFINITE
                )
        loadingSnackbar.show()

        // Format mobile number for BDApps API (requires 88 country code prefix)
        val formattedMobile =
                when {
                    userMobile.startsWith("88") -> userMobile
                    userMobile.startsWith("0") -> "88$userMobile"
                    else -> "880$userMobile"
                }

        // Create unsubscribe request with properly formatted number
        val request = com.temmahadi.amarquran.BdApps_Backend.UnsubscribeRequest(formattedMobile)

        // Get API service
        val apiService =
                com.temmahadi.amarquran.BdApps_Backend.RetrofitClient.getRetrofitInstance()
                        .create(com.temmahadi.amarquran.BdApps_Backend.ApiService::class.java)

        // Make API call
        apiService
                .unsubscribeUser(request)
                .enqueue(
                        object :
                                retrofit2.Callback<
                                        com.temmahadi.amarquran.BdApps_Backend.UnsubscribeResponse> {
                            override fun onResponse(
                                    call:
                                            retrofit2.Call<
                                                    com.temmahadi.amarquran.BdApps_Backend.UnsubscribeResponse>,
                                    response:
                                            retrofit2.Response<
                                                    com.temmahadi.amarquran.BdApps_Backend.UnsubscribeResponse>
                            ) {
                                loadingSnackbar.dismiss()

                                if (response.isSuccessful && response.body() != null) {
                                    val unsubscribeResponse = response.body()!!

                                    // Check if unsubscribe was successful (S1000 status code)
                                    if (unsubscribeResponse.statusCode == "S1000") {
                                        // Clear subscription data
                                        com.temmahadi.amarquran.BdApps_Backend.SubscriptionManager
                                                .clearSubscriptionData(this@MainActivity)

                                        android.widget.Toast.makeText(
                                                        this@MainActivity,
                                                        getString(R.string.unsubscribe_success),
                                                        android.widget.Toast.LENGTH_LONG
                                                )
                                                .show()

                                        // Navigate to subscription screen
                                        val intent =
                                                Intent(
                                                        this@MainActivity,
                                                        com.temmahadi.amarquran.BdApps_Backend
                                                                        .MobileNumberActivity::class
                                                                .java
                                                )
                                        intent.flags =
                                                Intent.FLAG_ACTIVITY_NEW_TASK or
                                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        startActivity(intent)
                                        finish()
                                    } else {
                                        // Show error message from server
                                        val errorMessage =
                                                unsubscribeResponse.statusDetail
                                                        ?: getString(R.string.unsubscribe_failed)
                                        com.google.android.material.snackbar.Snackbar.make(
                                                        binding.coordinatorLayout,
                                                        errorMessage,
                                                        com.google.android.material.snackbar
                                                                .Snackbar.LENGTH_LONG
                                                )
                                                .show()
                                    }
                                } else {
                                    com.google.android.material.snackbar.Snackbar.make(
                                                    binding.coordinatorLayout,
                                                    getString(R.string.unsubscribe_failed),
                                                    com.google.android.material.snackbar.Snackbar
                                                            .LENGTH_SHORT
                                            )
                                            .show()
                                }
                            }

                            override fun onFailure(
                                    call:
                                            retrofit2.Call<
                                                    com.temmahadi.amarquran.BdApps_Backend.UnsubscribeResponse>,
                                    t: Throwable
                            ) {
                                loadingSnackbar.dismiss()
                                com.google.android.material.snackbar.Snackbar.make(
                                                binding.coordinatorLayout,
                                                getString(R.string.unsubscribe_failed),
                                                com.google.android.material.snackbar.Snackbar
                                                        .LENGTH_SHORT
                                        )
                                        .show()
                            }
                        }
                )
    }

    /** Show About Dialog with developer credit */
    private fun showAboutDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_about, null)

        val dialog =
                AlertDialog.Builder(this, R.style.RoundedDialogTheme).setView(dialogView).create()

        // Make the dialog background transparent for rounded corners
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Dismiss on outside click
        dialog.setCanceledOnTouchOutside(true)

        dialog.show()
    }

    /** Setup RecyclerView with adapter */
    private fun setupRecyclerView() {
        surahAdapter = SurahAdapter { surah -> onSurahClick(surah) }

        binding.rvSurahList.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = surahAdapter
            setHasFixedSize(true)

            // Optimize for performance on low-end devices
            setItemViewCacheSize(20)
        }
    }

    /** Setup pull-to-refresh */
    private fun setupSwipeRefresh() {
        binding.swipeRefresh.apply {
            setColorSchemeResources(R.color.primary, R.color.accent, R.color.primary_dark)
            setOnRefreshListener {
                surahAdapter.resetAnimations()
                viewModel.refreshSurahs()
            }
        }
    }

    /** Setup retry button for error state */
    private fun setupRetryButton() {
        binding.btnRetry.setOnClickListener { viewModel.loadSurahs() }
    }

    /** Setup search functionality */
    private fun setupSearch() {
        // Text change listener for real-time search
        binding.etSearch.addTextChangedListener(
                object : TextWatcher {
                    override fun beforeTextChanged(
                            s: CharSequence?,
                            start: Int,
                            count: Int,
                            after: Int
                    ) {}

                    override fun onTextChanged(
                            s: CharSequence?,
                            start: Int,
                            before: Int,
                            count: Int
                    ) {
                        val query = s?.toString()?.trim() ?: ""
                        filterSurahs(query)
                        binding.ivClearSearch.isVisible = query.isNotEmpty()
                    }

                    override fun afterTextChanged(s: Editable?) {}
                }
        )

        // Handle keyboard search action
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                // Hide keyboard
                val imm =
                        getSystemService(INPUT_METHOD_SERVICE) as
                                android.view.inputmethod.InputMethodManager
                imm.hideSoftInputFromWindow(binding.etSearch.windowToken, 0)
                true
            } else {
                false
            }
        }

        // Clear search button
        binding.ivClearSearch.setOnClickListener {
            binding.etSearch.setText("")
            binding.etSearch.clearFocus()
            // Hide keyboard
            val imm =
                    getSystemService(INPUT_METHOD_SERVICE) as
                            android.view.inputmethod.InputMethodManager
            imm.hideSoftInputFromWindow(binding.etSearch.windowToken, 0)
        }
    }

    /**
     * Filter surahs based on search query Supports searching by: Surah number, Arabic name, English
     * name, English name translation
     */
    private fun filterSurahs(query: String) {
        if (query.isEmpty()) {
            surahAdapter.submitList(allSurahs)
            binding.noResultsLayout.visibility = View.GONE
            binding.rvSurahList.visibility = View.VISIBLE
            return
        }

        val filteredList =
                allSurahs.filter { surah ->
                    // Search by number
                    surah.number.toString() == query ||
                            // Search by Arabic name
                            surah.name.contains(query, ignoreCase = true) ||
                            // Search by English name
                            surah.englishName.contains(query, ignoreCase = true) ||
                            // Search by English name translation (meaning)
                            surah.englishNameTranslation.contains(query, ignoreCase = true)
                }

        surahAdapter.submitList(filteredList)

        if (filteredList.isEmpty()) {
            binding.noResultsLayout.visibility = View.VISIBLE
            binding.rvSurahList.visibility = View.GONE
        } else {
            binding.noResultsLayout.visibility = View.GONE
            binding.rvSurahList.visibility = View.VISIBLE
        }
    }

    /** Observe ViewModel LiveData */
    private fun observeViewModel() {
        viewModel.surahList.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    showLoading(resource.data.isNullOrEmpty())
                    // Show cached data while loading if available
                    resource.data?.let { surahs ->
                        if (surahs.isNotEmpty()) {
                            surahAdapter.submitList(surahs)
                        }
                    }
                }
                is Resource.Success -> {
                    hideLoading()
                    resource.data?.let { surahs ->
                        allSurahs = surahs
                        // Apply current search filter if any
                        val currentQuery = binding.etSearch.text?.toString()?.trim() ?: ""
                        if (currentQuery.isNotEmpty()) {
                            filterSurahs(currentQuery)
                        } else {
                            surahAdapter.submitList(surahs)
                        }
                        showContent()
                    }
                }
                is Resource.Error -> {
                    hideLoading()
                    resource.data?.let { surahs ->
                        // Show cached data with error message
                        if (surahs.isNotEmpty()) {
                            surahAdapter.submitList(surahs)
                            showContent()
                            showErrorSnackbar(resource.message ?: getString(R.string.error_unknown))
                        } else {
                            showError(resource.message ?: getString(R.string.error_unknown))
                        }
                    }
                            ?: run {
                                showError(resource.message ?: getString(R.string.error_unknown))
                            }
                }
            }
        }
    }

    /** Handle Surah item click */
    private fun onSurahClick(surah: Surah) {
        val intent =
                Intent(this, SurahDetailActivity::class.java).apply {
                    putExtra(SurahDetailActivity.EXTRA_SURAH_NUMBER, surah.number)
                    putExtra(SurahDetailActivity.EXTRA_SURAH_NAME_ARABIC, surah.name)
                    putExtra(SurahDetailActivity.EXTRA_SURAH_NAME_ENGLISH, surah.englishName)
                }
        startActivity(intent)
        // Subtle slide animation
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.fade_out)
    }

    /** Show loading state */
    private fun showLoading(showFullLoader: Boolean) {
        binding.swipeRefresh.isRefreshing = true
        if (showFullLoader) {
            binding.loadingLayout.visibility = View.VISIBLE
            binding.rvSurahList.visibility = View.GONE
            binding.errorLayout.visibility = View.GONE
        }
    }

    /** Hide loading state */
    private fun hideLoading() {
        binding.swipeRefresh.isRefreshing = false
        binding.loadingLayout.visibility = View.GONE
    }

    /** Show content (RecyclerView) */
    private fun showContent() {
        binding.rvSurahList.visibility = View.VISIBLE
        binding.loadingLayout.visibility = View.GONE
        binding.errorLayout.visibility = View.GONE
        binding.noResultsLayout.visibility = View.GONE
    }

    /** Show error state */
    private fun showError(message: String) {
        binding.errorLayout.visibility = View.VISIBLE
        binding.tvErrorMessage.text = message
        binding.rvSurahList.visibility = View.GONE
        binding.loadingLayout.visibility = View.GONE
    }

    /** Show error as Snackbar when data is available */
    private fun showErrorSnackbar(message: String) {
        com.google.android.material.snackbar.Snackbar.make(
                        binding.coordinatorLayout,
                        message,
                        com.google.android.material.snackbar.Snackbar.LENGTH_LONG
                )
                .show()
    }
}
