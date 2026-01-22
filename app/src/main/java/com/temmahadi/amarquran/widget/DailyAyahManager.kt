package com.temmahadi.amarquran.widget

import android.content.Context
import java.util.Calendar
import kotlin.random.Random

/** Manages daily ayah selection and storage Contains a curated collection of meaningful ayahs */
object DailyAyahManager {

    private const val PREF_NAME = "DailyAyahPrefs"
    private const val KEY_LAST_DATE = "lastDate"
    private const val KEY_AYAH_INDEX = "ayahIndex"
    private const val KEY_ARABIC = "arabicText"
    private const val KEY_BANGLA = "banglaText"
    private const val KEY_SURAH_INFO = "surahInfo"

    /** Data class for daily ayah */
    data class DailyAyah(
            val arabicText: String,
            val banglaTranslation: String,
            val surahInfo: String
    )

    /** Curated collection of meaningful ayahs with Bangla translations */
    private val ayahCollection =
            listOf(
                    DailyAyah(
                            "إِنَّ مَعَ الْعُسْرِ يُسْرًا",
                            "নিশ্চয়ই কষ্টের সাথে স্বস্তি রয়েছে।",
                            "সূরা আশ-শারহ ৯৪:৬"
                    ),
                    DailyAyah(
                            "وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ",
                            "আর যে আল্লাহর উপর ভরসা করে, তার জন্য তিনিই যথেষ্ট।",
                            "সূরা আত-তালাক ৬৫:৩"
                    ),
                    DailyAyah(
                            "فَاذْكُرُونِي أَذْكُرْكُمْ",
                            "তোমরা আমাকে স্মরণ করো, আমিও তোমাদের স্মরণ করব।",
                            "সূরা আল-বাকারা ২:১৫২"
                    ),
                    DailyAyah(
                            "وَقُل رَّبِّ زِدْنِي عِلْمًا",
                            "বলো, হে আমার রব! আমার জ্ঞান বৃদ্ধি করুন।",
                            "সূরা ত্বা-হা ২০:১১৪"
                    ),
                    DailyAyah(
                            "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً",
                            "হে আমাদের রব! আমাদের দুনিয়াতে কল্যাণ দিন এবং আখেরাতেও কল্যাণ দিন।",
                            "সূরা আল-বাকারা ২:২০১"
                    ),
                    DailyAyah(
                            "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
                            "আল্লাহ কাউকে তার সাধ্যের বাইরে দায়িত্ব দেন না।",
                            "সূরা আল-বাকারা ২:২৮৬"
                    ),
                    DailyAyah(
                            "وَاصْبِرْ وَمَا صَبْرُكَ إِلَّا بِاللَّهِ",
                            "ধৈর্য ধরো, আর তোমার ধৈর্য তো আল্লাহরই সাহায্যে।",
                            "সূরা আন-নাহল ১৬:১২৭"
                    ),
                    DailyAyah(
                            "إِنَّ اللَّهَ مَعَ الصَّابِرِينَ",
                            "নিশ্চয়ই আল্লাহ ধৈর্যশীলদের সাথে আছেন।",
                            "সূরা আল-বাকারা ২:১৫৩"
                    ),
                    DailyAyah(
                            "وَلَا تَيْأَسُوا مِن رَّوْحِ اللَّهِ",
                            "আল্লাহর রহমত থেকে নিরাশ হয়ো না।",
                            "সূরা ইউসুফ ১২:৮৭"
                    ),
                    DailyAyah(
                            "قُلْ هُوَ اللَّهُ أَحَدٌ",
                            "বলো, তিনি আল্লাহ, এক-অদ্বিতীয়।",
                            "সূরা আল-ইখলাস ১১২:১"
                    ),
                    DailyAyah(
                            "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
                            "জেনে রাখো, আল্লাহর স্মরণেই অন্তরসমূহ প্রশান্তি লাভ করে।",
                            "সূরা আর-রা'দ ১৩:২৮"
                    ),
                    DailyAyah(
                            "وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ",
                            "আমার বান্দারা যখন আমার সম্পর্কে জিজ্ঞেস করে, তখন বলো, আমি তো নিকটেই।",
                            "সূরা আল-বাকারা ২:১৮৬"
                    ),
                    DailyAyah(
                            "وَتُوبُوا إِلَى اللَّهِ جَمِيعًا أَيُّهَ الْمُؤْمِنُونَ",
                            "হে মুমিনগণ! তোমরা সবাই আল্লাহর কাছে তওবা করো।",
                            "সূরা আন-নূর ২৪:৩১"
                    ),
                    DailyAyah(
                            "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا",
                            "কষ্টের পর অবশ্যই স্বস্তি আসবে।",
                            "সূরা আশ-শারহ ৯৪:৫"
                    ),
                    DailyAyah(
                            "وَهُوَ مَعَكُمْ أَيْنَ مَا كُنتُمْ",
                            "তোমরা যেখানেই থাকো না কেন, তিনি তোমাদের সাথে আছেন।",
                            "সূরা আল-হাদীদ ৫৭:৪"
                    ),
                    DailyAyah(
                            "رَبِّ اشْرَحْ لِي صَدْرِي",
                            "হে আমার রব! আমার বুক প্রশস্ত করে দিন।",
                            "সূরা ত্বা-হা ২০:২৫"
                    ),
                    DailyAyah(
                            "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
                            "আল্লাহই আমাদের জন্য যথেষ্ট এবং তিনি কতই না উত্তম কার্যনির্বাহক!",
                            "সূরা আলে ইমরান ৩:১৭৩"
                    ),
                    DailyAyah(
                            "وَقُولُوا لِلنَّاسِ حُسْنًا",
                            "মানুষের সাথে ভালো কথা বলো।",
                            "সূরা আল-বাকারা ২:৮৩"
                    ),
                    DailyAyah(
                            "إِنَّ اللَّهَ لَا يُضِيعُ أَجْرَ الْمُحْسِنِينَ",
                            "নিশ্চয়ই আল্লাহ সৎকর্মশীলদের পুরস্কার নষ্ট করেন না।",
                            "সূরা ইউসুফ ১২:৯০"
                    ),
                    DailyAyah(
                            "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ",
                            "অচিরেই তোমার রব তোমাকে এত দেবেন যে তুমি সন্তুষ্ট হয়ে যাবে।",
                            "সূরা আদ-দুহা ৯৩:৫"
                    ),
                    DailyAyah(
                            "وَاللَّهُ خَيْرُ الرَّازِقِينَ",
                            "আর আল্লাহই সর্বোত্তম রিযিকদাতা।",
                            "সূরা আল-জুমু'আ ৬২:১১"
                    ),
                    DailyAyah(
                            "إِنَّ رَبِّي لَسَمِيعُ الدُّعَاءِ",
                            "নিশ্চয়ই আমার রব দোয়া শুনেন।",
                            "সূরা ইবরাহীম ১৪:৩৯"
                    ),
                    DailyAyah(
                            "وَمَا تَوْفِيقِي إِلَّا بِاللَّهِ",
                            "আমার তাওফীক একমাত্র আল্লাহর পক্ষ থেকে।",
                            "সূরা হূদ ১১:৮৮"
                    ),
                    DailyAyah(
                            "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ",
                            "হে আমাদের রব! আমাদের স্ত্রী ও সন্তানদের আমাদের চোখের শীতলতা করুন।",
                            "সূরা আল-ফুরকান ২৫:৭৪"
                    ),
                    DailyAyah(
                            "إِنَّ اللَّهَ يُحِبُّ التَّوَّابِينَ وَيُحِبُّ الْمُتَطَهِّرِينَ",
                            "নিশ্চয়ই আল্লাহ তওবাকারীদের ভালোবাসেন এবং পবিত্রতা অর্জনকারীদের ভালোবাসেন।",
                            "সূরা আল-বাকারা ২:২২২"
                    ),
                    DailyAyah(
                            "فَاصْبِرْ إِنَّ وَعْدَ اللَّهِ حَقٌّ",
                            "ধৈর্য ধরো, নিশ্চয়ই আল্লাহর প্রতিশ্রুতি সত্য।",
                            "সূরা গাফির ৪০:৫৫"
                    ),
                    DailyAyah(
                            "وَاللَّهُ يَرْزُقُ مَن يَشَاءُ بِغَيْرِ حِسَابٍ",
                            "আল্লাহ যাকে চান অগণিত রিযিক দান করেন।",
                            "সূরা আল-বাকারা ২:২১২"
                    ),
                    DailyAyah(
                            "رَبِّ أَوْزِعْنِي أَنْ أَشْكُرَ نِعْمَتَكَ",
                            "হে আমার রব! আমাকে তাওফীক দিন যেন আমি আপনার নিয়ামতের শুকরিয়া আদায় করতে পারি।",
                            "সূরা আন-নামল ২৭:১৯"
                    ),
                    DailyAyah(
                            "وَلَا تَحْزَنْ إِنَّ اللَّهَ مَعَنَا",
                            "চিন্তা করো না, নিশ্চয়ই আল্লাহ আমাদের সাথে আছেন।",
                            "সূরা আত-তাওবা ৯:৪০"
                    ),
                    DailyAyah(
                            "إِنَّ اللَّهَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
                            "নিশ্চয়ই আল্লাহ সব কিছুর উপর ক্ষমতাবান।",
                            "সূরা আল-বাকারা ২:২০"
                    )
            )

    /** Get the daily ayah - changes once per day */
    fun getDailyAyah(context: Context): DailyAyah {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val today = getTodayDateString()
        val lastDate = prefs.getString(KEY_LAST_DATE, "")

        return if (lastDate == today) {
            // Return saved ayah for today
            DailyAyah(
                    arabicText = prefs.getString(KEY_ARABIC, ayahCollection[0].arabicText)
                                    ?: ayahCollection[0].arabicText,
                    banglaTranslation =
                            prefs.getString(KEY_BANGLA, ayahCollection[0].banglaTranslation)
                                    ?: ayahCollection[0].banglaTranslation,
                    surahInfo = prefs.getString(KEY_SURAH_INFO, ayahCollection[0].surahInfo)
                                    ?: ayahCollection[0].surahInfo
            )
        } else {
            // Select new ayah for today
            selectNewDailyAyah(context)
        }
    }

    /** Force select a new random ayah */
    fun selectNewDailyAyah(context: Context): DailyAyah {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val lastIndex = prefs.getInt(KEY_AYAH_INDEX, -1)

        // Select a different ayah than yesterday
        var newIndex: Int
        do {
            newIndex = Random.nextInt(ayahCollection.size)
        } while (newIndex == lastIndex && ayahCollection.size > 1)

        val selectedAyah = ayahCollection[newIndex]

        // Save the selection
        prefs.edit().apply {
            putString(KEY_LAST_DATE, getTodayDateString())
            putInt(KEY_AYAH_INDEX, newIndex)
            putString(KEY_ARABIC, selectedAyah.arabicText)
            putString(KEY_BANGLA, selectedAyah.banglaTranslation)
            putString(KEY_SURAH_INFO, selectedAyah.surahInfo)
            apply()
        }

        return selectedAyah
    }

    /** Get today's date as string for comparison */
    private fun getTodayDateString(): String {
        val calendar = Calendar.getInstance()
        return "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.MONTH)}-${calendar.get(Calendar.DAY_OF_MONTH)}"
    }

    /** Get all ayahs (for testing/preview) */
    fun getAllAyahs(): List<DailyAyah> = ayahCollection
}
