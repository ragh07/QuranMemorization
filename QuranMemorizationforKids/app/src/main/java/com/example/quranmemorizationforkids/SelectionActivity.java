package com.example.quranmemorizationforkids;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public class SelectionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_selection);
    }


    public void onSuraClick(View view) {

        Intent intent = new Intent(this, MemorizeActivity.class);
        startActivity(intent);
    }
}