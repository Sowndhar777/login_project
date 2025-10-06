package com.example.project1

import User
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Fp : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fp)

        prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)

        val etMail = findViewById<EditText>(R.id.mail)
        val etOtp = findViewById<EditText>(R.id.etOtp)
        val etNewPassword = findViewById<EditText>(R.id.etNewPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val layoutNewPassword = findViewById<View>(R.id.layoutNewPassword)
        val layoutConfirmPassword = findViewById<View>(R.id.layoutConfirmPassword)
        val btnSendOtp = findViewById<Button>(R.id.btnSendOtp)
        val ivNewPasswordToggle = findViewById<ImageView>(R.id.ivNewPasswordToggle)
        val ivConfirmPasswordToggle = findViewById<ImageView>(R.id.ivConfirmPasswordToggle)

        var isOtpSent = false
        var isOtpVerified = false
        var userEmail: String? = null

        ivNewPasswordToggle.setOnClickListener { togglePasswordVisibility(etNewPassword, ivNewPasswordToggle) }
        ivConfirmPasswordToggle.setOnClickListener { togglePasswordVisibility(etConfirmPassword, ivConfirmPasswordToggle) }

        btnSendOtp.setOnClickListener {
            val email = etMail.text.toString().trim()
            val enteredOtp = etOtp.text.toString().trim()
            val newPassword = etNewPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            val passwordPattern = Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#\$%^&*+=?-]).{8,}$")

            // Step 1: Send OTP
            if (!isOtpSent) {
                if (etMail.isFocused || email.isNotEmpty()) {
                    if (email.isEmpty()) { Toast.makeText(this,"Enter your mail ID",Toast.LENGTH_SHORT).show(); return@setOnClickListener }
                    if (!email.contains("@")) { Toast.makeText(this,"Enter valid email",Toast.LENGTH_SHORT).show(); return@setOnClickListener }
                }

                val users = getUsers()
                if (!users.any { it.email.equals(email,true) }) {
                    Toast.makeText(this,"Email not registered",Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                Toast.makeText(this,"OTP sent to $email",Toast.LENGTH_SHORT).show()
                etOtp.visibility = View.VISIBLE
                btnSendOtp.text = "Verify OTP"
                isOtpSent = true
                userEmail = email
                etMail.isEnabled = false
                return@setOnClickListener
            }

            // Step 2: Verify OTP
            if (isOtpSent && !isOtpVerified) {
                if (etOtp.isFocused || enteredOtp.isNotEmpty()) {
                    if (enteredOtp.isEmpty()) { Toast.makeText(this,"Enter the OTP",Toast.LENGTH_SHORT).show(); return@setOnClickListener }
                    if (enteredOtp != "1234") { Toast.makeText(this,"Invalid OTP",Toast.LENGTH_SHORT).show(); return@setOnClickListener }
                }
                Toast.makeText(this,"OTP Verified!",Toast.LENGTH_SHORT).show()
                layoutNewPassword.visibility = View.VISIBLE
                layoutConfirmPassword.visibility = View.VISIBLE
                btnSendOtp.text = "Reset Password"
                isOtpVerified = true
                return@setOnClickListener
            }

            // Step 3: Reset Password
            if (isOtpVerified) {
                if (etNewPassword.isFocused || newPassword.isNotEmpty()) {
                    if (newPassword.isEmpty()) { Toast.makeText(this,"Enter new password",Toast.LENGTH_SHORT).show(); return@setOnClickListener }
                    if (!newPassword.matches(passwordPattern)) {
                        Toast.makeText(this,"Password must be at least 8 chars, 1 uppercase, 1 lowercase, 1 special char",Toast.LENGTH_LONG).show(); return@setOnClickListener
                    }
                }

                if (etConfirmPassword.isFocused || confirmPassword.isNotEmpty()) {
                    if (confirmPassword.isEmpty()) { Toast.makeText(this,"Enter confirm password",Toast.LENGTH_SHORT).show(); return@setOnClickListener }
                    if (newPassword != confirmPassword) { Toast.makeText(this,"Passwords do not match",Toast.LENGTH_SHORT).show(); return@setOnClickListener }
                }

                userEmail?.let {
                    val users = getUsers().toMutableList()
                    val index = users.indexOfFirst { u -> u.email.equals(it,true) }
                    if (index != -1) {
                        users[index] = users[index].copy(password = newPassword)
                        saveUsers(users)
                        Toast.makeText(this,"Password reset successful!",Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, Signin::class.java))
                        finish()
                    }
                }
            }
        }
    }

    private fun togglePasswordVisibility(editText: EditText, toggleIcon: ImageView) {
        if (editText.inputType == InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD) {
            editText.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            toggleIcon.setImageResource(R.drawable.view)
        } else {
            editText.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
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
        prefs.edit().putString("USERS", gson.toJson(users)).apply()
    }
}
