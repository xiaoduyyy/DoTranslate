package com.example.dotranslate.view

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import com.example.dotranslate.R
import com.example.dotranslate.databinding.ActivityArticleDetailBinding
import com.example.dotranslate.model.AppDatabase
import com.example.dotranslate.viewModel.ArticleDetailViewModel
import com.google.android.material.appbar.AppBarLayout

class ArticleDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityArticleDetailBinding
    private val viewModel: ArticleDetailViewModel by viewModels()
    private var title: String? = null
    private var background: Int? = null
    private var contentEn: String? = null
    private var contentZh: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_article_detail)
        ViewCompat.setOnApplyWindowInsetsListener(binding.articleMain) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding.article = viewModel
        binding.lifecycleOwner = this

        initView()
        initListener()
    }

    fun initView() {
        title = intent.getStringExtra("title")
        background = intent.getIntExtra("coverResId", 0)
        contentEn = intent.getStringExtra("contentEn")
        contentZh = intent.getStringExtra("contentZh")
        binding.apply {
            ivArticleDetailBac.setImageResource(background!!)
            ctlArticleTitle.title = title
            tvArticleDetailTitle.text = title
            tvArticleDetailContentEn.text = contentEn
            tvArticleDetailContentZh.text = contentZh
        }
    }

    fun initListener() {
        binding.ablArticleDetail.addOnOffsetChangedListener(AppBarLayout.OnOffsetChangedListener { appBarLayout, verticalOffset ->
            val totalScrollRange = appBarLayout.totalScrollRange

            when {
                verticalOffset == 0 -> {
                    binding.ivArticleDetailBack.setImageResource(R.drawable.ic_back)
                    // 完全展开
                    binding.ctlArticleTitle.title = " "
                }

                Math.abs(verticalOffset) >= totalScrollRange -> {
                    // 完全收起
                    binding.ivArticleDetailBack.setImageResource(R.drawable.ic_back_white)
                    binding.ctlArticleTitle.title = title
                }

                else -> {
                    // 中间状态
                    binding.ctlArticleTitle.title = " "
                }
            }
        })
    }

}