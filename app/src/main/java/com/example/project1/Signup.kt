package com.example.project1

import User
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Signup : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private val gson = Gson()

    private var isPasswordVisible = false
    private var isConfirmPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)

        val etName = findViewById<EditText>(R.id.Username)
        val etEmail = findViewById<EditText>(R.id.mail)
        val etPassword = findViewById<EditText>(R.id.passwordEditText)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val btnSignup = findViewById<Button>(R.id.button)
        val tvForgotPassword = findViewById<TextView>(R.id.tvForgotPassword)
        val tvSignIn = findViewById<TextView>(R.id.tvSignIn)
        val ivPasswordToggle = findViewById<ImageView>(R.id.ivPasswordToggle)
        val ivConfirmPasswordToggle = findViewById<ImageView>(R.id.ivConfirmPasswordToggle)

        ivPasswordToggle.setImageResource(R.drawable.hide)
        ivConfirmPasswordToggle.setImageResource(R.drawable.hide)

        ivPasswordToggle.setOnClickListener { togglePasswordVisibility(etPassword, ivPasswordToggle) }
        ivConfirmPasswordToggle.setOnClickListener { togglePasswordVisibility(etConfirmPassword, ivConfirmPasswordToggle) }

        tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, Fp::class.java))
        }

        tvSignIn.setOnClickListener {
            startActivity(Intent(this, Signin::class.java))
            finish()
        }

        btnSignup.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            val passwordPattern = Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*[@#\$%^&+=!]).{8,}$")

            // ✅ Field-specific validation
            if (etName.isFocused || name.isNotEmpty()) {
                if (name.isEmpty()) {
                    Toast.makeText(this, "Enter Username", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (name.length < 3) {
                    Toast.makeText(this, "Username must be at least 3 characters", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            if (etEmail.isFocused || email.isNotEmpty()) {
                if (email.isEmpty()) {
                    Toast.makeText(this, "Enter Email", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (!isValidEmail(email)) {
                    Toast.makeText(this, "Invalid Email ID", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            if (etPassword.isFocused || password.isNotEmpty()) {
                if (password.isEmpty()) {
                    Toast.makeText(this, "Enter Password", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (!password.matches(passwordPattern)) {
                    Toast.makeText(
                        this,
                        "Password must be at least 8 chars, 1 uppercase, 1 lowercase, 1 special char",
                        Toast.LENGTH_LONG
                    ).show()
                    return@setOnClickListener
                }
            }

            if (etConfirmPassword.isFocused || confirmPassword.isNotEmpty()) {
                if (confirmPassword.isEmpty()) {
                    Toast.makeText(this, "Enter Confirm Password", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (password != confirmPassword) {
                    Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            // ✅ If all validations passed
            val users = getUsers().toMutableList()
            if (users.any { it.email.equals(email, ignoreCase = true) }) {
                Toast.makeText(this, "Email already registered", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newUser = User(name, email, password)
            users.add(newUser)

            prefs.edit {
                val json = gson.toJson(users)
                putString("USERS", json)
                putString("CURRENT_USER_EMAIL", email)
            }

            Toast.makeText(this, "Account Created Successfully", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, Dashboard::class.java))
            finish()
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
