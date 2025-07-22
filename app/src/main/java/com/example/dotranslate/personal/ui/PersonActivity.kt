package com.example.dotranslate.personal.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dotranslate.R
import com.example.dotranslate.adapter.SettingsAdapter
import com.example.dotranslate.databinding.ActivityPersonBinding
import com.example.dotranslate.personal.model.SettingItem
import com.example.dotranslate.personal.viewmodel.PersonViewModel
import com.example.dotranslate.utils.StudyTimeManager
import java.io.File


class PersonActivity : AppCompatActivity() {

    private val TAG = "PersonActivity"
    private lateinit var adapter: SettingsAdapter

    private var intent1 : Intent? = null
    private var intent2 : Intent? = null

    private val viewModel: PersonViewModel by viewModels()
    private val binding: ActivityPersonBinding by lazy {
        ActivityPersonBinding.inflate(layoutInflater)
    }

    override fun onResume() {
        super.onResume()
        if (getClockInDays(this) > 0) {
            binding.tvDesc.text = "已打卡 :" + getClockInDays(this).toString() + "天"
        }
        binding.tvPersonCollectNum.text = viewModel.getCollectCount().toString() + "个"
        binding.tvPersonStudyNum.text = StudyTimeManager.getTotalMinutes(this).toString() + "分钟"
        val sp = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val gender = sp.getString("gender", "未选择")
        when (gender) {
            "男" -> binding.ivPersonSex.setImageResource(R.drawable.ic_boy)
            "女" -> binding.ivPersonSex.setImageResource(R.drawable.ic_girl)
            else -> binding.ivPersonSex.setImageResource(R.drawable.ic_unknown)
        }
        val sharedPref = getSharedPreferences("user_profile", Context.MODE_PRIVATE)
        val savedPath = sharedPref.getString("avatar_path", null)
        savedPath?.let {
            val file = File(it)
            val uri = Uri.fromFile(file)
            val uriWithTimestamp = Uri.parse(uri.toString() + "?t=" + System.currentTimeMillis())
            binding.ivPersonPropic.setImageURI(uriWithTimestamp)
        }
        val sp2 = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val savedName = sp2.getString("user_name", "用户122333")
        binding.tvPersonName.text = savedName
        val savedIntro = sp.getString("user_intro", "还没有简介哦")
        binding.tvPersonIntroduce.text = savedIntro
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.personMain) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        this.enableEdgeToEdge()
        intent1 = Intent(this, ClockInActivity::class.java)
        viewModel.init(this)
        initView()
        initListener()
    }

    fun initView() {
        val settingList = viewModel.getSettingList()
        adapter = SettingsAdapter(settingList)
        binding.rvPersonList.adapter = adapter
        binding.rvPersonList.layoutManager = LinearLayoutManager(this)
    }

    fun initListener() {
        binding.ivArrow.setOnClickListener {
            startActivity(intent1)
        }
        adapter.setOnItemClickListener(object : SettingsAdapter.OnItemClickListener {
            override fun onItemClick(item: SettingItem) {
                when (item.text) {
                    "历史查询" -> {
                        Toast.makeText(this@PersonActivity, "请前往首页查看", Toast.LENGTH_SHORT).show()
                    }
                    "我的收藏" -> {
                        Toast.makeText(this@PersonActivity, "请前往收藏页面查看", Toast.LENGTH_SHORT).show()
                    }
                    "设置" -> {
                        intent2 = Intent(this@PersonActivity, SettingActivity::class.java)
                        startActivity(intent2)
                    }
                }
            }
        })
    }

    fun getClockInDays(context: Context): Int {
        val prefs = context.getSharedPreferences("ClockInPrefs", MODE_PRIVATE)
        val allEntries = prefs.all

        var count = 0
        for ((_, value) in allEntries) {
            if (value is Boolean && value as Boolean) {
                count++
            }
        }
        return count
    }
}