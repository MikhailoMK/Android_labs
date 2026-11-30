package com.example.lab_4

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class Activity2 : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_2)

        val textView1 = findViewById<TextView>(R.id.textFromMain)
        val textView2 = findViewById<TextView>(R.id.textFromMain2)

        textView1.text = intent.getStringExtra("text")
        textView2.text = intent.getStringExtra("text2")
    }

    fun btnChanger(view: View) {
        val editText = findViewById<EditText>(R.id.plainText2)
        val intent = Intent()
        intent.putExtra("textFromAct2", editText.text.toString())
        editText.text.clear()
        setResult(Activity.RESULT_OK, intent)
        finish()
    }

    fun exitApp(view: View) {
        findViewById<EditText>(R.id.plainText2).text.clear()
        finish()
    }
}
