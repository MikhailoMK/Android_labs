package com.example.lab_5

import android.content.Context
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.InputStreamReader

class SecretActivity : AppCompatActivity() {

    private lateinit var etFileContent: EditText
    private lateinit var btnWrite: Button
    private lateinit var btnRead: Button
    private lateinit var tvOutput: TextView
    private lateinit var btnBack: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_secret)

        etFileContent = findViewById(R.id.etFileContent)
        btnWrite = findViewById(R.id.btnWrite)
        btnRead = findViewById(R.id.btnRead)
        tvOutput = findViewById(R.id.tvOutput)
        btnBack = findViewById(R.id.btnBack)

        tvOutput.movementMethod = ScrollingMovementMethod()

        btnWrite.setOnClickListener {
            val content = etFileContent.text.toString()
            openFileOutput("test.txt", Context.MODE_PRIVATE).use {
                it.write(content.toByteArray())
            }
            Toast.makeText(this, "Данные записаны в файл", Toast.LENGTH_SHORT).show()
        }

        btnRead.setOnClickListener {
            try {
                openFileInput("test.txt").use { fileInputStream ->
                    val reader = InputStreamReader(fileInputStream)
                    val buffer = BufferedReader(reader)
                    tvOutput.text = buffer.readText()
                }
            } catch (e: Exception) {
                tvOutput.text = "Файл пуст или еще не создан"
            }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}