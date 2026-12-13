Quran Memorization for Kids
An Android app that helps children memorize the Quran one ayah at a time. Children can listen to a recitation, follow the Arabic text, and practice a short passage at their own pace.
A practice session
Choose Surah Al-Ikhlas, select ayahs 1–4, and set the repeat count to 3. The app plays each ayah three times before moving to the next. Children can recite along with the recording or use the repetitions to check what they remember.
Features
- Browse 38 surahs — Al-Fatihah and all 37 surahs of Juz Amma (78–114).
- Find a surah by name or sort the list alphabetically or by verse count.
- Choose a passage by setting the first and last ayahs.
- Select a reciter for memorization practice — Alafasy, Abdul Basit, or Al-Husary.
- Repeat each ayah 1, 2, 3, 5, or 10 times.
- Save progress locally so the app can keep track of the last ayah practiced in each surah.
Run the app
1. Clone this repository or download and extract the ZIP file.
2. In Android Studio, select File → Open and choose the project folder containing settings.gradle.kts and app/.
3. Install Android SDK Platform 36 if prompted and wait for Gradle sync to finish.
4. Select an emulator or a physical device running Android 9 (API 28) or later.
5. Choose the app configuration and click Run ▶.
Internet access is required to fetch Quran text and stream recitations from the Al Quran Cloud API. The child profile and practice progress are stored locally in SQLite.
Implementation
Component	Technology
Android app	Java 11, AndroidX
Interface	XML layouts, Material Components
Network requests	Volley
Local storage	SQLite
Build	Gradle with Kotlin DSL


Code guide
The main Java files are in [the application package](app/src/main/java/com/example/quranmemorizationforkids/).
File	Responsibility
SelectionActivity.java	Lists, filters, and sorts surahs
PlayerActivity.java	Loads ayah text and plays recitations
MemorizeActivity.java	Controls verse ranges, reciter selection, and repetition
DatabaseHelper.java	Manages the local database and saves progress
