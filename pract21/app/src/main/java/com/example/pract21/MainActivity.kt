package com.example.pract21

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.fragment.app.Fragment
import com.example.pract21.ContactListFragment
import com.example.pract21.LoginFragment
import com.google.gson.Gson


class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE)
        val currentUser = prefs.getString("current_user", null)

        val fragment: Fragment = if (currentUser.isNullOrEmpty()) {
            LoginFragment()
        } else {
            ContactListFragment()
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}