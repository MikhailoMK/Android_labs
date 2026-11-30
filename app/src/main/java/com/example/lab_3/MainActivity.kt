package com.example.lab_3

import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import androidx.fragment.app.replace

class MainActivity : AppCompatActivity() {
    private var currentFragment = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
    }

    fun btnChecker1(view: View) {
        currentFragment = if (currentFragment == 0) 1 else 0
        supportFragmentManager.commit {
            if (currentFragment == 0) {
                replace<FirstFragment>(R.id.fragmentContainerView)
            } else {
                replace<SecondFragment>(R.id.fragmentContainerView)
            }
        }
    }

    fun btnChecker2(view: View) {
        currentFragment = if (currentFragment == 0) 1 else 0
        supportFragmentManager.commit {
            if (currentFragment == 0) {
                replace<FirstFragment>(R.id.fragmentContainerView)
            } else {
                replace<SecondFragment>(R.id.fragmentContainerView)
            }
        }
    }
}