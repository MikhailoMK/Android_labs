package com.example.lab_2

import android.content.Intent
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.EditText
import android.widget.Toast

class MainActivity : AppCompatActivity() {
    private lateinit var username: EditText
    private lateinit var password: EditText
    private lateinit var pin: EditText
    private lateinit var login: Button
    private lateinit var loginLocked: TextView
    private lateinit var attempts: TextView
    private lateinit var numberOfAttempts: TextView

    private var numberOfRemainingLoginAttempts = 3

    private val correctLogin = "admin"
    private val correctPassword = "admin"
    private val correctPin = "1234"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        username = findViewById(R.id.edit_user)
        password = findViewById(R.id.edit_password)
        pin = findViewById(R.id.edit_pin)
        login = findViewById(R.id.button_login)
        loginLocked = findViewById(R.id.login_locked)
        attempts = findViewById(R.id.attempts)
        numberOfAttempts = findViewById(R.id.number_of_attempts)

        numberOfAttempts.text = numberOfRemainingLoginAttempts.toString()
    }

    fun Login(view: View) {
        val loginText = username.text.toString()
        val passwordText = password.text.toString()
        val pinText = pin.text.toString()

        if (loginText.isEmpty() || passwordText.isEmpty() || pinText.isEmpty()) {
            Toast.makeText(applicationContext, "Заполните все поля!", Toast.LENGTH_SHORT).show()
            return
        }

        if (loginText == correctLogin && passwordText == correctPassword && pinText == correctPin) {
            Toast.makeText(applicationContext, "Вход выполнен!", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, Second::class.java)
            startActivity(intent)
        } else {
            Toast.makeText(applicationContext, "Неправильные данные!", Toast.LENGTH_SHORT).show()
            numberOfRemainingLoginAttempts--

            attempts.visibility = View.VISIBLE
            numberOfAttempts.visibility = View.VISIBLE
            numberOfAttempts.text = numberOfRemainingLoginAttempts.toString()

            if (numberOfRemainingLoginAttempts == 0) {
                login.isEnabled = false
                loginLocked.visibility = View.VISIBLE
                loginLocked.setBackgroundColor(Color.RED)
                loginLocked.text = "Вход заблокирован!!!"
            }
        }
    }
}