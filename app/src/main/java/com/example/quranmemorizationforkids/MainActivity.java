package com.example.quranmemorizationforkids;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.android.material.button.MaterialButton;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void attachBaseContext(Context newBase) {
        // هنا نقوم بجلب اللغة المحفوظة أو الافتراضية، كمثال سنمرر اللغة الحالية
        // يمكنك حفظ اللغة في SharedPreferences لاحقاً لتبقى ثابتة عند إغلاق التطبيق
        super.attachBaseContext(LocaleHelper.setLocale(newBase, getCurrentLanguage()));
    }
    // دالة تجريبية لمعرفة اللغة الحالية (يمكنك استبدالها بحفظ القيمة في SharedPreferences)
    private String getCurrentLanguage() {
        return Locale.getDefault().getLanguage();
    }
    private TextView tvAyah;
    private DatabaseHelper db;
    private MaterialButton buttonStart, buttonContinue, buttonAbout;
    private int lastSurahNum = -1;
    private String lastSurahName = "";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        // تفعيل زر العودة في الشريط العلوي
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        tvAyah          = findViewById(R.id.tvAyah);
        buttonStart     = findViewById(R.id.buttonStart);
        buttonContinue  = findViewById(R.id.buttonContinue);
        buttonAbout     = findViewById(R.id.buttonAbout);
        db = new DatabaseHelper(this);
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        MenuItem darkModeItem = menu.findItem(R.id.menu_dark_mode);
        if (darkModeItem != null) {
            int mode = AppCompatDelegate.getDefaultNightMode();
            if (mode == AppCompatDelegate.MODE_NIGHT_YES) {
                darkModeItem.setTitle("العودة الى الوضع النهاري ☀️");
            } else {
                darkModeItem.setTitle("الوضع الليلي 🌙");
            }
        }
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            onBackPressed();
            return true;
        }
        if (id == R.id.menu_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
        }
         else if (id == R.id.menu_language) {
            Toast.makeText(this, "شاشة اختيار اللغة 🌐", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.menu_dark_mode) {
            toggleDarkMode();
        } else if (id == R.id.menu_about) {
            showAboutDialog();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }
    private void toggleDarkMode() {
        int mode = AppCompatDelegate.getDefaultNightMode();
        if (mode == AppCompatDelegate.MODE_NIGHT_YES) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        }
        recreate(); // إعادة إنشاء النشاط لتطبيق التغيير فوراً وتحديث القائمة
    }
    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("حول تطبيق التلاوة 🌟")
                .setMessage("تطبيق تفاعلي ممتع يساعد أبطالنا الصغار على حفظ وتلاوة القرآن الكريم (جزء عمّ) بكل سهولة ومرح! 🎉")
                .setPositiveButton("شكراً يا أبطال 👍", (dialog, which) -> dialog.dismiss())
                .show();
    }
    @Override
    protected void onResume() {
        super.onResume();
        checkProgress();
        applyProfileTheme();
    }
    private void checkProgress() {
        Cursor cursor = db.getLatestOverallProgress();
        if (cursor != null && cursor.moveToFirst()) {
            lastSurahNum = cursor.getInt(cursor.getColumnIndexOrThrow("sura_number"));
            lastSurahName = getSurahName(lastSurahNum);
            buttonContinue.setVisibility(View.VISIBLE);
            String continueText = String.format("واصل حفظ %s 📖", lastSurahName);
            buttonContinue.setText(continueText);
        } else {
            buttonContinue.setVisibility(View.GONE);
        }
        if (cursor != null) cursor.close();
    }
    private void applyProfileTheme() {
        Cursor cursor = db.getChildProfile();
        if (cursor != null && cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow("child_name"));
            String color = cursor.getString(cursor.getColumnIndexOrThrow("favorite_color"));
            int avatarIdx = cursor.getInt(cursor.getColumnIndexOrThrow("avatar_index"));
            String[] avatars = {"👦", "👧", "🧒", "👶"};
            String avatarEmoji = (avatarIdx >= 0 && avatarIdx < avatars.length) ? avatars[avatarIdx] : avatars[0];
            if (name != null && !name.isEmpty()) {
                tvAyah.setText(String.format("%s أهلاً %s 🌟", avatarEmoji, name));
            } else {
                tvAyah.setText("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ✨");
            }
            // تحديث ألوان الأزرار بناءً على اللون المفضل
            if (color != null && !color.isEmpty()) {
                try {
                    int colorInt = Color.parseColor(color);
                    ColorStateList colorStateList = ColorStateList.valueOf(colorInt);
                    buttonStart.setBackgroundTintList(colorStateList);
                    buttonContinue.setBackgroundTintList(colorStateList);
                    buttonAbout.setBackgroundTintList(colorStateList);
                    buttonStart.setTextColor(Color.WHITE);
                    buttonContinue.setTextColor(Color.WHITE);
                    buttonAbout.setTextColor(Color.WHITE);
                } catch (Exception ignored) {}
            }}
        if (cursor != null) cursor.close();
    }
    public void onStartClick(View view) {
        startActivity(new Intent(this, SelectionActivity.class));
    }
    public void onContinueClick(View view) {
        if (lastSurahNum != -1) {
            Intent intent = new Intent(this, MemorizeActivity.class);
            intent.putExtra("SURAH_NUMBER", lastSurahNum);
            intent.putExtra("SURAH_NAME", lastSurahName);
            intent.putExtra("AYAH_COUNT", getAyahCount(lastSurahNum));
            startActivity(intent);
        }}
    public void onAboutClick(View view) {
        startActivity(new Intent(this, AboutActivity.class));
    }
    private String getSurahName(int num) {
        if (num == 1) return "سورة الفاتحة";
        String[] names = {"النبأ", "النازعات", "عبس", "التكوير", "الانفطار", "المطففين", "الانشقاق", "البروج", "الطارق", "الأعلى", "الغاشية", "الفجر", "البلد", "الشمس", "الليل", "الضحى", "الشرح", "التين", "العلق", "القدر", "البينة", "الزلزلة", "العاديات", "القارعة", "التكاثر", "العصر", "الهمزة", "الفيل", "قريش", "الماعون", "الكوثر", "الكافرون", "النصر", "المسد", "الإخلاص", "الفلق", "الناس"};
        if (num >= 78 && num <= 114) return "سورة " + names[num - 78];
        return "سورة قرآنية";
    }
    private int getAyahCount(int num) {
        int[] counts = {40, 46, 42, 29, 19, 36, 25, 22, 17, 19, 26, 30, 20, 15, 21, 11, 8, 8, 19, 5, 8, 8, 11, 11, 8, 3, 9, 5, 4, 7, 3, 6, 3, 5, 4, 5, 6};
        if (num == 1) return 7;
        if (num >= 78 && num <= 114) return counts[num - 78];
        return 7;
    }}
