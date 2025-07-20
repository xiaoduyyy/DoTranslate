package com.example.dotranslate.study.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dotranslate.R
import com.example.dotranslate.adapter.ArticleAdapter
import com.example.dotranslate.adapter.VideoAdapter
import com.example.dotranslate.databinding.FragmentStudyBinding
import com.example.dotranslate.study.model.ArticleItem
import com.example.dotranslate.study.model.VideoItem
import com.example.dotranslate.study.viewmodel.StudyViewModel

class StudyFragment : Fragment() {

    private val TAG = "StudyFragment"
    private lateinit var binding: FragmentStudyBinding
    private val viewModel: StudyViewModel by viewModels()
    private lateinit var adapter1: VideoAdapter
    private lateinit var adapter2: ArticleAdapter
    private lateinit var intent1: Intent
    private lateinit var intent2: Intent

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_study, container, false)
        binding.studyViewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        intent1 = Intent(requireContext(), ArticleDetailActivity::class.java)
        intent2 = Intent(requireContext(), VideoShowActivity::class.java)
        viewModel.updateVideoList()
        viewModel.updateArticleList()
        initView()
        initListener()
    }

    private fun initView() {
        adapter1 = VideoAdapter(viewModel.videoList.value)
        binding.rvStudyVideo.adapter = adapter1
        binding.rvStudyVideo.layoutManager = LinearLayoutManager(requireContext())
        viewModel.videoList.observe(viewLifecycleOwner) { list ->
            Log.d(TAG, "initView: " + list)
            adapter1.updateData(list)
        }
        adapter2 = ArticleAdapter(viewModel.articleList.value)
        binding.rvStudyArticle.adapter = adapter2
        binding.rvStudyArticle.layoutManager = LinearLayoutManager(requireContext())
        viewModel.articleList.observe(viewLifecycleOwner) { list ->
            Log.d(TAG, "initView: " + list)
        }
    }

    private fun initListener() {
        adapter1.setOnItemClickListener(object : VideoAdapter.OnItemClickListener {
            override fun onItemClick(item: VideoItem) {
                intent2.apply {
                    putExtra("videoTitle", item.title)
                    putExtra("coverResId", item.coverResId)
                    putExtra("videoResId", item.videoResId)
                    putExtra("duration", item.duration)
                    putExtra("likes", item.likes)
                    putExtra("uploader", item.uploader)
                    putExtra("views", item.views)
                    putExtra("uploadTime", item.uploadTime)
                    putExtra("tag", item.tag) // 可为空
                }
                startActivity(intent2)
            }
        })
        adapter2.setOnItemClickListener(object : ArticleAdapter.OnItemClickListener {
            override fun onItemClick(item: ArticleItem, view: View) {
                intent1.putExtra("id", item.id)
                intent1.putExtra("title", item.title)
                intent1.putExtra("coverResId", item.coverResId)
                intent1.putExtra("contentEn", item.contentEn)
                intent1.putExtra("contentZh", item.contentZh)
                startActivity(intent1)
            }
        })
    }
}