package com.example.project1
import android.animation.*
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
class Logo : AppCompatActivity() {
    private lateinit var textView: TextView
    private lateinit var logoImage: ImageView
    private val handler = Handler(Looper.getMainLooper())
    private var index = 0
    private lateinit var textToShow: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_logo)

        logoImage = findViewById(R.id.imageView)
        textView = findViewById(R.id.textView2)

        textToShow = getString(R.string.project)

        startLogoAnimation()
        startTypingAnimation()

        handler.postDelayed({
            startExitAnimation()
        }, 3500)
    }
    private fun startLogoAnimation() {
        val scaleX = ObjectAnimator.ofFloat(logoImage, "scaleX", 0.2f, 1.2f, 1f)
        val scaleY = ObjectAnimator.ofFloat(logoImage, "scaleY", 0.2f, 1.2f, 1f)
        val alpha = ObjectAnimator.ofFloat(logoImage, "alpha", 0f, 1f)
        val rotateLeft = ObjectAnimator.ofFloat(logoImage, "rotation", 0f, -15f, 10f, 0f)
        val shimmer = ObjectAnimator.ofFloat(logoImage, "alpha", 1f, 0.7f, 1f)
        shimmer.repeatCount = 1
        shimmer.duration = 500
        val set = AnimatorSet()
        set.playTogether(scaleX, scaleY, alpha)
        set.interpolator = OvershootInterpolator()
        set.duration = 1200

        val waveSet = AnimatorSet()
        waveSet.playSequentially(rotateLeft, shimmer)
        waveSet.startDelay = 1300
        waveSet.duration = 1000
        waveSet.interpolator = AccelerateDecelerateInterpolator()

        val fullSet = AnimatorSet()
        fullSet.playSequentially(set, waveSet)
        fullSet.start()
    }

    private fun startTypingAnimation() {
        index = 0
        textView.text = ""

        val typingRunnable = object : Runnable {
            override fun run() {
                if (index < textToShow.length) {
                    textView.text = textToShow.substring(0, index + 1)
                    index++
                    handler.postDelayed(this, 120)
                }
            }
        }
        handler.post(typingRunnable)
    }
    private fun startExitAnimation() {
        val scaleDownX = ObjectAnimator.ofFloat(logoImage, "scaleX", 1f, 0f)
        val scaleDownY = ObjectAnimator.ofFloat(logoImage, "scaleY", 1f, 0f)
        val fadeOut = ObjectAnimator.ofFloat(logoImage, "alpha", 1f, 0f)

        val textFade = ObjectAnimator.ofFloat(textView, "alpha", 1f, 0f)

        val exitSet = AnimatorSet()
        exitSet.playTogether(scaleDownX, scaleDownY, fadeOut, textFade)
        exitSet.duration = 700
        exitSet.interpolator = AccelerateDecelerateInterpolator()

        exitSet.start()

        handler.postDelayed({
            startActivity(Intent(this, Choice::class.java))
            finish()
        }, 800)
    }
}
