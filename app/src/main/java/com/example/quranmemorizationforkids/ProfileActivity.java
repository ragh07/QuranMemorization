package com.example.quranmemorizationforkids;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import java.util.Locale;
public class ProfileActivity extends AppCompatActivity {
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
    private EditText etChildName;
    private MaterialCardView cardBoy, cardGirl;
    private Spinner spFavoriteReciter, spAppLanguage;
    private Button btnSave, btnLogout;
    private MaterialButton btnColorGreen, btnColorBlue, btnColorYellow, btnColorPurple;
    private DatabaseHelper db;
    private int selectedAvatarIndex = 0; // 0 للولد، 1 للبنت
    private String selectedColor = "#A3C6D6";
    private final String[] reciterNames = {"مشاري العفاسي", "عبد الباسط عبد الصمد", "محمود خليل الحصري"};
    private final String[] languages = {"العربية", "English"};
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        // تفعيل زر العودة في الشريط العلوي
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        db = new DatabaseHelper(this);
        // ── ربط العناصر ──
        etChildName       = findViewById(R.id.et_child_name);
        cardBoy           = findViewById(R.id.card_boy);
        cardGirl          = findViewById(R.id.card_girl);
        spFavoriteReciter = findViewById(R.id.sp_favorite_reciter);
        spAppLanguage     = findViewById(R.id.sp_app_language);
        btnSave           = findViewById(R.id.btn_save_profile);
        btnLogout         = findViewById(R.id.btn_logout); // ربط الزر اللي بالـ XML
        btnColorGreen     = findViewById(R.id.btn_color_green);
        btnColorBlue      = findViewById(R.id.btn_color_blue);
        btnColorYellow    = findViewById(R.id.btn_color_yellow);
        btnColorPurple    = findViewById(R.id.btn_color_purple);
        // ── إعداد قائمة القراء ──
        spFavoriteReciter.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, reciterNames));
        // ── إعداد قائمة اللغات ──
        spAppLanguage.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, languages));
        loadSavedProfile();
        // ── اختيار الولد والبنت ──
        cardBoy.setOnClickListener(v -> selectAvatar(0));
        cardGirl.setOnClickListener(v -> selectAvatar(1));
        // ── اختيار الألوان الفاتحة ──
        btnColorGreen.setOnClickListener(v  -> selectColor("#81C784"));
        btnColorBlue.setOnClickListener(v   -> selectColor("#64B5F6"));
        btnColorYellow.setOnClickListener(v -> selectColor("#FFD54F"));
        btnColorPurple.setOnClickListener(v -> selectColor("#BA68C8"));
        btnSave.setOnClickListener(v -> saveProfile());

        //  برمجة تسجيل الخروج المحلي ──
        btnLogout.setOnClickListener(v -> {
            // نغير حالة تسجيل الدخول في الشيرد بريفرنسز إلى false
            SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("isLoggedIn", false);
            editor.apply();

            Toast.makeText(ProfileActivity.this, "إلى اللقاء يا بطل! 👋", Toast.LENGTH_SHORT).show();

            // نرجعه لشاشة تسجيل الدخول المحلية ونقفل كل الشاشات
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            startActivity(intent);
            finishAffinity();
        });
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    private void selectAvatar(int index) {
        selectedAvatarIndex = index;
        if (index == 0) {
            cardBoy.setStrokeWidth(8);
            cardGirl.setStrokeWidth(0);
        } else {
            cardBoy.setStrokeWidth(0);
            cardGirl.setStrokeWidth(8);
        }
    }
    private void loadSavedProfile() {
        Cursor cursor = db.getChildProfile();
        if (cursor.moveToFirst()) {
            String name  = cursor.getString(cursor.getColumnIndexOrThrow("child_name"));
            String color = cursor.getString(cursor.getColumnIndexOrThrow("favorite_color"));
            int avatar   = cursor.getInt(cursor.getColumnIndexOrThrow("avatar_index"));
            String reciter = cursor.getString(cursor.getColumnIndexOrThrow("favorite_reciter"));
            String lang    = cursor.getString(cursor.getColumnIndexOrThrow("app_language"));

            etChildName.setText(name);
            selectColor(color);
            selectAvatar(avatar);

            for (int i = 0; i < reciterNames.length; i++) {
                if (reciterNames[i].equals(reciter)) {
                    spFavoriteReciter.setSelection(i);
                    break;
                }
            }

            if (lang != null) {
                for (int i = 0; i < languages.length; i++) {
                    if (languages[i].equals(lang)) {
                        spAppLanguage.setSelection(i);
                        break;
                    }
                }
            }
        } cursor.close();
    }

    private void selectColor(String color) {
        selectedColor = color;
        btnSave.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#A3C6D6")));
        btnColorGreen.setStrokeWidth(0);
        btnColorBlue.setStrokeWidth(0);
        btnColorYellow.setStrokeWidth(0);
        btnColorPurple.setStrokeWidth(0);

        // وضع إطار حول اللون المختار
        int strokeWidth = (int) (4 * getResources().getDisplayMetrics().density);
        int strokeColor = Color.parseColor("#2196F3"); // لون الإطار (أزرق)
        if (color.equalsIgnoreCase("#81C784")) {
            btnColorGreen.setStrokeWidth(strokeWidth);
            btnColorGreen.setStrokeColor(ColorStateList.valueOf(strokeColor));
        } else if (color.equalsIgnoreCase("#64B5F6")) {
            btnColorBlue.setStrokeWidth(strokeWidth);
            btnColorBlue.setStrokeColor(ColorStateList.valueOf(strokeColor));
        } else if (color.equalsIgnoreCase("#FFD54F")) {
            btnColorYellow.setStrokeWidth(strokeWidth);
            btnColorYellow.setStrokeColor(ColorStateList.valueOf(strokeColor));
        } else if (color.equalsIgnoreCase("#BA68C8")) {
            btnColorPurple.setStrokeWidth(strokeWidth);
            btnColorPurple.setStrokeColor(ColorStateList.valueOf(strokeColor));
        }
    }
    private void saveProfile() {
        String name = etChildName.getText().toString().trim();
        String reciter = spFavoriteReciter.getSelectedItem().toString();
        String language = spAppLanguage.getSelectedItem().toString();
        if (name.isEmpty()) {
            Toast.makeText(this, "أدخل اسم الطفل", Toast.LENGTH_SHORT).show();
            return;
        }
        db.saveChildProfile(name, selectedColor, selectedAvatarIndex, reciter, language);
        Toast.makeText(this, "تم حفظ الملف الشخصي بنجاح! ✨", Toast.LENGTH_SHORT).show();
        finish();
    }
}
