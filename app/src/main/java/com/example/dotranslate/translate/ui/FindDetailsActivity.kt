package com.example.dotranslate.translate.ui

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dotranslate.R
import com.example.dotranslate.adapter.FindSuggestionAdapter
import com.example.dotranslate.adapter.SuggestionAdapter
import com.example.dotranslate.databinding.ActivityFindDetailBinding
import com.example.dotranslate.translate.model.AppDatabase
import com.example.dotranslate.translate.model.HistoryEntity
import com.example.dotranslate.utils.AnimationUtils.toggleCollectAnimation
import com.example.dotranslate.utils.SPUtil
import com.example.dotranslate.translate.viewmodel.FindDetailsViewModel
import com.example.dotranslate.translate.viewmodel.FindViewModel
import com.example.dotranslate.utils.StudyTimeManager
import kotlinx.coroutines.launch

class FindDetailsActivity : AppCompatActivity() {
    private val TAG = "FindDetailsActivity"

    private val viewModel: FindDetailsViewModel by viewModels()
    private val viewModel2: FindViewModel by viewModels()
    private lateinit var binding: ActivityFindDetailBinding
    private lateinit var collectKey: String
    var isCollected = true
    private lateinit var adapter: FindSuggestionAdapter
    private var query: String? = null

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
        val language = intent.getStringExtra("language") ?: "自动"
        collectKey = query1 + ':' + result1
        if (query1 != null && result1 != null) {
            viewModel.setSrcAndDst(query1, result1)
            lifecycleScope.launch {
                val dao = db.historyDao()
                val exists = dao.isQueryExists(query1)
                if (!exists) {
                    dao.insertHistory(HistoryEntity(query = query1, result = result1))
                }
            }
        }
        initCollectState()
        adapter = FindSuggestionAdapter(emptyList())
        viewModel2.requestSuggestions(query1 ?: "")
        binding.rvFindRelate.adapter = adapter
        binding.rvFindRelate.layoutManager = LinearLayoutManager(this)
        viewModel2.suggestions.observe(this) {
            adapter.updateData(it)
        }
        viewModel2.requestSuggestions(query1 ?: "")

        lifecycleScope.launch {
            val queryList = AppDatabase.getInstance(this@FindDetailsActivity).historyDao().getAllQueries()
            query = queryList.joinToString("，")
            binding.tvTransHistory.text = query
        }
        binding.tvTransDetailsLau.text = language

    }

    private fun initListener() {

        binding.cvDetailCollect.setOnClickListener {
            toggleCollectAnimation(
                imageView = binding.ivDetailCollect,
                textView = binding.tvDetailCollect,
                isCollected = isCollected,
                moveDistance = 110f,
                duration = 300L
            ) { newState ->
                isCollected = newState
                if (isCollected) {
                    SPUtil.saveString(this, "collect_$collectKey", collectKey)
                } else {
                    SPUtil.removeKey(this, "collect_$collectKey")
                }
            }
        }
    }

    private fun initCollectState() {
        isCollected = SPUtil.getString(this, "collect_$collectKey").isNotEmpty()
        updateCollectUI(isCollected, animate = false)
    }

    private fun updateCollectUI(isCollected: Boolean, animate: Boolean) {
        if (!isCollected) {
            binding.ivDetailCollect.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_heart))
            binding.tvDetailCollect.visibility = View.VISIBLE
            binding.tvDetailCollect.alpha = if (animate) 1f else 1f
        } else {
            binding.ivDetailCollect.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_heart_collect))
            binding.tvDetailCollect.visibility = View.GONE
            binding.tvDetailCollect.alpha = if (animate) 0f else 0f
        }
    }

    override fun onResume() {
        super.onResume()
        StudyTimeManager.startStudy(this)
    }

    override fun onStop() {
        super.onStop()
        StudyTimeManager.stopStudy(this)
    }
}