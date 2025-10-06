package com.example.project1
import User
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Signin : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private val gson = Gson()
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signin)

        prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnSignIn = findViewById<Button>(R.id.button)
        val backButton = findViewById<Button>(R.id.backButton)
        val tvForgotPassword = findViewById<TextView>(R.id.tvForgotPassword)
        val tvSignIn = findViewById<TextView>(R.id.tvSignIn)
        val ivPasswordToggle = findViewById<ImageView>(R.id.ivPasswordToggle)

        backButton.setOnClickListener {
            startActivity(Intent(this, Choice::class.java))
            finish()
        }

        ivPasswordToggle.setImageResource(R.drawable.hide)
        ivPasswordToggle.setOnClickListener {
            togglePasswordVisibility(etPassword, ivPasswordToggle)
        }

        btnSignIn.setOnClickListener {
            val email = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            // Field-specific validation
            if (etUsername.isFocused || email.isNotEmpty()) {
                if (email.isEmpty()) {
                    Toast.makeText(this, "Enter your mail ID", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (!isValidEmail(email)) {
                    Toast.makeText(this, "Invalid Email ID", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            if (etPassword.isFocused || password.isNotEmpty()) {
                if (password.isEmpty()) {
                    Toast.makeText(this, "Enter your password", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (!isPasswordStrong(password)) {
                    Toast.makeText(
                        this,
                        "Password must be at least 8 chars, 1 uppercase, 1 lowercase, 1 special char",
                        Toast.LENGTH_LONG
                    ).show()
                    return@setOnClickListener
                }
            }

            val users = getUsers()
            val matchedUser = users.find { it.email.equals(email, ignoreCase = true) && it.password == password }

            if (matchedUser != null) {
                prefs.edit().putString("CURRENT_USER_EMAIL", matchedUser.email).apply()
                Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, Dashboard::class.java))
                finish()
            } else {
                val emailExists = users.any { it.email.equals(email, ignoreCase = true) }
                val passwordExists = users.any { it.password == password }

                when {
                    emailExists -> Toast.makeText(this, "Incorrect password. Try again.", Toast.LENGTH_SHORT).show()
                    passwordExists -> Toast.makeText(this, "Please enter your valid email ID", Toast.LENGTH_SHORT).show()
                    else -> {
                        Toast.makeText(this, "Email not registered. Please signup.", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, Signup::class.java))
                    }
                }
            }
        }

        tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, Fp::class.java))
        }

        tvSignIn.setOnClickListener {
            startActivity(Intent(this, Signup::class.java))
        }
    }

    private fun togglePasswordVisibility(editText: EditText, toggleIcon: ImageView) {
        if (editText.transformationMethod is PasswordTransformationMethod) {
            editText.transformationMethod = HideReturnsTransformationMethod.getInstance()
            toggleIcon.setImageResource(R.drawable.view)
        } else {
            editText.transformationMethod = PasswordTransformationMethod.getInstance()
            toggleIcon.setImageResource(R.drawable.hide)
        }
        editText.setSelection(editText.text.length)
    }

    private fun isPasswordStrong(password: String): Boolean {
        val regex = Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*[@#\$%^&+=!]).{8,}$")
        return regex.containsMatchIn(password)
    }

    private fun isValidEmail(email: String): Boolean {
        val validDomains = listOf("gmail.com", "co.in", "ac.in")
        if (email.any { it.isUpperCase() }) return false
        val parts = email.split("@")
        if (parts.size != 2) return false
        return validDomains.any { parts[1].endsWith(it) }
    }

    private fun getUsers(): List<User> {
        val json = prefs.getString("USERS", null)
        return if (json != null) {
            val type = object : TypeToken<List<User>>() {}.type
            gson.fromJson(json, type)
        } else emptyList()
    }
}
