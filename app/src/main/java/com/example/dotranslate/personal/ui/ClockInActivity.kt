package com.example.dotranslate.personal.ui

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.dotranslate.R
import com.example.dotranslate.databinding.ActivityClockBinding
import com.example.dotranslate.personal.model.DateItem
import com.example.dotranslate.personal.viewmodel.ClockInViewModel
import com.example.dotranslate.utils.AnimationUtils.flipMaterialCard
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale


class ClockInActivity : AppCompatActivity() {
    private val TAG = "ClockInActivity"

    private val viewModel: ClockInViewModel by viewModels()
    private val binding: ActivityClockBinding by lazy {
        ActivityClockBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.clockMain) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        this.enableEdgeToEdge()
        initView()
        initListener()
    }

    fun initView() {
        val random = (0..3).random()
        when (random) {
            0 -> binding.ivClockBac.setImageResource(R.drawable.clock_pic1)
            1 -> binding.ivClockBac.setImageResource(R.drawable.clock_pic2)
            2 -> binding.ivClockBac.setImageResource(R.drawable.clock_pic3)
            3 -> binding.ivClockBac.setImageResource(R.drawable.clock_pic4)
        }
        val calendar = Calendar.getInstance()
        val year = calendar[Calendar.YEAR]
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

        val weekStr = when (dayOfWeek) {
            Calendar.SUNDAY -> "星期日"
            Calendar.MONDAY -> "星期一"
            Calendar.TUESDAY -> "星期二"
            Calendar.WEDNESDAY -> "星期三"
            Calendar.THURSDAY -> "星期四"
            Calendar.FRIDAY -> "星期五"
            Calendar.SATURDAY -> "星期六"
            else -> ""
        }

        val monthStr = when (month) {
            1 -> "一月"
            2 -> "二月"
            3 -> "三月"
            4 -> "四月"
            5 -> "五月"
            6 -> "六月"
            7 -> "七月"
            8 -> "八月"
            9 -> "九月"
            10 -> "十月"
            11 -> "十一月"
            12 -> "十二月"
            else -> ""
        }

        binding.date = DateItem(monthStr, weekStr, day.toString())
        binding.tvClockText.text = year.toString() + "." + month.toString()
        if (hasClockedInToday(this)) {
            binding.clClock1.visibility = View.GONE
            binding.clClock2.visibility = View.VISIBLE
        }
    }

    fun initListener() {
        binding.ivClockImage1.setOnClickListener {
            flipMaterialCard(
                front = binding.clClock1,
                back = binding.clClock2,
                card = binding.mcvClock
            )
            if (!hasClockedInToday(this)) {
                saveClockInToday(this)
                Log.d(TAG, "打卡啦啦啦啦啦啦")
            }
        }
    }

    fun saveClockInToday(context: Context) {
        val prefs = context.getSharedPreferences("ClockInPrefs", MODE_PRIVATE)
        val editor = prefs.edit()

        val today: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        editor.putBoolean(today, true)
        editor.apply()
    }

    fun hasClockedInToday(context: Context): Boolean {
        val prefs = context.getSharedPreferences("ClockInPrefs", MODE_PRIVATE)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        return prefs.getBoolean(today, false)
    }
}