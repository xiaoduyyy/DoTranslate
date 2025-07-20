package com.example.dotranslate.translate.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.ClipDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.dotranslate.R
import com.example.dotranslate.databinding.FragmentVoiceRecordBinding
import com.example.dotranslate.translate.viewmodel.VoiceRecordViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch

class VoiceRecordFragment : BottomSheetDialogFragment() {
    private lateinit var binding: FragmentVoiceRecordBinding
    private val viewModel: VoiceRecordViewModel by viewModels()
    private val REQUEST_PERMISSION_CODE = 200

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding =
            DataBindingUtil.inflate(inflater, R.layout.fragment_voice_record, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.voiceViewModel = viewModel

        requestAudioPermissionIfNeeded()
        observeViewModel()
        initListener()
    }

    private fun requestAudioPermissionIfNeeded() {
        val context = requireContext()
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.RECORD_AUDIO),
                REQUEST_PERMISSION_CODE
            )
        } else {
            viewModel.startRecording(context, {})
        }
    }

    private fun observeViewModel() {
        viewModel.amplitudeLevel.observe(viewLifecycleOwner) { level ->
            val layerDrawable = binding.ivVoiceChange.drawable as? LayerDrawable
            val clipDrawable =
                layerDrawable?.findDrawableByLayerId(android.R.id.progress) as? ClipDrawable
            clipDrawable?.level = level * 100
        }
    }

    private fun initListener() {
        binding.cvVoiceFinish.setOnTouchListener { v, event ->
            v.alpha = when (event.action) {
                MotionEvent.ACTION_DOWN -> 0.6f
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> 1f
                else -> v.alpha
            }
            false
        }

        binding.cvVoiceFinish.setOnClickListener {
            viewModel.stopRecording()

            lifecycleScope.launch {
                val result = viewModel.uploadVoiceAndTranslate(requireContext())
                if (result?.code == 0) {
                    val intent = Intent(requireContext(), FindDetailsActivity::class.java).apply {
                        putExtra("query", result.data?.source)
                        putExtra("result", result.data?.target)
                    }
                    startActivity(intent)
                    dismiss()
                } else {
                    Log.e("VoiceRecord", "翻译失败详情：code=${result?.code}, msg=${result?.msg}")
                    Toast.makeText(
                        requireContext(),
                        "翻译失败：${result?.msg ?: "未知错误"}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
