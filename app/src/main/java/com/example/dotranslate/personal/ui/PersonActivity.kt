package com.example.dotranslate.personal.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dotranslate.adapter.SettingsAdapter
import com.example.dotranslate.databinding.ActivityPersonBinding
import com.example.dotranslate.personal.viewmodel.PersonViewModel

class PersonActivity : AppCompatActivity() {

    private val TAG = "PersonActivity"
    private lateinit var adapter: SettingsAdapter

    private val viewModel: PersonViewModel by viewModels()
    private val binding: ActivityPersonBinding by lazy {
        ActivityPersonBinding.inflate(layoutInflater)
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

    }
}