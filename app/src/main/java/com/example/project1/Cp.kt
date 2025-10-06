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

class Cp : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private val gson = Gson()
    private var isOldPasswordVisible = false
    private var isNewPasswordVisible = false
    private var isConfirmPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cp)

        prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)

        val etOldPassword = findViewById<EditText>(R.id.etOldPassword)
        val etNewPassword = findViewById<EditText>(R.id.etNewPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)
        val ivOldToggle = findViewById<ImageView>(R.id.ivoldPasswordToggle)
        val ivNewToggle = findViewById<ImageView>(R.id.ivPasswordToggle)
        val ivConfirmToggle = findViewById<ImageView>(R.id.ivConfirmPasswordToggle)

        ivOldToggle.setOnClickListener { togglePasswordVisibility(etOldPassword, ivOldToggle) }
        ivNewToggle.setOnClickListener { togglePasswordVisibility(etNewPassword, ivNewToggle) }
        ivConfirmToggle.setOnClickListener { togglePasswordVisibility(etConfirmPassword, ivConfirmToggle) }

        btnSubmit.setOnClickListener {
            val oldPassword = etOldPassword.text.toString().trim()
            val newPassword = etNewPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            if (etOldPassword.isFocused || oldPassword.isNotEmpty()) {
                if (oldPassword.isEmpty()) {
                    Toast.makeText(this, "Enter your old password", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            if (etNewPassword.isFocused || newPassword.isNotEmpty()) {
                if (newPassword.isEmpty()) {
                    Toast.makeText(this, "Enter your new password", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val passwordPattern = Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*[@#\$%^&+=!]).{8,}$")
                if (!newPassword.matches(passwordPattern)) {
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
                    Toast.makeText(this, "Confirm your new password", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (newPassword != confirmPassword) {
                    Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            val currentEmail = prefs.getString("CURRENT_USER_EMAIL", null) ?: run {
                Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val users = getUsers().toMutableList()
            val currentUser = users.find { it.email.equals(currentEmail, true) } ?: run {
                Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (oldPassword != currentUser.password) {
                Toast.makeText(this, "Old password is incorrect", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            currentUser.password = newPassword
            val updatedUsers = users.map { if (it.email.equals(currentEmail, true)) currentUser else it }
            saveUsers(updatedUsers)

            Toast.makeText(this, "Password changed successfully", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, Signin::class.java))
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

    private fun getUsers(): List<User> {
        val json = prefs.getString("USERS", null)
        return if (json != null) {
            val type = object : TypeToken<List<User>>() {}.type
            gson.fromJson(json, type)
        } else emptyList()
    }

    private fun saveUsers(users: List<User>) {
        val json = gson.toJson(users)
        prefs.edit().putString("USERS", json).apply()
    }
}
