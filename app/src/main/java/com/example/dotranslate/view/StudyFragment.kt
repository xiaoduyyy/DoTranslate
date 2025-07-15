package com.example.dotranslate.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.dotranslate.R
import com.example.dotranslate.databinding.FragmentStudyBinding
import com.example.dotranslate.viewModel.StudyViewModel

class StudyFragment : Fragment() {
    private lateinit var binding: FragmentStudyBinding
    private val viewModel: StudyViewModel by viewModels()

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

}