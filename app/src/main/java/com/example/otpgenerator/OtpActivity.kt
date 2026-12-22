package com.example.otpgenerator

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class OtpActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var tvOtp: TextView
    private lateinit var tvTimer: TextView
    private lateinit var tvKey: TextView

    private val handler = Handler(Looper.getMainLooper())

    // Таймер только показывает остаток времени. Новый код он НЕ создаёт.
    private val ticker = object : Runnable {
        override fun run() {
            val expiresAt = prefs.getLong(MainActivity.KEY_OTP_EXPIRES_AT, 0L)
            val remaining = expiresAt - System.currentTimeMillis()

            if (remaining <= 0L) {
                onExpired()
            } else {
                tvTimer.text = "Действует ещё: ${secondsLeft(remaining)} с"
                handler.postDelayed(this, 250L)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp)

        prefs = getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE)

        tvOtp = findViewById(R.id.tvOtp)
        tvTimer = findViewById(R.id.tvTimer)
        tvKey = findViewById(R.id.tvKey)

        findViewById<Button>(R.id.btnGenerate).setOnClickListener { generateOtp() }
        findViewById<Button>(R.id.btnLogout).setOnClickListener { confirmLogout() }
        findViewById<Button>(R.id.btnCloseApp).setOnClickListener { closeApp() }
    }

    override fun onResume() {
        super.onResume()
        renderCurrentState()
    }

    override fun onPause() {
        handler.removeCallbacks(ticker)
        super.onPause()
    }

    // Единственное место, где создаётся новый код
    private fun generateOtp() {
        val secret = prefs.getString(MainActivity.KEY_OTP_SECRET, "") ?: ""

        if (secret.isEmpty()) {
            Toast.makeText(this, "Пароль профиля не найден", Toast.LENGTH_SHORT).show()
            return
        }

        val previous = prefs.getString(MainActivity.KEY_CURRENT_OTP, null)
        val code = OtpGenerator.generate(secret, previous)
        val expiresAt = System.currentTimeMillis() + OtpGenerator.OTP_TTL_MS

        prefs.edit()
            .putString(MainActivity.KEY_CURRENT_OTP, code)
            .putLong(MainActivity.KEY_OTP_EXPIRES_AT, expiresAt)
            .apply()

        tvOtp.text = code
        tvKey.text = "Ключ из пароля: ${OtpGenerator.keyFingerprint(secret)}"

        handler.removeCallbacks(ticker)
        handler.post(ticker)
    }

    // Показываем то, что уже было сгенерировано ранее, если оно ещё живо
    private fun renderCurrentState() {
        handler.removeCallbacks(ticker)

        val secret = prefs.getString(MainActivity.KEY_OTP_SECRET, "") ?: ""
        tvKey.text = if (secret.isEmpty()) {
            "Ключ из пароля: —"
        } else {
            "Ключ из пароля: ${OtpGenerator.keyFingerprint(secret)}"
        }

        val code = prefs.getString(MainActivity.KEY_CURRENT_OTP, null)
        val expiresAt = prefs.getLong(MainActivity.KEY_OTP_EXPIRES_AT, 0L)
        val remaining = expiresAt - System.currentTimeMillis()

        when {
            code.isNullOrEmpty() -> {
                tvOtp.text = "------"
                tvTimer.text = "Нажмите Generate OTP"
            }
            remaining <= 0L -> onExpired()
            else -> {
                tvOtp.text = code
                handler.post(ticker)
            }
        }
    }

    private fun onExpired() {
        handler.removeCallbacks(ticker)

        prefs.edit()
            .remove(MainActivity.KEY_CURRENT_OTP)
            .remove(MainActivity.KEY_OTP_EXPIRES_AT)
            .apply()

        tvOtp.text = "------"
        tvTimer.text = "Время истекло"
    }

    private fun secondsLeft(remainingMs: Long): Long = (remainingMs + 999L) / 1000L

    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle("Выход")
            .setMessage("Выйти и удалить профиль? PIN и одноразовый пароль будут удалены, потребуется создать новый профиль.")
            .setPositiveButton("Выйти") { _, _ -> logout() }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun logout() {
        handler.removeCallbacks(ticker)

        prefs.edit().clear().apply()

        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    // Закрытие приложения: закрываются все экраны, задача убирается из недавних
    private fun closeApp() {
        handler.removeCallbacks(ticker)
        finishAndRemoveTask()
    }
}