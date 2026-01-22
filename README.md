# আমার কুরআন (Amar Quran) 📖

<p align="center">
  <img src="app/src/main/res/drawable/quran.png" width="120" height="120" alt="Amar Quran Logo"/>
</p>

<p align="center">
  <b>পবিত্র কুরআন — তিলাওয়াত ও অনুবাদ</b><br>
  <i>হৃদয়ে কুরআন • জীবনে নূর</i>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green?style=flat-square&logo=android" alt="Platform"/>
  <img src="https://img.shields.io/badge/Language-Kotlin-purple?style=flat-square&logo=kotlin" alt="Language"/>
  <img src="https://img.shields.io/badge/Min%20SDK-24-blue?style=flat-square" alt="Min SDK"/>
  <img src="https://img.shields.io/badge/Target%20SDK-35-blue?style=flat-square" alt="Target SDK"/>
  <img src="https://img.shields.io/badge/License-MIT-yellow?style=flat-square" alt="License"/>
</p>

---

## ✨ Features

### 📚 Complete Quran

- All **114 Surahs** with full Arabic text
- **Bangla translation** for every Ayah
- Beautiful **Arabic typography** with proper RTL support

### 🔊 Audio Recitation

- Listen to beautiful Quran recitation
- Play/Pause controls with progress tracking
- Background audio playback support

### 🔍 Smart Search

- Search Surahs by **name** (Arabic/English)
- Search by **Surah number**
- Search by **meaning/translation**
- Quick jump to specific Ayah

### 🕌 Daily Ayah Widget & Notification

- **Home Screen Widget** - Beautiful daily ayah on your home screen
- **Daily Notifications** - Start your day with an inspiring ayah
- **30+ Curated Ayahs** - Handpicked motivational verses
- **Customizable Time** - Set your preferred notification time
- **Bangla Time Display** - সকাল, বিকাল, সন্ধ্যা, রাত

### 🎴 Ayah Card Generator (Viral Sharing!)

- **6 Beautiful Templates** - Islamic Green, Deep Purple, Night Sky, Golden Sunset, Maroon Elegant, Teal Ocean
- **3 Font Sizes** - Small, Medium, Large for perfect readability
- **Share to Social Media** - WhatsApp, Facebook, Instagram, and more
- **Save to Gallery** - Download high-quality ayah cards
- **Arabic + Bangla** - Complete ayah with translation & reference
- **Perfect for Viral Marketing** - Users share beautiful cards with app branding!

### 💚 Mood-Based Ayah Finder (Unique Feature!)

- **12 Mood Categories** - Sad, Anxious, Hopeless, Grateful, Angry, Lonely, Fearful, Seeking Guidance, Need Patience, Seeking Forgiveness, Happy, Stressed
- **48+ Curated Ayahs** - Carefully selected verses for each emotional state
- **Beautiful UI** - Emoji-based mood selection with colorful cards
- **Instant Comfort** - Find Quranic guidance based on your feelings
- **Integrated Sharing** - Tap any ayah to create shareable card
- **Bangla Experience** - Complete Bangla interface with translations

### 🎨 Beautiful Islamic UI

- Clean, modern Material Design 3
- Elegant **Islamic gradient theme** (green tones)
- Smooth animations and transitions
- Card-based layout for easy reading

### 📱 Offline Support

- **Room Database** caching for offline access
- Previously loaded Surahs available without internet
- Seamless online/offline experience

### 🔐 BdApps Integration

- Subscription management via BdApps
- OTP-based verification
- Secure payment flow
- Easy unsubscription option

---

## 🛠️ Tech Stack

| Technology                  | Purpose                                  |
| --------------------------- | ---------------------------------------- |
| **Kotlin**                  | Primary programming language             |
| **MVVM Architecture**       | Clean separation of concerns             |
| **Room Database**           | Local data persistence & offline caching |
| **Retrofit + Gson**         | REST API communication                   |
| **Coroutines + Flow**       | Asynchronous programming                 |
| **LiveData**                | Reactive UI updates                      |
| **ViewBinding**             | Type-safe view access                    |
| **Material Design 3**       | Modern UI components                     |
| **ExoPlayer / MediaPlayer** | Audio playback                           |
| **WorkManager**             | Scheduled notifications                  |
| **AppWidgetProvider**       | Home screen widget                       |
| **FileProvider**            | Secure image sharing                     |
| **MediaStore**              | Gallery image saving                     |

---

## 📐 Architecture

```
com.temmahadi.amarquran/
├── data/
│   ├── local/           # Room Database, DAOs
│   ├── remote/          # Retrofit API Service
│   ├── model/           # Data classes (Surah, Ayah, etc.)
│   └── repository/      # Single source of truth
├── ui/
│   ├── adapter/         # RecyclerView Adapters
│   ├── viewmodel/       # ViewModels with LiveData
│   ├── MainActivity     # Surah list screen
│   ├── SurahDetailActivity  # Ayah display & audio
│   ├── AyahCardActivity # Shareable card generator
│   ├── MoodAyahActivity # Mood-based ayah finder
│   └── SplashActivity   # Beautiful splash screen
├── mood/                # Mood-based ayah data & models
├── widget/              # Daily ayah home screen widget
├── notification/        # Daily ayah notifications
└── BdApps_Backend/      # Subscription & OTP handling
```

---

## 🚀 Getting Started

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- JDK 17+
- Android SDK 35

### Installation

1. **Clone the repository**

   ```bash
   git clone https://github.com/yourusername/AmarQuran.git
   ```

2. **Open in Android Studio**

   ```
   File → Open → Select the AmarQuran folder
   ```

3. **Sync Gradle**

   ```
   Android Studio will automatically sync dependencies
   ```

4. **Run the app**
   ```
   Click the Run button or press Shift + F10
   ```

---

## 📸 Screenshots

| Splash Screen                           | Surah List                 | Surah Detail                        |
| --------------------------------------- | -------------------------- | ----------------------------------- |
| Beautiful Islamic splash with Bismillah | All 114 Surahs with search | Arabic text with Bangla translation |

| Mood-Based Ayah Finder                | Ayah Card Generator        | Daily Ayah Widget                  |
| ------------------------------------- | -------------------------- | ---------------------------------- |
| 12 mood categories with curated ayahs | 6 beautiful card templates | Home screen widget with daily ayah |

---

## 🌐 API

This app uses the [Al Quran Cloud API](https://alquran.cloud/api) for:

- Surah metadata
- Arabic Ayah text
- Bangla translations
- Audio recitation URLs

---

## 📦 Dependencies

```kotlin
// Core Android
implementation("androidx.core:core-ktx:1.13.1")
implementation("androidx.appcompat:appcompat:1.7.0")
implementation("com.google.android.material:material:1.12.0")

// Architecture Components
implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.3")
implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.3")

// Room Database
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
ksp("androidx.room:room-compiler:2.6.1")

// Networking
implementation("com.squareup.retrofit2:retrofit:2.9.0")
implementation("com.squareup.retrofit2:converter-gson:2.9.0")
implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

// Splash Screen
implementation("androidx.core:core-splashscreen:1.0.1")

// WorkManager for notifications
implementation("androidx.work:work-runtime-ktx:2.9.0")
```

---

## 🤝 Contributing

Contributions are welcome! Feel free to:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## 👨‍💻 Developer

<p align="center">
  <b>Hasan Al Mahadi</b><br>
  🎓 RUET CSE Department<br>
  📧 mahadi4uruetcse21@gmail.com
</p>

---

## 💝 Dedication

<p align="center">
  <i>আমার প্রিয় মা-কে, যাঁকে আমি সবচেয়ে বেশি ভালোবাসি ❤️</i><br>
  <b>To my beloved Mother, whom I love the most</b>
</p>

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

<p align="center">
  Made with ❤️ for the Ummah<br>
  <b>جزاكم الله خيرا</b>
</p>
