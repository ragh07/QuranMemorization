package com.example.quranmemorizationforkids;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
public class LoginActivity extends AppCompatActivity {
    private TextInputEditText etEmail, etPassword;
    private Button btnLogin, btnRegister, btnGuest;
    private SharedPreferences sharedPreferences;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        // التحقق أولاً: إذا كان الطفل مسجل دخول من قبل يدخل مباشرة للشاشة الرئيسية
        if (sharedPreferences.getBoolean("isLoggedIn", false)) {
            navigateToHome();
            return;
        }
        // ربط العناصر (تأكد أن الـ IDs تطابق ملف activity_login.xml)
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        btnGuest = findViewById(R.id.btn_guest_login);
        btnRegister = findViewById(R.id.btn_register);
        //  زر تسجيل الدخول العادي
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "الرجاء كتابة البريد وكلمة المرور 📝", Toast.LENGTH_SHORT).show();
                return;
            }
            String registeredEmail = sharedPreferences.getString("saved_email", "");
            String registeredPassword = sharedPreferences.getString("saved_password", "");
            if (email.equals(registeredEmail) && password.equals(registeredPassword)) {
                sharedPreferences.edit().putBoolean("isLoggedIn", true).apply();
                Toast.makeText(this, "مرحباً بك مجدداً يا بطل! ✨", Toast.LENGTH_SHORT).show();
                navigateToHome();
            } else {
                Toast.makeText(this, "البيانات غير صحيحة، أو قم بإنشاء حساب جديد أولاً ❌", Toast.LENGTH_LONG).show();
            }
        });
        // زر الدخول كضيف
        btnGuest.setOnClickListener(v -> {
            Toast.makeText(this, "مرحباً بك يا ضيفنا الصغير! استمتع بالحفظ ✨", Toast.LENGTH_SHORT).show();
            navigateToHome();
        });
        //  زر إنشاء حساب جديد
        btnRegister.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "الرجاء كتابة البريد وكلمة المرور لإنشاء الحساب 🔑", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.length() < 4) {
                Toast.makeText(this, "كلمة المرور قصيرة جداً 🔒", Toast.LENGTH_SHORT).show();
                return;
            }
            registerUser(email, password);
        });
    }
    //  دالة إنشاء حساب
    private void registerUser(String email, String password) {
        sharedPreferences.edit()
                .putString("saved_email", email)
                .putString("saved_password", password)
                .putBoolean("isLoggedIn", true)
                .apply();
        Toast.makeText(this, "تم إنشاء حسابك بنجاح! 🎉", Toast.LENGTH_SHORT).show();
        navigateToHome();
    }
    private void navigateToHome() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }}
