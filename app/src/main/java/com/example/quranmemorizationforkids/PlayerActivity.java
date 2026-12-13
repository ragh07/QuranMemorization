package com.example.quranmemorizationforkids;

import android.content.Context;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Locale;
public class PlayerActivity extends AppCompatActivity {
    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase, getCurrentLanguage()));
    }
    private String getCurrentLanguage() {
        return Locale.getDefault().getLanguage();
    }
    private TextView tvAyahText;
    private String audioUrl = "";
    private MediaPlayer mediaPlayer;
    private int surah = 2;
    private int ayah = 285;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);
        // تفعيل زر العودة في الشريط العلوي
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        tvAyahText = findViewById(R.id.tv_ayah_display);
        // جلب الآية والصوت تلقائياً فور فتح الصفحة
        loadAlQuranCloudData(surah, ayah);
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    private void loadAlQuranCloudData(int surah, int ayah) {
        String ref = surah + ":" + ayah;
        String url = "https://api.alquran.cloud/v1/ayah/" + ref + "/editions/quran-uthmani,ar.minshawimujawwad";
        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray data = response.getJSONArray("data");
                        JSONObject textObj = data.getJSONObject(0);
                        String onlineText = textObj.getString("text");
                        int numInSurah = textObj.getInt("numberInSurah");
                        int page = textObj.getInt("page");
                        JSONObject audioObj = data.getJSONObject(1);
                        audioUrl = audioObj.getString("audio");
                        if (onlineText != null && !onlineText.isEmpty()) {
                            String displayText = onlineText + "\n\n(آية: " + numInSurah + " | صفحة: " + page + ")";
                            tvAyahText.setText(displayText);
                        } else {
                            tvAyahText.setText("لم يتم العثور على نص للآية");
                        }
                    } catch (Exception e) {
                        Log.e("API_ERROR", "Parsing error: " + e.getMessage());
                        tvAyahText.setText("خطأ في معالجة النص داخلياً");
                    }
                },
                error -> {
                    Log.e("API_ERROR", "Network error: " + error.toString());
                    tvAyahText.setText("فشل الاتصال بالإنترنت لجلب الآية");
                }
        );
        queue.add(request);
    }
    public void playAudio(View view) {
        try {
            if (audioUrl == null || audioUrl.isEmpty()) {
                Toast.makeText(this, "انتظر قليلاً حتى يتم تحميل الصوت..", Toast.LENGTH_SHORT).show();
                return;
            }
            if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
                mediaPlayer.start();
                return;
            }
            if (mediaPlayer != null) {
                mediaPlayer.release();
            }
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(audioUrl);
            mediaPlayer.prepare();
            mediaPlayer.start();
        } catch (Exception e) {
            Toast.makeText(this, "خطأ في التشغيل: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    public void pauseAudio(View view) {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }
    public void goBack(View view) {
        finish();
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
