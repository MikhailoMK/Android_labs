package com.example.lab_2

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class Second : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.second_activity)

        val buttonExit = findViewById<Button>(R.id.button_exit)
        buttonExit.setOnClickListener {
            finishAffinity()
        }
    }
}