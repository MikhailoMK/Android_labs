package com.example.lab_6

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etPassword: EditText
    private lateinit var btnEnter: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        setContentView(R.layout.activity_main)

        etPassword = findViewById(R.id.etPassword)
        btnEnter = findViewById(R.id.btnEnter)

        btnEnter.setOnClickListener {
            val prefs = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
            val storedPassword = prefs.getString("db_password", "admin") ?: "admin"
            val entered = etPassword.text.toString()

            when {
                entered.isEmpty() ->
                    Toast.makeText(this, "Введите пароль", Toast.LENGTH_SHORT).show()
                entered == storedPassword ->
                    startActivity(Intent(this, DbActivity::class.java))
                else ->
                    Toast.makeText(this, "Неверный пароль", Toast.LENGTH_SHORT).show()
            }
        }
    }
}