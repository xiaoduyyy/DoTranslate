package com.example.dotranslate

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.dotranslate.adapter.MainViewPagerAdapter
import com.example.dotranslate.collect.ui.CollectFragment
import com.example.dotranslate.databinding.ActivityMainBinding
import com.example.dotranslate.personal.ui.PersonActivity
import com.example.dotranslate.study.ui.StudyFragment
import com.example.dotranslate.translate.ui.TransFragment


class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()
    private lateinit var binding: ActivityMainBinding
    val fragmentList: MutableList<Fragment> = mutableListOf(
        TransFragment(), CollectFragment(), StudyFragment()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding.mainViewModel = viewModel
        binding.lifecycleOwner = this

        initView()
        initListener()
    }

    fun initView() {
        binding.vp2Main.adapter = MainViewPagerAdapter(this, fragmentList)
    }

    fun initListener() {
        binding.tvTrans.setOnClickListener {
            pageSelceted(0)
            pageTextSet(0)
        }
        binding.tvCollect.setOnClickListener {
            pageSelceted(1)
            pageTextSet(1)
        }
        binding.tvStudy.setOnClickListener {
            pageSelceted(2)
            pageTextSet(2)
        }
        binding.vp2Main.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                pageTextSet(position)
            }
        })
        binding.ivMainPerson.setOnClickListener {
            val intent = Intent(this, PersonActivity::class.java)
            startActivity(intent)
        }
    }

    //设置页面
    fun pageSelceted(page: Int) {
        binding.vp2Main.currentItem = page
    }

    fun pageTextSet(page: Int) {
        fun applyScale(view: View, targetScale: Float) {
            val animatorX = ObjectAnimator.ofFloat(view, "scaleX", view.scaleX, targetScale)
            val animatorY = ObjectAnimator.ofFloat(view, "scaleY", view.scaleY, targetScale)
            AnimatorSet().apply {
                playTogether(animatorX, animatorY)
                duration = 200
                start()
            }
        }

        when (page) {
            0 -> {
                binding.tvTrans.apply {
                    textSize = 30f
                    setTextColor(ContextCompat.getColor(context, R.color.black))
                    typeface = ResourcesCompat.getFont(context, R.font.xrzt)
                    applyScale(this, 1.15f)
                }
                binding.tvCollect.apply {
                    textSize = 25f
                    setTextColor(ContextCompat.getColor(context, R.color.gray))
                    typeface = null
                    applyScale(this, 1.0f)
                }
                binding.tvStudy.apply {
                    textSize = 25f
                    setTextColor(ContextCompat.getColor(context, R.color.gray))
                    typeface = null
                    applyScale(this, 1.0f)
                }
                binding.ivWave1.visibility = View.VISIBLE
                binding.ivWave2.visibility = View.INVISIBLE
                binding.ivWave3.visibility = View.INVISIBLE
                binding.main.setBackgroundResource(R.drawable.bg_sky_breeze)
            }

            1 -> {
                binding.tvCollect.apply {
                    textSize = 30f
                    setTextColor(ContextCompat.getColor(context, R.color.black))
                    typeface = ResourcesCompat.getFont(context, R.font.xrzt)
                    applyScale(this, 1.15f)
                }
                binding.tvTrans.apply {
                    textSize = 25f
                    setTextColor(ContextCompat.getColor(context, R.color.gray))
                    typeface = null
                    applyScale(this, 1.0f)
                }
                binding.tvStudy.apply {
                    textSize = 25f
                    setTextColor(ContextCompat.getColor(context, R.color.gray))
                    typeface = null
                    applyScale(this, 1.0f)
                }
                binding.ivWave1.visibility = View.INVISIBLE
                binding.ivWave2.visibility = View.VISIBLE
                binding.ivWave3.visibility = View.INVISIBLE
                binding.main.setBackgroundResource(R.color.white)
            }

            2 -> {
                binding.tvStudy.apply {
                    textSize = 30f
                    setTextColor(ContextCompat.getColor(context, R.color.black))
                    typeface = ResourcesCompat.getFont(context, R.font.xrzt)
                    applyScale(this, 1.15f)
                }
                binding.tvTrans.apply {
                    textSize = 25f
                    setTextColor(ContextCompat.getColor(context, R.color.gray))
                    typeface = null
                    applyScale(this, 1.0f)
                }
                binding.tvCollect.apply {
                    textSize = 25f
                    setTextColor(ContextCompat.getColor(context, R.color.gray))
                    typeface = null
                    applyScale(this, 1.0f)
                }
                binding.ivWave1.visibility = View.INVISIBLE
                binding.ivWave2.visibility = View.INVISIBLE
                binding.ivWave3.visibility = View.VISIBLE
                binding.main.setBackgroundResource(R.drawable.bg_sky_breeze)
            }
        }
    }


}