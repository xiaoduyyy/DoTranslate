package com.example.dotranslate.view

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
import com.example.dotranslate.model.response.ArticleItem
import com.example.dotranslate.viewModel.StudyViewModel

class StudyFragment : Fragment() {

    private val TAG = "StudyFragment"
    private lateinit var binding: FragmentStudyBinding
    private val viewModel: StudyViewModel by viewModels()
    private lateinit var adapter1: VideoAdapter
    private lateinit var adapter2: ArticleAdapter
    private lateinit var intent: Intent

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

        intent = Intent(requireContext(), ArticleDetailActivity::class.java)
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
        adapter2.setOnItemClickListener(object : ArticleAdapter.OnItemClickListener {
            override fun onItemClick(item: ArticleItem, view: View) {
                val bundle = Bundle()
                intent.putExtra("id", item.id)
                intent.putExtra("title", item.title)
                intent.putExtra("coverResId", item.coverResId)
                intent.putExtra("contentEn", item.contentEn)
                intent.putExtra("contentZh", item.contentZh)
                startActivity(intent)
            }
        })
    }
}