package com.example.quranmemorizationforkids;

import android.content.Context;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class AboutActivity extends AppCompatActivity {
    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase, getCurrentLanguage()));
    }
    private String getCurrentLanguage() {
        return Locale.getDefault().getLanguage();
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        // تفعيل زر العودة في الاعلي
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        TextView tvContent = findViewById(R.id.tv_about_content);
        Button btnBack = findViewById(R.id.btn_about_back);

        // --- جلب اللون المفضل من قاعدة البيانات ---
        DatabaseHelper db = new DatabaseHelper(this);
        Cursor cursor = db.getChildProfile();
        if (cursor.moveToFirst()) {
            String favoriteColor = cursor.getString(cursor.getColumnIndexOrThrow("favorite_color"));
            if (favoriteColor != null && !favoriteColor.isEmpty()) {
                if (btnBack != null) {
                    btnBack.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(favoriteColor)));
                }
            }
        }
        cursor.close();

        String aboutText = "🎯 فكرة التطبيق:\n" +
                "تطبيق تفاعلي ممتع لمساعدة الأطفال على حفظ القرآن الكريم وتكراره بسهولة.\n\n" +
                "👩‍💻 تم تطوير التطبيق بواسطة المهندسات:\n" +
                "• شيماء درباش\n" +
                "• ولاء عبد الله\n" +
                "• رزان سعيد\n" +
                "• رغد مبارك";
        if (tvContent != null) {
            tvContent.setText(aboutText);}
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }}
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;}
        return super.onOptionsItemSelected(item);
    }}
