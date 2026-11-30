package com.example.lab_5

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var etPassword: EditText
    private lateinit var btnEnterSecret: Button
    private var passwordAccepted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sharedPreferences = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)

        etPassword = findViewById(R.id.etPassword)
        btnEnterSecret = findViewById(R.id.btnEnterSecret)

        val savedPassword = sharedPreferences.getString("password", "")
        if (!savedPassword.isNullOrEmpty()) {
            etPassword.setText(savedPassword)
        }

        btnEnterSecret.setOnClickListener {
            val enteredPassword = etPassword.text.toString()
            val storedPassword = sharedPreferences.getString("password", "")

            when {
                enteredPassword.isEmpty() -> {
                    Toast.makeText(this, "Введите пароль", Toast.LENGTH_SHORT).show()
                }
                storedPassword.isNullOrEmpty() -> {
                    sharedPreferences.edit().putString("password", enteredPassword).apply()
                    passwordAccepted = true
                    openSecret()
                }
                enteredPassword == storedPassword -> {
                    passwordAccepted = true
                    openSecret()
                }
                else -> {
                    Toast.makeText(this, "Неверный пароль", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        if (passwordAccepted) {
            sharedPreferences.edit().putString("password", etPassword.text.toString()).apply()
        }
    }

    private fun openSecret() {
        startActivity(Intent(this, SecretActivity::class.java))
    }
}