package com.example.otpcheck

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    companion object {
        // Должно совпадать с authorities в манифесте генератора
        const val GENERATOR_AUTHORITY = "com.example.otpgenerator.otpprovider"

        const val METHOD_GET_OTP = "get_otp"
        const val KEY_CODE = "code"
        const val KEY_EXPIRES_AT = "expires_at"

        // Период обновления статуса: 1000 мс = 1 секунда
        const val STATUS_REFRESH_MS = 1000L
    }

    private lateinit var editOtp: EditText
    private lateinit var tvStatus: TextView

    private val handler = Handler(Looper.getMainLooper())

    // Тик статуса: раз в секунду спрашиваем генератор и перерисовываем надпись
    private val statusTicker = object : Runnable {
        override fun run() {
            updateStatus()
            handler.postDelayed(this, STATUS_REFRESH_MS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verify)

        editOtp = findViewById(R.id.editOtp)
        tvStatus = findViewById(R.id.tvStatus)

        findViewById<Button>(R.id.btnVerify).setOnClickListener { verifyOtp() }
    }

    override fun onResume() {
        super.onResume()
        editOtp.setText("")

        handler.removeCallbacks(statusTicker)
        handler.post(statusTicker)
    }

    override fun onPause() {
        // В фоне таймер не работает, чтобы не тратить ресурсы
        handler.removeCallbacks(statusTicker)
        super.onPause()
    }

    // Запрос к приложению-генератору через ContentProvider
    private fun requestActiveOtp(): Bundle? {
        return try {
            contentResolver.call(
                Uri.parse("content://$GENERATOR_AUTHORITY"),
                METHOD_GET_OTP,
                null,
                null
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun updateStatus() {
        val data = requestActiveOtp()

        if (data == null) {
            tvStatus.text = "Генератор не найден на устройстве"
            return
        }

        val code = data.getString(KEY_CODE)
        val expiresAt = data.getLong(KEY_EXPIRES_AT, 0L)
        val remaining = expiresAt - System.currentTimeMillis()

        tvStatus.text = if (code.isNullOrEmpty() || remaining <= 0L) {
            "Активного кода нет"
        } else {
            "Активный код есть, осталось ${(remaining + 999L) / 1000L} с"
        }
    }

    private fun verifyOtp() {
        val entered = editOtp.text.toString().trim()

        if (entered.length != 6 || !entered.all { it.isDigit() }) {
            Toast.makeText(this, "Введите 6 цифр", Toast.LENGTH_SHORT).show()
            return
        }

        val data = requestActiveOtp()

        if (data == null) {
            Toast.makeText(this, "Приложение-генератор недоступно", Toast.LENGTH_SHORT).show()
            return
        }

        val activeCode = data.getString(KEY_CODE)
        val expiresAt = data.getLong(KEY_EXPIRES_AT, 0L)
        val notExpired = System.currentTimeMillis() < expiresAt

        if (!activeCode.isNullOrEmpty() && notExpired && entered == activeCode) {
            startActivity(Intent(this, InfoActivity::class.java))
        } else {
            Toast.makeText(this, "Ключ неверный", Toast.LENGTH_SHORT).show()
        }

        updateStatus()
    }
}