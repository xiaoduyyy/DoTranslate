package com.example.dotranslate.collect.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dotranslate.R
import com.example.dotranslate.adapter.CollectAdapter
import com.example.dotranslate.databinding.FragmentCollectBinding
import com.example.dotranslate.collect.model.CollectItem
import com.example.dotranslate.translate.ui.FindDetailsActivity
import com.example.dotranslate.utils.AnimationUtils
import com.example.dotranslate.collect.viewmodel.CollectViewModel

class CollectFragment : Fragment() {

    private val TAG = "CollectFragment"
    private lateinit var binding: FragmentCollectBinding
    private val viewModel: CollectViewModel by viewModels()
    private var intent = Intent()

    private lateinit var adapter: CollectAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_collect, container, false)
        binding.collectViewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.init(requireContext())
        initView()
        initListener()
    }

    private fun initView() {
        adapter = CollectAdapter(emptyList())
        binding.rvCollect.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCollect.adapter = adapter

        viewModel.collectList.observe(requireActivity()) { list ->
            adapter.updateData(list)
            if (list.isNotEmpty()) {
                binding.tvCollectNone.visibility = View.GONE
            } else {
                binding.tvCollectNone.visibility = View.VISIBLE
            }
        }
        intent = Intent(requireContext(), FindDetailsActivity::class.java)
        viewModel.init(requireContext())
    }

    private fun initListener() {
        viewModel.collectList.observe(viewLifecycleOwner) { list ->
            adapter.updateData(list)
        }
        adapter.setOnItemClickListener(object : CollectAdapter.OnItemClickListener {
            override fun onItemClick(item: CollectItem, anchorView: View) {
                when (anchorView.id) {
                    R.id.iv_collect_cover -> {
                        if (anchorView.visibility == View.INVISIBLE) {
                            AnimationUtils.fadeIn(anchorView)
                        } else {
                            AnimationUtils.fadeOut(anchorView)
                        }
                    }
                    R.id.tv_collect_content -> {
                        intent.putExtra("query", item.query)
                        intent.putExtra("result", item.result)
                        startActivity(intent)
                    }
                }
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        viewModel.release()
    }
}