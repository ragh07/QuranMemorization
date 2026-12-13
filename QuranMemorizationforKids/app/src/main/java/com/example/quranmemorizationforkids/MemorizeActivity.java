package com.example.quranmemorizationforkids;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MemorizeActivity extends AppCompatActivity {

    private EditText etFrom, etTo;
    private TextView tvDisplay;
    private int currentAyah;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_memorize);

        // الربط مع الـ XML الخاص بك
        etFrom = findViewById(R.id.et_from_ayah);
        etTo = findViewById(R.id.et_to_ayah);
        tvDisplay = findViewById(R.id.tv_surah_name);
        Button btnPlay = findViewById(R.id.btn_play);
        Spinner spinner = findViewById(R.id.sp_repeat);

        String[] options = {"مرة واحدة", "3 مرات", "5 مرات", "10 مرات"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        btnPlay.setOnClickListener(v -> startMemorizationLogic());
    }

    private void startMemorizationLogic() {
        String from = etFrom.getText().toString();
        String to = etTo.getText().toString();

        if (from.isEmpty() || to.isEmpty()) {
            Toast.makeText(this, "يرجى إدخال أرقام الآيات", Toast.LENGTH_SHORT).show();
            return;
        }

        currentAyah = Integer.parseInt(from);
        int endAyah = Integer.parseInt(to);

        runRepetition(endAyah);
    }

    private void runRepetition(int end) {
        String[] ayahs = {
                "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ",
                "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                "الرَّحْمَنِ الرَّحِيمِ",
                "مَالِكِ يَوْمِ الدِّينِ",
                "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ"
        };

        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                if (currentAyah <= end && currentAyah <= ayahs.length) {
                    // تحديث النص العلوي ليظهر الآية الحالية
                    tvDisplay.setText("آية " + currentAyah + ": " + ayahs[currentAyah - 1]);

                    // رسالة متابعة أسفل الشاشة
                    Toast.makeText(MemorizeActivity.this, "يتم الآن تكرار الآية...", Toast.LENGTH_SHORT).show();

                    currentAyah++;
                    handler.postDelayed(this, 3000); // تكرار كل 3 ثوانٍ
                } else {
                    tvDisplay.setText("سورة الفاتحة"); // العودة للاسم الأصلي عند الانتهاء
                    Toast.makeText(MemorizeActivity.this, "تم الانتهاء من التكرار", Toast.LENGTH_LONG).show();
                }
            }
        };
        handler.post(runnable);
    }
}