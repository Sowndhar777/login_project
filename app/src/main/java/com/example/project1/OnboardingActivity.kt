package com.example.project1

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2

class OnboardingActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var adapter: SlideAdapter
    private lateinit var dotsLayout: LinearLayout
    private lateinit var dots: Array<ImageView?>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        viewPager = findViewById(R.id.viewPager)
        dotsLayout = findViewById(R.id.layoutDots)

        // Tutorial images
        val images = listOf(
            R.drawable.tutorial_1,
            R.drawable.tutorial_2,
            R.drawable.tutorial_3,
            R.drawable.tutorial_4,
            R.drawable.tutorial_5
        )

        adapter = SlideAdapter(images)
        viewPager.adapter = adapter

        // Add dots indicators
        addDotsIndicator(0)

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                addDotsIndicator(position)
            }
        })
    }

    private fun addDotsIndicator(currentPosition: Int) {
        dotsLayout.removeAllViews()
        dots = Array(adapter.itemCount) { null }

        for (i in dots.indices) {
            dots[i] = ImageView(this)
            dots[i]?.setImageResource(
                if (i == currentPosition) R.drawable.dot_active else R.drawable.dot_inactive
            )

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(8, 0, 8, 0)
            dotsLayout.addView(dots[i], params)
        }
    }
}
