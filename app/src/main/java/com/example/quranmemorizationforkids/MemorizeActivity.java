package com.example.quranmemorizationforkids;

import android.content.Context;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Locale;
public class MemorizeActivity extends AppCompatActivity {
    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase, getCurrentLanguage()));
    }
    private String getCurrentLanguage() {
        return Locale.getDefault().getLanguage();
    }
    private TextView tvAyahDisplay, tvSurahName, tvEncouragement;
    private EditText etFromAyah, etToAyah;
    private Spinner spRepeat, spReciter;
    private Button btnPlay, btnNext, btnPrevious;
    private MaterialButton btnReplay, btnStop;
    private DatabaseHelper db;
    private MediaPlayer mediaPlayer;
    private int surahNumber = 1;
    private int currentAyah = 1;
    private int endAyah = 1;
    private int totalAyahsInSurah = 7;
    private int targetRepeat = 1;
    private int currentRepeatCount = 0;
    private String currentAudioUrl = "";
    private final String[] avatars = {"👦", "👧", "🧒", "👶"};
    private final String[] reciterNames = {"مشاري العفاسي", "عبد الباسط عبد الصمد", "محمود خليل الحصري"};
    private final String[] reciterIds = {"ar.alafasy", "ar.abdulbasitmurattal", "ar.husary"};
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_memorize);
        // تفعيل زر العودة في الشريط العلوي
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        db = new DatabaseHelper(this);
        tvAyahDisplay   = findViewById(R.id.tv_ayah_display);
        tvSurahName     = findViewById(R.id.tv_surah_name);
        tvEncouragement = findViewById(R.id.tv_encouragement);
        etFromAyah      = findViewById(R.id.et_from_ayah);
        etToAyah        = findViewById(R.id.et_to_ayah);
        spRepeat        = findViewById(R.id.sp_repeat);
        spReciter       = findViewById(R.id.sp_reciter);
        btnPlay         = findViewById(R.id.btn_play);
        btnNext         = findViewById(R.id.btn_next);
        btnPrevious     = findViewById(R.id.btn_previous);
        btnReplay       = findViewById(R.id.btnReplay);
        btnStop         = findViewById(R.id.btnStop);
        spRepeat.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"1", "2", "3", "5", "10"}));
        spReciter.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, reciterNames));
        applyProfileTheme();
        applyAyahTextColor();
        surahNumber = getIntent().getIntExtra("SURAH_NUMBER", 1);
        String surahName = getIntent().getStringExtra("SURAH_NAME");
        totalAyahsInSurah = getIntent().getIntExtra("AYAH_COUNT", 7);

        if (surahName != null) tvSurahName.setText(surahName);

        int lastAyahSaved = db.getLastAyahForSurah(surahNumber);
        etFromAyah.setText(String.valueOf(lastAyahSaved));
        etToAyah.setText(String.valueOf(totalAyahsInSurah));

        btnPlay.setOnClickListener(v -> startPlayback());
        btnNext.setOnClickListener(v -> goToNextAyah());
        btnPrevious.setOnClickListener(v -> goToPreviousAyah());

        btnStop.setOnClickListener(v -> {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                mediaPlayer.seekTo(0);
            }
        });
        btnReplay.setOnClickListener(v -> {
            if (mediaPlayer != null) {
                mediaPlayer.seekTo(0);
                mediaPlayer.start();
            }
        });
        currentAyah = lastAyahSaved;
        loadJustText(currentAyah);
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    private void applyProfileTheme() {
        Cursor cursor = db.getChildProfile();
        if (cursor != null && cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow("child_name"));
            String color = cursor.getString(cursor.getColumnIndexOrThrow("favorite_color"));
            int avatarIdx = cursor.getInt(cursor.getColumnIndexOrThrow("avatar_index"));
            String favReciter = cursor.getString(cursor.getColumnIndexOrThrow("favorite_reciter"));

            String displayName = (name != null && !name.isEmpty()) ? name : "يا بطل";
            String avatarEmoji = (avatarIdx >= 0 && avatarIdx < avatars.length) ? avatars[avatarIdx] : avatars[0];
            tvEncouragement.setText("هيا يا " + displayName + " " + avatarEmoji + " أنت بطل الحفظ! 🌟");

            if (favReciter != null) {
                for (int i = 0; i < reciterNames.length; i++) {
                    if (reciterNames[i].equals(favReciter)) {
                        spReciter.setSelection(i);
                        break;
                    }
                }
            }
            int currentNightMode = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;

            if (currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
                int darkColor = Color.parseColor("#1B263B");
                ColorStateList csl = ColorStateList.valueOf(darkColor);
                btnPlay.setBackgroundTintList(csl);
                btnNext.setBackgroundTintList(csl);
                btnPrevious.setBackgroundTintList(csl);
                btnReplay.setBackgroundTintList(csl);
                btnPlay.setTextColor(Color.WHITE);
                btnNext.setTextColor(Color.WHITE);
                btnPrevious.setTextColor(Color.WHITE);
                btnReplay.setTextColor(Color.WHITE);
            } else {
                if (color != null && !color.isEmpty()) {
                    try {
                        int colorInt = Color.parseColor(color);
                        ColorStateList csl = ColorStateList.valueOf(colorInt);
                        btnPlay.setBackgroundTintList(csl);
                        btnNext.setBackgroundTintList(csl);
                        btnPrevious.setBackgroundTintList(csl);
                        btnReplay.setBackgroundTintList(csl);
                    } catch (Exception ignored) {}
                }
            }
        }
        if (cursor != null) cursor.close();
    }
    private void applyAyahTextColor() {
        int currentNightMode = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        if (currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
            tvAyahDisplay.setTextColor(Color.WHITE);
        } else {
            tvAyahDisplay.setTextColor(Color.parseColor("#0B132B"));
        }
    }
    private void loadJustText(int ayahNum) {
        String url = "https://api.alquran.cloud/v1/ayah/" + surahNumber + ":" + ayahNum + "/editions/quran-uthmani";
        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray data = response.getJSONArray("data");
                        JSONObject ayahObj = data.getJSONObject(0);
                        String text = ayahObj.getString("text");
                        int numInSurah = ayahObj.getInt("numberInSurah");
                        int page = ayahObj.getInt("page");

                        String displayText = text + "\n\n(آية: " + numInSurah + " | صفحة: " + page + ")";
                        tvAyahDisplay.setText(displayText);
                        applyAyahTextColor();
                        db.saveProgress(surahNumber, ayahNum);
                    } catch (Exception e) { e.printStackTrace(); }
                }, null);
        queue.add(request);
    }

    private void startPlayback() {
        String from = etFromAyah.getText().toString().trim();
        String to   = etToAyah.getText().toString().trim();
        if (from.isEmpty() || to.isEmpty()) {
            Toast.makeText(this, "الرجاء تحديد نطاق الآيات 📝", Toast.LENGTH_SHORT).show();
            return;
        }
        currentAyah = Integer.parseInt(from);
        endAyah = Integer.parseInt(to);
        targetRepeat = Integer.parseInt(spRepeat.getSelectedItem().toString());
        currentRepeatCount = 0;
        fetchAyahAndPlay(currentAyah);
    }
    private void fetchAyahAndPlay(int ayahNum) {
        tvAyahDisplay.setText("جاري تحميل الآية " + ayahNum + "... ⏳");
        applyAyahTextColor();
        String reciterId = reciterIds[spReciter.getSelectedItemPosition()];
        String url = "https://api.alquran.cloud/v1/ayah/" + surahNumber + ":" + ayahNum + "/editions/quran-uthmani," + reciterId;
        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray data = response.getJSONArray("data");
                        JSONObject ayahObj = data.getJSONObject(0);
                        String text = ayahObj.getString("text");
                        int numInSurah = ayahObj.getInt("numberInSurah");
                        int page = ayahObj.getInt("page");

                        currentAudioUrl = data.getJSONObject(1).getString("audio");

                        String displayText = text + "\n\n(آية: " + numInSurah + " | صفحة: " + page + ")";
                        tvAyahDisplay.setText(displayText);
                        applyAyahTextColor();
                        db.saveProgress(surahNumber, ayahNum);
                        playAudio(currentAudioUrl);
                    } catch (Exception e) { tvAyahDisplay.setText("خطأ في التحميل ❌"); }
                },
                error -> Toast.makeText(this, "تأكد من الاتصال بالإنترنت 🌐", Toast.LENGTH_SHORT).show()
        );
        queue.add(request);
    }
    private void playAudio(String url) {
        if (mediaPlayer != null) { mediaPlayer.release(); }
        mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioAttributes(new AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .build());
        try {
            mediaPlayer.setDataSource(url);
            mediaPlayer.setOnPreparedListener(MediaPlayer::start);
            mediaPlayer.setOnCompletionListener(mp -> {
                currentRepeatCount++;
                if (currentRepeatCount < targetRepeat) {
                    mp.seekTo(0);
                    mp.start();
                } else {
                    currentRepeatCount = 0;
                    if (currentAyah < endAyah) {
                        currentAyah++;
                        fetchAyahAndPlay(currentAyah);
                    } else {
                        tvAyahDisplay.setText("✨ أحسنت! اكتمل الحفظ ✨");
                        applyAyahTextColor();
                    }
                }
            });
            mediaPlayer.prepareAsync();
        } catch (Exception e) { Log.e("QURAN", e.getMessage()); }
    }
    private void goToNextAyah() {
        if (currentAyah < totalAyahsInSurah) {
            currentAyah++;
            currentRepeatCount = 0;
            fetchAyahAndPlay(currentAyah);
        }
    }
    private void goToPreviousAyah() {
        if (currentAyah > 1) {
            currentAyah--;
            currentRepeatCount = 0;
            fetchAyahAndPlay(currentAyah);
        }
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
