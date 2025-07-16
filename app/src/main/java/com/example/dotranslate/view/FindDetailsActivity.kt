package com.example.dotranslate.view

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import com.example.dotranslate.R
import com.example.dotranslate.databinding.ActivityFindDetailBinding
import com.example.dotranslate.model.AppDatabase
import com.example.dotranslate.model.HistoryEntity
import com.example.dotranslate.model.TransModel
import com.example.dotranslate.viewModel.FindDetailsViewModel
import kotlinx.coroutines.launch

class FindDetailsActivity : AppCompatActivity() {
    private val TAG = "FindDetailsActivity"

    private val viewModel: FindDetailsViewModel by viewModels()
    private lateinit var binding: ActivityFindDetailBinding

    private lateinit var db: AppDatabase
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_find_detail)
        ViewCompat.setOnApplyWindowInsetsListener(binding.findMain) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding.findViewModel = viewModel
        binding.lifecycleOwner = this
        db = AppDatabase.getInstance(applicationContext)
        initView()
        initListener()
    }

    private fun initView() {
        val query1 = intent.getStringExtra("query")
        val result1 = intent.getStringExtra("result")

        if (query1 != null && result1 != null) {
            viewModel.setSrcAndDst(query1, result1)
            lifecycleScope.launch {
                val dao = db.historyDao()
                val exists = dao.isQueryExists(query1)
                if (!exists) {
                    dao.insertHistory(HistoryEntity(query = query1, result = result1))
                }
            }
        } else {

        }
    }

    private fun initListener() {

    }
}