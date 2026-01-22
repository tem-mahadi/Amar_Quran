package com.temmahadi.amarquran.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.temmahadi.amarquran.R
import com.temmahadi.amarquran.data.local.QuranDatabase
import com.temmahadi.amarquran.data.model.CombinedAyah
import com.temmahadi.amarquran.data.model.Resource
import com.temmahadi.amarquran.data.model.toBanglaNumber
import com.temmahadi.amarquran.data.remote.RetrofitClient
import com.temmahadi.amarquran.data.repository.QuranRepository
import com.temmahadi.amarquran.data.repository.SurahDetailResult
import com.temmahadi.amarquran.databinding.ActivitySurahDetailBinding
import com.temmahadi.amarquran.ui.adapter.AyahAdapter
import com.temmahadi.amarquran.ui.viewmodel.SurahDetailViewModel

/**
 * Activity to display Surah details with Ayahs Shows Arabic text, Bangla translation, and audio
 * controls
 */
class SurahDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_SURAH_NUMBER = "extra_surah_number"
        const val EXTRA_SURAH_NAME_ARABIC = "extra_surah_name_arabic"
        const val EXTRA_SURAH_NAME_ENGLISH = "extra_surah_name_english"
    }

    private lateinit var binding: ActivitySurahDetailBinding

    // Initialize ViewModel with factory
    private val viewModel: SurahDetailViewModel by viewModels {
        val database = QuranDatabase.getInstance(applicationContext)
        val repository = QuranRepository(RetrofitClient.quranApiService, database.surahDao())
        SurahDetailViewModel.Factory(repository)
    }

    private lateinit var ayahAdapter: AyahAdapter
    private var surahNumber: Int = 1
    private var totalAyahs: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySurahDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get data from intent
        surahNumber = intent.getIntExtra(EXTRA_SURAH_NUMBER, 1)
        val surahNameArabic = intent.getStringExtra(EXTRA_SURAH_NAME_ARABIC) ?: ""
        val surahNameEnglish = intent.getStringExtra(EXTRA_SURAH_NAME_ENGLISH) ?: ""

        setupToolbar(surahNameEnglish)
        setupInitialHeader(surahNameArabic, surahNameEnglish)
        setupRecyclerView()
        setupAudioControls()
        setupRetryButton()
        setupAyahSearch()
        observeViewModel()

        // Load surah details
        viewModel.loadSurahDetail(surahNumber)
    }

    /** Setup toolbar with back navigation */
    private fun setupToolbar(surahName: String) {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = surahName
        }

        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    /** Setup initial header with passed data */
    private fun setupInitialHeader(arabicName: String, englishName: String) {
        binding.tvSurahNameArabic.text = arabicName
        binding.tvSurahNameEnglish.text = englishName

        // Hide Bismillah for Surah At-Tawbah (9)
        binding.tvBismillahSurah.visibility = if (surahNumber == 9) View.GONE else View.VISIBLE
    }

    /** Setup RecyclerView with adapter */
    private fun setupRecyclerView() {
        ayahAdapter =
                AyahAdapter(
                        onAyahClick = { ayah ->
                            // Scroll to ayah or show details
                        },
                        onPlayClick = { ayah -> playAyah(ayah) },
                        onCreateCardClick = { ayah -> openAyahCardGenerator(ayah) }
                )

        binding.rvAyahList.apply {
            layoutManager = LinearLayoutManager(this@SurahDetailActivity)
            adapter = ayahAdapter
            setHasFixedSize(false)
            setItemViewCacheSize(10)
        }
    }

    /** Open Ayah Card Generator Activity */
    private fun openAyahCardGenerator(ayah: CombinedAyah) {
        val surahNameArabic = binding.tvSurahNameArabic.text.toString()
        val surahNameEnglish = binding.tvSurahNameEnglish.text.toString()
        val surahInfo = "$surahNameEnglish ($surahNameArabic) - আয়াত ${ayah.getNumberBangla()}"

        val intent =
                Intent(this, AyahCardActivity::class.java).apply {
                    putExtra(AyahCardActivity.EXTRA_ARABIC_TEXT, ayah.arabicText)
                    putExtra(AyahCardActivity.EXTRA_BANGLA_TEXT, ayah.banglaTranslation)
                    putExtra(AyahCardActivity.EXTRA_SURAH_INFO, surahInfo)
                    putExtra(AyahCardActivity.EXTRA_AYAH_NUMBER, ayah.numberInSurah)
                }
        startActivity(intent)
    }

    /** Setup audio player controls */
    private fun setupAudioControls() {
        binding.btnPlayPause.setOnClickListener { viewModel.togglePlayPause() }

        binding.btnNext.setOnClickListener { viewModel.skipToNext() }

        binding.btnPrevious.setOnClickListener { viewModel.skipToPrevious() }

        binding.btnStop.setOnClickListener { viewModel.stopPlayback() }
    }

    /** Setup retry button */
    private fun setupRetryButton() {
        binding.btnRetry.setOnClickListener { viewModel.loadSurahDetail(surahNumber) }
    }

    /** Setup ayah search functionality */
    private fun setupAyahSearch() {
        // Go to ayah button
        binding.btnGoToAyah.setOnClickListener { goToAyahFromSearch() }

        // Handle keyboard go action
        binding.etAyahSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                goToAyahFromSearch()
                true
            } else {
                false
            }
        }
    }

    /** Navigate to the ayah entered in search */
    private fun goToAyahFromSearch() {
        val ayahNumberText = binding.etAyahSearch.text?.toString()?.trim()

        if (ayahNumberText.isNullOrEmpty()) {
            showErrorSnackbar("আয়াত নম্বর লিখুন")
            return
        }

        val ayahNumber = ayahNumberText.toIntOrNull()

        if (ayahNumber == null || ayahNumber < 1) {
            showErrorSnackbar("সঠিক আয়াত নম্বর লিখুন")
            return
        }

        if (totalAyahs > 0 && ayahNumber > totalAyahs) {
            showErrorSnackbar("এই সূরায় ${totalAyahs.toBanglaNumber()} আয়াত আছে")
            return
        }

        // Hide keyboard
        hideKeyboard()

        // Scroll to the ayah
        scrollToAyah(ayahNumber)

        // Clear the search field
        binding.etAyahSearch.setText("")

        // Show toast confirmation
        Toast.makeText(this, "আয়াত ${ayahNumber.toBanglaNumber()} এ যাচ্ছি", Toast.LENGTH_SHORT)
                .show()
    }

    /** Hide keyboard */
    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etAyahSearch.windowToken, 0)
        binding.etAyahSearch.clearFocus()
    }

    /** Observe ViewModel LiveData */
    private fun observeViewModel() {
        // Observe surah detail
        viewModel.surahDetail.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    showLoading()
                }
                is Resource.Success -> {
                    hideLoading()
                    resource.data?.let { result -> updateUI(result) }
                }
                is Resource.Error -> {
                    hideLoading()
                    showError(resource.message ?: getString(R.string.error_unknown))
                }
            }
        }

        // Observe playback state
        viewModel.isPlaying.observe(this) { isPlaying -> updatePlayPauseButton(isPlaying) }

        // Observe current ayah playing
        viewModel.currentAyahPlaying.observe(this) { ayahNumber ->
            ayahAdapter.setCurrentlyPlayingAyah(ayahNumber)
            if (ayahNumber > 0) {
                binding.tvCurrentAyah.text =
                        getString(R.string.ayah_number, ayahNumber.toBanglaNumber())
                // Scroll to currently playing ayah
                scrollToAyah(ayahNumber)
            } else {
                binding.tvCurrentAyah.text = ""
            }
        }

        // Observe audio loading
        viewModel.isAudioLoading.observe(this) { isLoading ->
            binding.audioLoadingProgress.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnPlayPause.visibility = if (isLoading) View.INVISIBLE else View.VISIBLE
        }
    }

    /** Update UI with surah data */
    private fun updateUI(result: SurahDetailResult) {
        // Update header
        binding.tvSurahNameArabic.text = result.surahNameArabic
        binding.tvSurahNameEnglish.text = result.surahNameEnglish
        binding.tvSurahInfo.text =
                "${result.getRevelationTypeBangla()} • ${result.totalAyahs.toBanglaNumber()} আয়াত"

        // Store total ayahs for search validation
        totalAyahs = result.totalAyahs

        // Submit ayahs to adapter
        ayahAdapter.submitList(result.ayahs)

        // Show content
        showContent()
    }

    /** Play specific ayah audio */
    private fun playAyah(ayah: CombinedAyah) {
        viewModel.playFromAyah(ayah.numberInSurah - 1)
    }

    /** Update play/pause button icon */
    private fun updatePlayPauseButton(isPlaying: Boolean) {
        binding.btnPlayPause.setImageResource(
                if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
        )
    }

    /** Scroll RecyclerView to specific ayah */
    private fun scrollToAyah(ayahNumber: Int) {
        val position = ayahNumber - 1
        if (position >= 0 && position < ayahAdapter.itemCount) {
            (binding.rvAyahList.layoutManager as? LinearLayoutManager)?.let { layoutManager ->
                // Smooth scroll to position with offset
                layoutManager.scrollToPositionWithOffset(position, 100)
            }
        }
    }

    /** Show loading state */
    private fun showLoading() {
        binding.loadingLayout.visibility = View.VISIBLE
        binding.rvAyahList.visibility = View.GONE
        binding.errorLayout.visibility = View.GONE
    }

    /** Hide loading state */
    private fun hideLoading() {
        binding.loadingLayout.visibility = View.GONE
    }

    /** Show content */
    private fun showContent() {
        binding.rvAyahList.visibility = View.VISIBLE
        binding.loadingLayout.visibility = View.GONE
        binding.errorLayout.visibility = View.GONE
    }

    /** Show error state */
    private fun showError(message: String) {
        binding.errorLayout.visibility = View.VISIBLE
        binding.tvErrorMessage.text = message
        binding.rvAyahList.visibility = View.GONE
        binding.loadingLayout.visibility = View.GONE
    }

    /** Show error as Snackbar */
    private fun showErrorSnackbar(message: String) {
        Snackbar.make(binding.coordinatorLayout, message, Snackbar.LENGTH_LONG).show()
    }

    /** Clean up when activity is destroyed */
    override fun onDestroy() {
        super.onDestroy()
        // ViewModel will handle MediaPlayer cleanup
    }

    /** Handle back press with animation */
    override fun finish() {
        super.finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.slide_out_right)
    }
}
