package com.example.project1
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.widget.Button
class Choice : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_choice)
        val btnSignIn = findViewById<Button>(R.id.button)
        val btnSignUp = findViewById<Button>(R.id.button2)
        btnSignIn.setOnClickListener {
            startActivity(Intent(this, Signin::class.java))
        }
        btnSignUp.setOnClickListener {
            startActivity(Intent(this, TutorialActivity::class.java))
        }
    }
}
