package com.example.lab_4

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val textView = findViewById<TextView>(R.id.textFromAct2)
        val intent = intent
        if (intent != null) {
            val text = intent.getStringExtra("textFromAct2")
            textView.text = text
        }
    }

    fun changeAct(view: View) {
        val editText1 = findViewById<EditText>(R.id.plainText1)
        val editText2 = findViewById<EditText>(R.id.plainText1b)

        val intent = Intent(this, Activity2::class.java)
        intent.putExtra("text", editText1.text.toString())
        intent.putExtra("text2", editText2.text.toString())

        editText1.text.clear()
        editText2.text.clear()

        startActivityForResult(intent, 1)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            val text = data.getStringExtra("textFromAct2")
            findViewById<TextView>(R.id.textFromAct2).text = text
        }
    }
}
