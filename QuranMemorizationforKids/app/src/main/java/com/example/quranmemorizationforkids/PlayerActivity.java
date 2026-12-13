package com.example.quranmemorizationforkids;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class PlayerActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);
    }


    public void playAudio(View view) {
        Toast.makeText(this, "بدأ الترتيل.. استمع بإنصات", Toast.LENGTH_SHORT).show();
    }


    public void pauseAudio(View view) {
        Toast.makeText(this, "تم الإيقاف المؤقت", Toast.LENGTH_SHORT).show();
    }


    public void goBack(View view) {
        finish();
    }
}