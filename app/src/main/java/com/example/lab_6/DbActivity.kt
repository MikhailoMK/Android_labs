package com.example.lab_6

import android.content.ContentValues
import android.content.Context
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DbActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etSurname: EditText
    private lateinit var tvOutput: TextView
    private lateinit var tvExtra: TextView
    private lateinit var etExtra: EditText
    private lateinit var etNewPassword: EditText
    private lateinit var dbHelper: DbHelper
    private val contentValues = ContentValues()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        setContentView(R.layout.activity_db)

        etName = findViewById(R.id.etName)
        etSurname = findViewById(R.id.etSurname)
        tvOutput = findViewById(R.id.tvOutput)
        tvExtra = findViewById(R.id.tvExtra)
        etExtra = findViewById(R.id.etExtra)
        etNewPassword = findViewById(R.id.etNewPassword)
        dbHelper = DbHelper(applicationContext)

        // Доп. 1: прокрутка текста в TextView
        tvOutput.movementMethod = ScrollingMovementMethod()

        val prefs = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)

        // Доп. 3: восстановление сохранённого значения после перезапуска
        tvExtra.text = "Сохранённое значение: " + (prefs.getString("extra_value", "") ?: "")

        findViewById<Button>(R.id.btnWrite).setOnClickListener { write() }
        findViewById<Button>(R.id.btnRead).setOnClickListener { read() }
        findViewById<Button>(R.id.btnClear).setOnClickListener { clear() }

        // Доп. 3: сохранение доп. поля в SharedPreferences
        findViewById<Button>(R.id.btnSaveExtra).setOnClickListener {
            val value = etExtra.text.toString()
            prefs.edit().putString("extra_value", value).apply()
            tvExtra.text = "Сохранённое значение: $value"
            Toast.makeText(this, "Значение сохранено", Toast.LENGTH_SHORT).show()
        }

        // Доп. 4: смена пароля через SharedPreferences
        findViewById<Button>(R.id.btnChangePassword).setOnClickListener {
            val newPass = etNewPassword.text.toString()
            if (newPass.isEmpty()) {
                Toast.makeText(this, "Введите новый пароль", Toast.LENGTH_SHORT).show()
            } else {
                prefs.edit().putString("db_password", newPass).apply()
                etNewPassword.text.clear()
                Toast.makeText(this, "Пароль изменён", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun write() {
        val name = etName.text.toString()
        val surname = etSurname.text.toString()
        if (name.isEmpty() || surname.isEmpty()) {
            Toast.makeText(this, "Заполните оба поля", Toast.LENGTH_SHORT).show()
            return
        }
        val db = dbHelper.writableDatabase
        contentValues.clear()
        contentValues.put(DbHelper.KEY_NAME, name)
        contentValues.put(DbHelper.KEY_SURNAME, surname)
        db.insert(DbHelper.TABLE_PEOPLE, null, contentValues)
        dbHelper.close()
        etName.text.clear()
        etSurname.text.clear()
        Toast.makeText(this, "Запись добавлена", Toast.LENGTH_SHORT).show()
    }

    private fun read() {
        val db = dbHelper.readableDatabase
        val cursor = db.query(DbHelper.TABLE_PEOPLE, null, null, null, null, null, null)
        if (cursor.count == 0) {
            tvOutput.text = "База данных пуста"
        } else {
            val sb = StringBuilder()
            while (cursor.moveToNext()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(DbHelper.KEY_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.KEY_NAME))
                val surname = cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.KEY_SURNAME))
                sb.append("$id | $name | $surname\n")
            }
            tvOutput.text = sb.toString()
        }
        cursor.close()
        dbHelper.close()
    }

    private fun clear() {
        val db = dbHelper.writableDatabase
        db.delete(DbHelper.TABLE_PEOPLE, null, null)
        dbHelper.close()
        tvOutput.text = "База данных очищена"
        Toast.makeText(this, "БД очищена", Toast.LENGTH_SHORT).show()
    }
}