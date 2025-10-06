package com.example.project1

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2

class TutorialActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var slideAdapter: SlideAdapter
    private lateinit var layoutIndicators: LinearLayout

    private val handler = Handler(Looper.getMainLooper())
    private val slideDelay: Long = 1500 // 1.5s

    private val images = listOf(
        R.drawable.tutorial_1,
        R.drawable.tutorial_2,
        R.drawable.tutorial_3,
        R.drawable.tutorial_4
    )

    private val autoSlideRunnable = object : Runnable {
        override fun run() {
            val nextItem = (viewPager.currentItem + 1) % images.size
            viewPager.setCurrentItem(nextItem, true)
            handler.postDelayed(this, slideDelay)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tutorial)

        viewPager = findViewById(R.id.viewPager)
        layoutIndicators = findViewById(R.id.layoutIndicators)

        slideAdapter = SlideAdapter(images)
        viewPager.adapter = slideAdapter

        // 🔥 Cube Rotation Transformer
        viewPager.setPageTransformer { page, position ->
            page.cameraDistance = 20000f
            when {
                position < -1 -> page.alpha = 0f
                position <= 0 -> {
                    page.alpha = 1f
                    page.pivotX = page.width.toFloat()
                    page.rotationY = 90 * kotlin.math.abs(position)
                }
                position <= 1 -> {
                    page.alpha = 1f
                    page.pivotX = 0f
                    page.rotationY = -90 * kotlin.math.abs(position)
                }
                else -> page.alpha = 0f
            }
        }

        setupIndicators(images.size)
        setCurrentIndicator(0)

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                setCurrentIndicator(position)

                // If last slide, go to Signup after delay
                if (position == images.lastIndex) {
                    handler.postDelayed({
                        startActivity(Intent(this@TutorialActivity, Signup::class.java))
                        finish()
                    }, 2000)
                }
            }
        })
    }

    private fun setupIndicators(count: Int) {
        val indicators = arrayOfNulls<ImageView>(count)
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(16, 0, 16, 0)

        for (i in indicators.indices) {
            indicators[i] = ImageView(this).apply {
                setImageResource(R.drawable.dot_inactive)
                layoutParams = params
            }
            layoutIndicators.addView(indicators[i])
        }
    }

    private fun setCurrentIndicator(index: Int) {
        val childCount = layoutIndicators.childCount
        for (i in 0 until childCount) {
            val imageView = layoutIndicators.getChildAt(i) as ImageView
            if (i == index) {
                imageView.setImageResource(R.drawable.dot_active)
            } else {
                imageView.setImageResource(R.drawable.dot_inactive)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        handler.postDelayed(autoSlideRunnable, slideDelay)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(autoSlideRunnable)
    }
}
