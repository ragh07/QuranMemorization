package com.example.quranmemorizationforkids;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    private TextView tvAyah;
    private Button btnQuranHub, btnAlQuran, btnPlay;
    private String audioUrl = "";
    private MediaPlayer mediaPlayer;
    private int surah = 1; // Changed to Al-Fatiha for better testing
    private int ayah = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvAyah = findViewById(R.id.tvAyah);
        btnQuranHub = findViewById(R.id.btnQuranHub);
        btnAlQuran = findViewById(R.id.btnAlQuran);
        btnPlay = findViewById(R.id.btnPlay);

        if (btnQuranHub != null) {
            btnQuranHub.setOnClickListener(v -> loadFromQuranHub(surah, ayah));
        }
        if (btnAlQuran != null) {
            btnAlQuran.setOnClickListener(v -> loadFromAlQuranCloud(surah, ayah));
        }
        if (btnPlay != null) {
            btnPlay.setOnClickListener(v -> playAudio(audioUrl));
        }
    }

    public void onStartClick(View view) {
        Intent intent = new Intent(this, SelectionActivity.class);
        startActivity(intent);
    }

    public void onAboutClick(View view) {
        showAboutDialog();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAboutDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("فريق العمل")
                .setMessage("تم تطوير هذا التطبيق بواسطة المبدعات:\n" +
                        "• ولاء\n" +
                        "• شيماء\n" +
                        "• رزان\n" +
                        "• رغد")
                .setPositiveButton("موافق", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void loadFromQuranHub(int surah, int ayah) {
        String ref = surah + ":" + ayah;
        String url = "https://quranhub.com/api/v1/ayah/" + ref + "/editions/quran-uthmani,en.sahih";

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray data = response.getJSONArray("data");
                        JSONObject arabicEdition = data.getJSONObject(0);
                        String arabicText = arabicEdition.getString("text");
                        tvAyah.setText(arabicText);
                    } catch (Exception e) {
                        Toast.makeText(this, "Parse error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> Toast.makeText(this, "API error: " + error.getMessage(), Toast.LENGTH_LONG).show()
        );

        queue.add(request);
    }

    private void loadFromAlQuranCloud(int surah, int ayah) {
        String ref = surah + ":" + ayah;
        String url = "https://api.alquran.cloud/v1/ayah/" + ref + "/editions/quran-uthmani,ar.alafasy";

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray data = response.getJSONArray("data");
                        JSONObject textObj = data.getJSONObject(0);
                        JSONObject audioObj = data.getJSONObject(1);

                        String onlineText = textObj.getString("text");
                        audioUrl = audioObj.getString("audio");

                        tvAyah.setText(onlineText);
                    } catch (Exception e) {
                        Toast.makeText(this, "Parse error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> Toast.makeText(this, "API error: " + error.getMessage(), Toast.LENGTH_LONG).show()
        );

        queue.add(request);
    }

    private void playAudio(String url) {
        try {
            if (url == null || url.isEmpty()) {
                Toast.makeText(this, "Load AlQuran Cloud first", Toast.LENGTH_SHORT).show();
                return;
            }

            if (mediaPlayer != null) {
                mediaPlayer.release();
            }

            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(url);
            mediaPlayer.prepare();
            mediaPlayer.start();

        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
    }
}
