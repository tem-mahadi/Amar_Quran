package com.temmahadi.amarquran.ui

import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.temmahadi.amarquran.R
import com.temmahadi.amarquran.databinding.ActivityAyahCardBinding
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

/** Ayah Card Generator Activity Creates beautiful shareable ayah cards for social media */
class AyahCardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAyahCardBinding

    private var arabicText: String = ""
    private var banglaText: String = ""
    private var surahInfo: String = ""
    private var ayahNumber: Int = 0

    // Available background templates
    private val backgroundTemplates =
            listOf(
                    R.drawable.bg_card_template_1,
                    R.drawable.bg_card_template_2,
                    R.drawable.bg_card_template_3,
                    R.drawable.bg_card_template_4,
                    R.drawable.bg_card_template_5,
                    R.drawable.bg_card_template_6
            )
    private var currentTemplateIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAyahCardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get data from intent
        arabicText = intent.getStringExtra(EXTRA_ARABIC_TEXT) ?: ""
        banglaText = intent.getStringExtra(EXTRA_BANGLA_TEXT) ?: ""
        surahInfo = intent.getStringExtra(EXTRA_SURAH_INFO) ?: ""
        ayahNumber = intent.getIntExtra(EXTRA_AYAH_NUMBER, 0)

        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        // Set ayah content
        binding.tvCardArabic.text = arabicText
        binding.tvCardBangla.text = banglaText
        binding.tvCardSurahInfo.text = surahInfo

        // Set initial background
        updateBackground()
    }

    private fun setupListeners() {
        // Back button
        binding.btnBack.setOnClickListener { finish() }

        // Previous template
        binding.btnPrevTemplate.setOnClickListener {
            currentTemplateIndex =
                    if (currentTemplateIndex > 0) {
                        currentTemplateIndex - 1
                    } else {
                        backgroundTemplates.size - 1
                    }
            updateBackground()
        }

        // Next template
        binding.btnNextTemplate.setOnClickListener {
            currentTemplateIndex = (currentTemplateIndex + 1) % backgroundTemplates.size
            updateBackground()
        }

        // Template indicators
        binding.template1.setOnClickListener { selectTemplate(0) }
        binding.template2.setOnClickListener { selectTemplate(1) }
        binding.template3.setOnClickListener { selectTemplate(2) }
        binding.template4.setOnClickListener { selectTemplate(3) }
        binding.template5.setOnClickListener { selectTemplate(4) }
        binding.template6.setOnClickListener { selectTemplate(5) }

        // Font size controls
        binding.btnFontSmall.setOnClickListener {
            setFontSize(18f, 14f)
            updateFontSizeSelection(0)
        }
        binding.btnFontMedium.setOnClickListener {
            setFontSize(22f, 16f)
            updateFontSizeSelection(1)
        }
        binding.btnFontLarge.setOnClickListener {
            setFontSize(26f, 18f)
            updateFontSizeSelection(2)
        }

        // Share button
        binding.btnShare.setOnClickListener { shareCard() }

        // Download button
        binding.btnDownload.setOnClickListener { downloadCard() }
    }

    private fun selectTemplate(index: Int) {
        currentTemplateIndex = index
        updateBackground()
    }

    private fun updateBackground() {
        binding.cardContainer.setBackgroundResource(backgroundTemplates[currentTemplateIndex])
        updateTemplateIndicators()
    }

    private fun updateTemplateIndicators() {
        val indicators =
                listOf(
                        binding.template1,
                        binding.template2,
                        binding.template3,
                        binding.template4,
                        binding.template5,
                        binding.template6
                )

        indicators.forEachIndexed { index, view ->
            view.alpha = if (index == currentTemplateIndex) 1f else 0.4f
            view.scaleX = if (index == currentTemplateIndex) 1.2f else 1f
            view.scaleY = if (index == currentTemplateIndex) 1.2f else 1f
        }
    }

    private fun setFontSize(arabicSize: Float, banglaSize: Float) {
        binding.tvCardArabic.textSize = arabicSize
        binding.tvCardBangla.textSize = banglaSize
    }

    private fun updateFontSizeSelection(selected: Int) {
        binding.btnFontSmall.alpha = if (selected == 0) 1f else 0.5f
        binding.btnFontMedium.alpha = if (selected == 1) 1f else 0.5f
        binding.btnFontLarge.alpha = if (selected == 2) 1f else 0.5f
    }

    /** Generate bitmap from the card view */
    private fun generateCardBitmap(): Bitmap {
        val cardView = binding.cardContainer

        // Create bitmap with card dimensions
        val bitmap = Bitmap.createBitmap(cardView.width, cardView.height, Bitmap.Config.ARGB_8888)

        val canvas = Canvas(bitmap)
        cardView.draw(canvas)

        return bitmap
    }

    /** Share card to social media */
    private fun shareCard() {
        try {
            val bitmap = generateCardBitmap()
            val uri = saveBitmapToCache(bitmap)

            if (uri != null) {
                val shareIntent =
                        Intent(Intent.ACTION_SEND).apply {
                            type = "image/png"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            putExtra(
                                    Intent.EXTRA_TEXT,
                                    "🌙 $surahInfo\n\n$banglaText\n\n— আমার কুরআন অ্যাপ থেকে শেয়ার করা হয়েছে"
                            )
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }

                startActivity(
                        Intent.createChooser(shareIntent, getString(R.string.share_ayah_card))
                )
            }
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.share_failed), Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    /** Download card to gallery */
    private fun downloadCard() {
        try {
            val bitmap = generateCardBitmap()
            val saved = saveBitmapToGallery(bitmap)

            if (saved) {
                Toast.makeText(this, getString(R.string.card_saved), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, getString(R.string.save_failed), Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.save_failed), Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    /** Save bitmap to cache for sharing */
    private fun saveBitmapToCache(bitmap: Bitmap): Uri? {
        return try {
            val cachePath = File(cacheDir, "images")
            cachePath.mkdirs()

            val file = File(cachePath, "ayah_card_${System.currentTimeMillis()}.png")
            val stream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.close()

            FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /** Save bitmap to gallery */
    private fun saveBitmapToGallery(bitmap: Bitmap): Boolean {
        val filename = "AmarQuran_Ayah_${System.currentTimeMillis()}.png"

        val outputStream: OutputStream?

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Android 10+ - Use MediaStore
                val contentValues =
                        ContentValues().apply {
                            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                            put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                            put(
                                    MediaStore.MediaColumns.RELATIVE_PATH,
                                    Environment.DIRECTORY_PICTURES + "/AmarQuran"
                            )
                        }

                val uri =
                        contentResolver.insert(
                                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                                contentValues
                        )
                outputStream = uri?.let { contentResolver.openOutputStream(it) }
            } else {
                // Legacy approach
                @Suppress("DEPRECATION")
                val imagesDir =
                        Environment.getExternalStoragePublicDirectory(
                                Environment.DIRECTORY_PICTURES
                        )
                val ayahDir = File(imagesDir, "AmarQuran")
                ayahDir.mkdirs()

                val file = File(ayahDir, filename)
                outputStream = FileOutputStream(file)
            }

            outputStream?.let {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                it.close()
                true
            }
                    ?: false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    companion object {
        const val EXTRA_ARABIC_TEXT = "extra_arabic_text"
        const val EXTRA_BANGLA_TEXT = "extra_bangla_text"
        const val EXTRA_SURAH_INFO = "extra_surah_info"
        const val EXTRA_AYAH_NUMBER = "extra_ayah_number"
    }
}
