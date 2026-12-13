package com.example.quranmemorizationforkids;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "QuranApp.db";
    // رفعت الاصدار ل 17
    private static final int DATABASE_VERSION = 17;
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);}
    @Override
    public void onCreate(SQLiteDatabase db) {
        //جدول السور الأساسية
        db.execSQL("CREATE TABLE surahs (sura_number INTEGER PRIMARY KEY, sura_name TEXT)");
        //جدول التقدم
        db.execSQL("CREATE TABLE user_progress (sura_number INTEGER PRIMARY KEY, last_ayah INTEGER, last_updated INTEGER)");
        //جدول الملف الشخصي
        db.execSQL("CREATE TABLE child_profile (" +
                "id INTEGER PRIMARY KEY, " +
                "child_name TEXT, " +
                "favorite_color TEXT, " +
                "avatar_index INTEGER, " +
                "favorite_reciter TEXT, " +
                "app_language TEXT)");
        // جدول الآيات
        db.execSQL("CREATE TABLE ayahs (id INTEGER PRIMARY KEY AUTOINCREMENT, sura_number INTEGER, ayah_number INTEGER, content TEXT, image_url TEXT, audio_url TEXT)");
        // تلقائياً نقوم بإدخال السور الـ 38 فور إنشاء قاعدة البيانات لأول مرة
        insertInitialSurahs(db);
        // 🌟 تهيئة ملف شخصي افتراضي فوراً لحماية التطبيق عند "الدخول كضيف"
        initDefaultProfileIfNotExist(db);}
    // دالة خاصة لإدخال الفاتحة وجزء عمّ كاملاً تلقائياً في جدول السور
    private void insertInitialSurahs(SQLiteDatabase db) {
        addSurahDirect(db, 1, "سورة الفاتحة");
        addSurahDirect(db, 78, "سورة النبأ");
        addSurahDirect(db, 79, "سورة النازعات");
        addSurahDirect(db, 80, "سورة عبس");
        addSurahDirect(db, 81, "سورة التكوير");
        addSurahDirect(db, 82, "سورة الانفطار");
        addSurahDirect(db, 83, "سورة المطففين");
        addSurahDirect(db, 84, "سورة الانشقاق");
        addSurahDirect(db, 85, "سورة البروج");
        addSurahDirect(db, 86, "سورة الطارق");
        addSurahDirect(db, 87, "سورة الأعلى");
        addSurahDirect(db, 88, "سورة الغاشية");
        addSurahDirect(db, 89, "سورة الفجر");
        addSurahDirect(db, 90, "سورة البلد");
        addSurahDirect(db, 91, "سورة الشمس");
        addSurahDirect(db, 92, "سورة الليل");
        addSurahDirect(db, 93, "سورة    الضحى");
        addSurahDirect(db, 94, "سورة الشرح");
        addSurahDirect(db, 95, "سورة التين");
        addSurahDirect(db, 96, "سورة العلق");
        addSurahDirect(db, 97, "سورة القدر");
        addSurahDirect(db, 98, "سورة البينة");
        addSurahDirect(db, 99, "سورة الزلزلة");
        addSurahDirect(db, 100, "سورة العاديات");
        addSurahDirect(db, 101, "سورة القارعة");
        addSurahDirect(db, 102, "سورة التكاثر");
        addSurahDirect(db, 103, "سورة العصر");
        addSurahDirect(db, 104, "سورة الهمزة");
        addSurahDirect(db, 105, "سورة الفيل");
        addSurahDirect(db, 106, "سورة قريش");
        addSurahDirect(db, 107, "سورة الماعون");
        addSurahDirect(db, 108, "سورة الكوثر");
        addSurahDirect(db, 109, "سورة الكافرون");
        addSurahDirect(db, 110, "سورة النصر");
        addSurahDirect(db, 111, "سورة المسد");
        addSurahDirect(db, 112, "سورة الإخلاص");
        addSurahDirect(db, 113, "سورة الفلق");
        addSurahDirect(db, 114, "سورة الناس");
    }
    private void addSurahDirect(SQLiteDatabase db, int number, String name) {
        ContentValues values = new ContentValues();
        values.put("sura_number", number);
        values.put("sura_name", name);
        db.insertWithOnConflict("surahs", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }
    // دالة لإنشاء ملف شخصصي
    private void initDefaultProfileIfNotExist(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put("id", 1);
        values.put("child_name", "الضيف الصغير");
        values.put("favorite_color", "#A5D6A7"); // لون أخضر افتراضي
        values.put("avatar_index", 0);            // الأفاتار الأول 👦
        values.put("favorite_reciter", "المنشاوي");
        values.put("app_language", "ar");
        db.insertWithOnConflict("child_profile", null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }
    public Cursor getAllSurahs() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM surahs ORDER BY sura_number ASC", null);
    }
    public void saveProgress(int sura, int ayah) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("sura_number", sura);
        values.put("last_ayah", ayah);
        values.put("last_updated", System.currentTimeMillis());
        db.insertWithOnConflict("user_progress", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }
    public int getLastAyahForSurah(int sura) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT last_ayah FROM user_progress WHERE sura_number = ?", new String[]{String.valueOf(sura)});
        int lastAyah = 1;
        if (cursor != null) {
            if (cursor.moveToFirst()) lastAyah = cursor.getInt(0);
            cursor.close();
        }
        return lastAyah;
    }
    public Cursor getLatestOverallProgress() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM user_progress ORDER BY last_updated DESC LIMIT 1", null);
    }
    public void saveChildProfile(String name, String color, int avatarIndex, String reciter, String language) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("id", 1);
        values.put("child_name", name);
        values.put("favorite_color", color);
        values.put("avatar_index", avatarIndex);
        values.put("favorite_reciter", reciter);
        values.put("app_language", language);
        db.insertWithOnConflict("child_profile", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }
    public Cursor getChildProfile() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM child_profile WHERE id = 1", null);
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS surahs");
        db.execSQL("DROP TABLE IF EXISTS user_progress");
        db.execSQL("DROP TABLE IF EXISTS child_profile");
        db.execSQL("DROP TABLE IF EXISTS ayahs");
        onCreate(db);
    }
}