package com.example.quranmemorizationforkids;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class SelectionActivity extends AppCompatActivity implements SurahAdapter.OnSurahClickListener {
    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase, getCurrentLanguage()));
    }
    private String getCurrentLanguage() {
        return Locale.getDefault().getLanguage();
    }
    private RecyclerView rvSurahs;
    private SurahAdapter adapter;
    private DatabaseHelper db;
    private List<Surah> masterList; 
    private boolean isAscending = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_selection);
        // تفعيل زر العودة في الشريط العلوي
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DatabaseHelper(this);
        rvSurahs = findViewById(R.id.rv_surahs);
        EditText etSearch = findViewById(R.id.et_search);
        ImageView btnSort = findViewById(R.id.btn_sort);
        rvSurahs.setLayoutManager(new LinearLayoutManager(this));
        masterList = getFullSurahList();

        refreshProgress();

        adapter = new SurahAdapter(new ArrayList<>(masterList), this);
        rvSurahs.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) { filter(s.toString()); }
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });
        btnSort.setOnClickListener(v -> {
            isAscending = !isAscending;
            List<Surah> currentList = adapter.getSurahList();
            Collections.reverse(currentList);
            adapter.notifyDataSetChanged();
        });

        applyProfileTheme();
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    protected void onResume() {
        super.onResume();
        refreshProgress();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        applyProfileTheme();
    }
    private void refreshProgress() {
        for (Surah s : masterList) {
            s.setProgressAyah(db.getLastAyahForSurah(s.getNumber()));
        }
    }
    private void filter(String text) {
        List<Surah> filteredList = new ArrayList<>();
        for (Surah s : masterList) {
            if (s.getName().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(s);
            }
        }
        adapter.updateList(filteredList);
    }

    private void applyProfileTheme() {
        Cursor cursor = db.getChildProfile();
        if (cursor != null && cursor.moveToFirst()) {
            String color = cursor.getString(cursor.getColumnIndexOrThrow("favorite_color"));
            if (color != null && !color.isEmpty() && adapter != null) {
                adapter.setThemeColor(color);
            }
        }
        if (cursor != null) cursor.close();
    }
    private List<Surah> getFullSurahList() {
        List<Surah> list = new ArrayList<>();
        list.add(new Surah(1, "سورة الفاتحة", 7));
        list.add(new Surah(78, "سورة النبأ", 40));
        list.add(new Surah(79, "سورة النازعات", 46));
        list.add(new Surah(80, "سورة عبس", 42));
        list.add(new Surah(81, "سورة التكوير", 29));
        list.add(new Surah(82, "سورة الانفطار", 19));
        list.add(new Surah(83, "سورة المطففين", 36));
        list.add(new Surah(84, "سورة الانشقاق", 25));
        list.add(new Surah(85, "سورة البروج", 22));
        list.add(new Surah(86, "سورة الطارق", 17));
        list.add(new Surah(87, "سورة الأعلى", 19));
        list.add(new Surah(88, "سورة الغاشية", 26));
        list.add(new Surah(89, "سورة الفجر", 30));
        list.add(new Surah(90, "سورة البلد", 20));
        list.add(new Surah(91, "سورة الشمس", 15));
        list.add(new Surah(92, "سورة الليل", 21));
        list.add(new Surah(93, "سورة الضحى", 11));
        list.add(new Surah(94, "سورة الشرح", 8));
        list.add(new Surah(95, "سورة التين", 8));
        list.add(new Surah(96, "سورة العلق", 19));
        list.add(new Surah(97, "سورة القدر", 5));
        list.add(new Surah(98, "سورة البينة", 8));
        list.add(new Surah(99, "سورة الزلزلة", 8));
        list.add(new Surah(100, "سورة العاديات", 11));
        list.add(new Surah(101, "سورة القارعة", 11));
        list.add(new Surah(102, "سورة التكاثر", 8));
        list.add(new Surah(103, "سورة العصر", 3));
        list.add(new Surah(104, "سورة الهمزة", 9));
        list.add(new Surah(105, "سورة الفيل", 5));
        list.add(new Surah(106, "سورة قريش", 4));
        list.add(new Surah(107, "سورة الماعون", 7));
        list.add(new Surah(108, "سورة الكوثر", 3));
        list.add(new Surah(109, "سورة الكافرون", 6));
        list.add(new Surah(110, "سورة النصر", 3));
        list.add(new Surah(111, "سورة المسد", 5));
        list.add(new Surah(112, "سورة الإخلاص", 4));
        list.add(new Surah(113, "سورة الفلق", 5));
        list.add(new Surah(114, "سورة الناس", 6));
        return list;
    }
    @Override
    public void onSurahClick(Surah surah) {
        Intent intent = new Intent(this, MemorizeActivity.class);
        intent.putExtra("SURAH_NUMBER", surah.getNumber());
        intent.putExtra("SURAH_NAME", surah.getName());
        intent.putExtra("AYAH_COUNT", surah.getAyahsCount());
        startActivity(intent);
    }
}
