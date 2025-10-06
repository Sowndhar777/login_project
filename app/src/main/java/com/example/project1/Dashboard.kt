package com.example.project1
import User
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
class Dashboard : AppCompatActivity() {
    private lateinit var prefs: SharedPreferences
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)

        val tvUsername = findViewById<TextView>(R.id.tvUsername)
        val tvEmail = findViewById<TextView>(R.id.tvEmail)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        val tvChangePassword = findViewById<TextView>(R.id.tvChangepassword)


        tvChangePassword.setOnClickListener {
            startActivity(Intent(this, Cp::class.java))
        }

        // Fetch currently signed-in user email stored in SharedPreferences
        val currentUserEmail = prefs.getString("CURRENT_USER_EMAIL", null)

        if (currentUserEmail != null) {
            val users = getUsers()
            val user = users.find { it.email == currentUserEmail }

            if (user != null) {
                tvUsername.text = user.name
                tvEmail.text = user.email
            } else {
                // Fallback
                tvUsername.text = "N/A"
                tvEmail.text = "N/A"
            }
        } else {
            // No logged-in user, redirect to Signin
            startActivity(Intent(this, Signin::class.java))
            finish()
        }

        // Logout button
        btnLogout.setOnClickListener {
            prefs.edit().remove("CURRENT_USER_EMAIL").apply()
            startActivity(Intent(this, Signin::class.java))
            finish()
        }
    }

    private fun getUsers(): List<User> {
        val json = prefs.getString("USERS", null)
        return if (json != null) {
            val type = object : TypeToken<List<User>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }
}
