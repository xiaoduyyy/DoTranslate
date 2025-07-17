package com.example.dotranslate.view

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.ClipDrawable
import android.graphics.drawable.LayerDrawable
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.example.dotranslate.R
import com.example.dotranslate.databinding.FragmentVoiceRecordBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment


class VoiceRecordFragment : BottomSheetDialogFragment() {
    private val TAG = "VoiceRecordFragment"

    private lateinit var binding: FragmentVoiceRecordBinding
    private var intent = Intent()
    private val REQUEST_RECORD_AUDIO_PERMISSION = 200
    private lateinit var record: AudioRecord
    private var isRecording = false
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding =
            DataBindingUtil.inflate(inflater, R.layout.fragment_voice_record, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.lifecycleOwner = this

        initView()
        initListener()
    }

    private fun initView() {
        val sampleRate = 8000
        val channelConfig = AudioFormat.CHANNEL_IN_MONO
        val audioFormat = AudioFormat.ENCODING_PCM_16BIT
        val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
        if (!checkAudioPermission(requireActivity())) {
            requestAudioPermission(requireActivity(), REQUEST_RECORD_AUDIO_PERMISSION)
        } else {

            record = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                channelConfig,
                audioFormat,
                bufferSize
            )
        }
        if (record.getState() == AudioRecord.STATE_UNINITIALIZED) {
            Log.e(TAG, "start: record state uninitialized");
            return;
        }
        record.startRecording();
        isRecording = true

        val audioBuffer = ShortArray(bufferSize)
        Thread {
            while (isRecording) {
                val readCount = record.read(audioBuffer, 0, bufferSize)
                if (readCount > 0) {
                    // 计算振幅，比如最大绝对值
                    val maxAmplitude =
                        audioBuffer.take(readCount).maxOf { kotlin.math.abs(it.toInt()) }
                    // 振幅转换成进度百分比(0-100)
                    val progress = (maxAmplitude / 32767.0 * 100).toInt()

                    // UI线程更新进度条
                    activity?.runOnUiThread {
                        // 调整灵敏度参数
                        val sensitivity = 2.0f   // 灵敏度系数，可调整
                        val threshold = 2000     // 阈值，低于此值视为无声

                        // 计算调整后的振幅
                        val adjustedAmplitude = (maxAmplitude * sensitivity).toInt()
                        val effectiveAmplitude =
                            if (adjustedAmplitude > threshold) adjustedAmplitude - threshold else 0

                        // 计算 progress 范围 0~100，避免溢出
                        val progress = (effectiveAmplitude / (32767f - threshold) * 100).toInt()
                            .coerceIn(0, 100)

                        activity?.runOnUiThread {
                            val layerDrawable =
                                binding.ivVoiceChange.drawable as? android.graphics.drawable.LayerDrawable
                            val clipDrawable =
                                layerDrawable?.findDrawableByLayerId(android.R.id.progress) as? android.graphics.drawable.ClipDrawable
                            clipDrawable?.level = progress * 100  // level范围是0~10000
                        }

                    }
                }
            }
            record.stop()
            record.release()
        }.start()
    }

    //检查权限
    fun checkAudioPermission(activity: Activity): Boolean {
        return ContextCompat.checkSelfPermission(
            activity,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    //请求权限
    fun requestAudioPermission(activity: Activity, requestCode: Int) {
        ActivityCompat.requestPermissions(
            activity,
            arrayOf(Manifest.permission.RECORD_AUDIO),
            requestCode
        )
    }

    private fun initListener() {
        binding.cvVoiceFinish.setOnTouchListener {
                v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> v.alpha = 0.6f
                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_CANCEL -> v.alpha = 1f
            }
            true
        }
    }
}