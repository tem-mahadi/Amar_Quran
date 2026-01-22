package com.temmahadi.amarquran.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.temmahadi.amarquran.R
import com.temmahadi.amarquran.databinding.ActivityMoodAyahBinding
import com.temmahadi.amarquran.mood.Mood
import com.temmahadi.amarquran.mood.MoodAyah
import com.temmahadi.amarquran.mood.MoodAyahRepository

/**
 * Mood-Based Ayah Finder Activity Recommends Quranic verses based on the user's emotional state
 *
 * A unique feature for the Amar Quran app!
 */
class MoodAyahActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMoodAyahBinding
    private var selectedMood: Mood? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMoodAyahBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupMoodGrid()
    }

    /** Setup toolbar with back navigation */
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = getString(R.string.mood_ayah_title)
        }

        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    /** Setup mood selection grid */
    private fun setupMoodGrid() {
        val moodAdapter =
                MoodAdapter(Mood.values().toList()) { mood ->
                    selectedMood = mood
                    showAyahsForMood(mood)
                }

        binding.rvMoods.apply {
            layoutManager = GridLayoutManager(this@MoodAyahActivity, 3)
            adapter = moodAdapter
        }
    }

    /** Show ayahs for the selected mood in a bottom sheet */
    private fun showAyahsForMood(mood: Mood) {
        val ayahs = MoodAyahRepository.getAyahsForMood(mood)

        val bottomSheetDialog = BottomSheetDialog(this, R.style.BottomSheetDialogTheme)
        val bottomSheetView = layoutInflater.inflate(R.layout.bottom_sheet_mood_ayahs, null)

        // Set mood header
        val tvMoodTitle = bottomSheetView.findViewById<TextView>(R.id.tvMoodTitle)
        val tvMoodEmoji = bottomSheetView.findViewById<TextView>(R.id.tvMoodEmoji)
        val tvMoodDescription = bottomSheetView.findViewById<TextView>(R.id.tvMoodDescription)

        tvMoodTitle.text = mood.banglaName
        tvMoodEmoji.text = mood.emoji
        tvMoodDescription.text = "${mood.description}\nআপনার জন্য ${ayahs.size}টি আয়াত"

        // Setup ayah list
        val rvAyahs = bottomSheetView.findViewById<RecyclerView>(R.id.rvMoodAyahs)
        rvAyahs.layoutManager = LinearLayoutManager(this)
        rvAyahs.adapter =
                MoodAyahAdapter(ayahs, mood) { ayah ->
                    // Open card generator for this ayah
                    openAyahCardGenerator(ayah, mood)
                    bottomSheetDialog.dismiss()
                }

        bottomSheetDialog.setContentView(bottomSheetView)
        bottomSheetDialog.show()
    }

    /** Open Ayah Card Generator for the selected ayah */
    private fun openAyahCardGenerator(ayah: MoodAyah, mood: Mood) {
        val intent =
                Intent(this, AyahCardActivity::class.java).apply {
                    putExtra(AyahCardActivity.EXTRA_ARABIC_TEXT, ayah.arabicText)
                    putExtra(AyahCardActivity.EXTRA_BANGLA_TEXT, ayah.banglaTranslation)
                    putExtra(AyahCardActivity.EXTRA_SURAH_INFO, ayah.reference)
                    putExtra(AyahCardActivity.EXTRA_AYAH_NUMBER, ayah.ayahNumber)
                }
        startActivity(intent)
    }

    /** Adapter for mood selection grid */
    inner class MoodAdapter(
            private val moods: List<Mood>,
            private val onMoodClick: (Mood) -> Unit
    ) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
            val view =
                    LayoutInflater.from(parent.context).inflate(R.layout.item_mood, parent, false)
            return MoodViewHolder(view)
        }

        override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
            holder.bind(moods[position])
        }

        override fun getItemCount() = moods.size

        inner class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val cardMood: CardView = itemView.findViewById(R.id.cardMood)
            private val tvEmoji: TextView = itemView.findViewById(R.id.tvMoodEmoji)
            private val tvName: TextView = itemView.findViewById(R.id.tvMoodName)

            fun bind(mood: Mood) {
                tvEmoji.text = mood.emoji
                tvName.text = mood.banglaName

                // Set background color based on mood
                val colorRes = getMoodColor(mood)
                cardMood.setCardBackgroundColor(ContextCompat.getColor(itemView.context, colorRes))

                cardMood.setOnClickListener { onMoodClick(mood) }
            }

            private fun getMoodColor(mood: Mood): Int {
                return when (mood) {
                    Mood.SAD -> R.color.mood_sad
                    Mood.ANXIOUS -> R.color.mood_anxious
                    Mood.HOPELESS -> R.color.mood_hopeless
                    Mood.GRATEFUL -> R.color.mood_grateful
                    Mood.ANGRY -> R.color.mood_angry
                    Mood.LONELY -> R.color.mood_lonely
                    Mood.FEARFUL -> R.color.mood_fearful
                    Mood.SEEKING_GUIDANCE -> R.color.mood_guidance
                    Mood.NEED_PATIENCE -> R.color.mood_patience
                    Mood.SEEKING_FORGIVENESS -> R.color.mood_forgiveness
                    Mood.HAPPY -> R.color.mood_happy
                    Mood.STRESSED -> R.color.mood_stressed
                }
            }
        }
    }

    /** Adapter for mood-specific ayahs */
    inner class MoodAyahAdapter(
            private val ayahs: List<MoodAyah>,
            private val mood: Mood,
            private val onShareClick: (MoodAyah) -> Unit
    ) : RecyclerView.Adapter<MoodAyahAdapter.AyahViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AyahViewHolder {
            val view =
                    LayoutInflater.from(parent.context)
                            .inflate(R.layout.item_mood_ayah, parent, false)
            return AyahViewHolder(view)
        }

        override fun onBindViewHolder(holder: AyahViewHolder, position: Int) {
            holder.bind(ayahs[position], position + 1)
        }

        override fun getItemCount() = ayahs.size

        inner class AyahViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvArabic: TextView = itemView.findViewById(R.id.tvArabicText)
            private val tvBangla: TextView = itemView.findViewById(R.id.tvBanglaText)
            private val tvReference: TextView = itemView.findViewById(R.id.tvReference)
            private val tvNumber: TextView = itemView.findViewById(R.id.tvAyahNumber)
            private val btnShare: ImageView = itemView.findViewById(R.id.btnShareAyah)

            fun bind(ayah: MoodAyah, number: Int) {
                tvArabic.text = ayah.arabicText
                tvBangla.text = ayah.banglaTranslation
                tvReference.text = ayah.reference
                tvNumber.text = number.toString()

                btnShare.setOnClickListener { onShareClick(ayah) }

                // Make the whole card clickable
                itemView.setOnClickListener { onShareClick(ayah) }
            }
        }
    }
}
