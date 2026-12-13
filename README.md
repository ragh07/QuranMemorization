# 🌙 Quran Memorization for Kids

An Android application designed to help children memorize the Holy Quran through interactive learning, audio recitation, and personalized repetition.

The application provides a simple and child-friendly interface that encourages children to memorize the Quran at their own pace.

## 🎯 Project Objectives

- Make Quran memorization easier and more enjoyable for children.
- Improve memorization through listening and repetition.
- Encourage independent learning.
- Track memorization progress.
- Provide a simple and accessible learning experience.

## ✨ Features

- 📖 Surah Al-Fatihah and all 37 Surahs of Juz Amma.
- 🎧 Audio recitation by multiple Quran reciters.
- 🔁 Customizable verse repetition (1, 2, 3, 5, or 10 times).
- 🎯 Custom verse range selection.
- 🔍 Search and sort Surahs.
- 📊 Local memorization progress tracking.
- 👤 Personalized child profile.
- 🌐 Arabic and partial English language support.
- 💾 Local data storage using SQLite.
- 🎨 Child-friendly user interface.

## 🛠️ Technologies Used

| Technology | Purpose |
|------------|---------|
| Java | Application Development |
| XML | User Interface Design |
| Android Studio | Development Environment |
| SQLite | Local Database |
| Volley | API Integration |
| Glide | Image Loading |
| Material Design | UI Components |
| Gradle | Build Management |
| Al Quran Cloud API | Quran Text and Audio |

## 🎙️ Supported Reciters

- Mishary Rashid Alafasy
- Abdul Basit Abdul Samad
- Mahmoud Khalil Al-Husary

## 📱 How It Works

1. Create a child profile.
2. Select a Surah.
3. Choose the verses to memorize.
4. Select a Quran reciter.
5. Set the number of repetitions.
6. Listen, repeat, and memorize.
7. Save memorization progress.

## 📂 Project Structure

| File | Description |
|------|-------------|
| MainActivity.java | Main application screen |
| LoginActivity.java | User login interface |
| ProfileActivity.java | Child profile management |
| SelectionActivity.java | Surah selection and search |
| MemorizeActivity.java | Memorization and repetition management |
| PlayerActivity.java | Audio playback |
| DatabaseHelper.java | SQLite database management |
| Surah.java | Surah data model |
| SurahAdapter.java | Surah list management |
| LocaleHelper.java | Language management |
| AboutActivity.java | Application information |

## 🚀 Getting Started

### Prerequisites

- Android Studio
- Android SDK 36
- Android 9.0 (API 28) or higher
- Internet connection for Quran text and audio

### Installation

1. Clone the repository.

```bash
git clone https://github.com/ragh07/Quran-Memorization-for-Kid.git
```

2. Open the project in Android Studio.
3. Sync the Gradle files.
4. Connect an Android device or start an emulator.
5. Run the application.

## 🌐 API Integration

The application uses the Al Quran Cloud API to retrieve Quranic verses and audio recitations.

- [Al Quran Cloud API](https://alquran.cloud/api)

## 🔮 Future Improvements

- Full offline memorization support.
- AI-powered pronunciation assessment.
- Achievement badges and rewards.
- Daily memorization reminders.
- Parental progress dashboard.
- Support for all 114 Surahs.
- Cloud synchronization.

## 👩‍💻 Author

**Raghad Alghamdi**

Software Engineering Student

- GitHub: [@ragh07](https://github.com/ragh07)

---

⭐ If you find this project useful, feel free to give it a star!

**Made with love to help children memorize the Holy Quran. 🤍**
