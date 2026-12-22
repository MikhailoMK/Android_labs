package com.example.otpgenerator

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    companion object {
        const val PREFS_NAME = "otp_prefs"

        const val KEY_PIN_SET = "pin_set"
        const val KEY_PIN_HASH = "pin_hash"
        const val KEY_SALT = "salt"
        const val KEY_OTP_SECRET = "otp_secret"

        const val KEY_CURRENT_OTP = "current_otp"
        const val KEY_OTP_EXPIRES_AT = "otp_expires_at"

        const val PIN_LENGTH = 4
        const val OTP_SECRET_MIN_LENGTH = 4
        const val OTP_SECRET_MAX_LENGTH = 32
        const val MAX_ATTEMPTS = 3
    }

    private lateinit var prefs: SharedPreferences
    private var attempts = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        if (prefs.getBoolean(KEY_PIN_SET, false)) {
            showLoginScreen()
        } else {
            showSetupScreen()
        }
    }

    private fun showSetupScreen() {
        setContentView(R.layout.activity_setup)

        val editPin = findViewById<EditText>(R.id.editPin)
        val editRepeatPin = findViewById<EditText>(R.id.editRepeatPin)
        val editOtpSecret = findViewById<EditText>(R.id.editOtpSecret)
        val cbShowSecret = findViewById<CheckBox>(R.id.cbShowSecret)
        val btnSave = findViewById<Button>(R.id.btnSave)

        cbShowSecret.setOnCheckedChangeListener { _, isChecked ->
            editOtpSecret.transformationMethod = if (isChecked) {
                HideReturnsTransformationMethod.getInstance()
            } else {
                PasswordTransformationMethod.getInstance()
            }
            editOtpSecret.setSelection(editOtpSecret.text.length)
        }

        btnSave.setOnClickListener {
            val pin = editPin.text.toString().trim()
            val repeatPin = editRepeatPin.text.toString().trim()
            val otpSecret = editOtpSecret.text.toString().trim()

            val error = validateSetupData(pin, repeatPin, otpSecret)

            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val salt = SecurityUtil.generateSalt()
            val pinHash = SecurityUtil.hashPin(pin, salt)

            // clear() удаляет все старые данные: хранится только последний профиль
            prefs.edit()
                .clear()
                .putBoolean(KEY_PIN_SET, true)
                .putString(KEY_PIN_HASH, pinHash)
                .putString(KEY_SALT, salt)
                .putString(KEY_OTP_SECRET, otpSecret)
                .apply()

            Toast.makeText(this, "Данные сохранены", Toast.LENGTH_SHORT).show()

            startActivity(Intent(this, OtpActivity::class.java))
            finish()
        }
    }

    private fun validateSetupData(pin: String, repeatPin: String, otpSecret: String): String? {
        if (pin.isEmpty()) {
            return "Введите PIN"
        }

        if (!pin.all { it.isDigit() }) {
            return "PIN должен содержать только цифры"
        }

        if (pin.length != PIN_LENGTH) {
            return "PIN должен содержать $PIN_LENGTH цифры"
        }

        if (pin != repeatPin) {
            return "PIN и повторный PIN не совпадают"
        }

        if (otpSecret.isEmpty()) {
            return "Введите одноразовый пароль"
        }

        if (otpSecret.length < OTP_SECRET_MIN_LENGTH) {
            return "Одноразовый пароль должен быть не короче $OTP_SECRET_MIN_LENGTH символов"
        }

        if (otpSecret.length > OTP_SECRET_MAX_LENGTH) {
            return "Одноразовый пароль должен быть не длиннее $OTP_SECRET_MAX_LENGTH символов"
        }

        if (otpSecret.any { it.isWhitespace() }) {
            return "Одноразовый пароль не должен содержать пробелы"
        }

        return null
    }

    private fun showLoginScreen() {
        setContentView(R.layout.activity_login)

        val editLoginPin = findViewById<EditText>(R.id.editLoginPin)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvAttempts = findViewById<TextView>(R.id.tvAttempts)

        btnLogin.setOnClickListener {
            val pin = editLoginPin.text.toString().trim()

            val storedHash = prefs.getString(KEY_PIN_HASH, "") ?: ""
            val salt = prefs.getString(KEY_SALT, "") ?: ""

            if (pin.isNotEmpty() && SecurityUtil.hashPin(pin, salt) == storedHash) {
                Toast.makeText(this, "Вход выполнен", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, OtpActivity::class.java))
                finish()
            } else {
                attempts++
                val remainingAttempts = MAX_ATTEMPTS - attempts

                tvAttempts.visibility = View.VISIBLE

                if (remainingAttempts <= 0) {
                    btnLogin.isEnabled = false
                    tvAttempts.text = "Вход заблокирован"
                } else {
                    tvAttempts.text = "Осталось попыток: $remainingAttempts"
                }

                Toast.makeText(this, "Неверный PIN", Toast.LENGTH_SHORT).show()
            }
        }
    }
}