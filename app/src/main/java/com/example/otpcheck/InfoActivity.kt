package com.example.otpcheck

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class InfoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_info)

        // Возврат на экран ввода OTP без перезапуска приложения
        findViewById<Button>(R.id.btnLogout).setOnClickListener { finish() }
    }
}