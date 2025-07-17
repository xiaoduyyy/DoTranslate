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
import android.speech.tts.Voice
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.sqlite.db.SupportSQLiteOpenHelper
import com.example.dotranslate.R
import com.example.dotranslate.databinding.FragmentVoiceRecordBinding
import com.example.dotranslate.model.response.VoiceRequest
import com.example.dotranslate.model.response.VoiceResponse
import com.example.dotranslate.network.RetrofitClient
import com.example.dotranslate.utils.Md5Util.calculateSign
import com.example.dotranslate.utils.Md5Util.encodeFileToBase64
import com.example.dotranslate.viewModel.VoiceRecordViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import retrofit2.Call
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream


class VoiceRecordFragment : BottomSheetDialogFragment() {
    private val TAG = "VoiceRecordFragment"

    private val viewMode : VoiceRecordViewModel by viewModels()
    private lateinit var binding: FragmentVoiceRecordBinding
    private var intent = Intent()
    private val REQUEST_RECORD_AUDIO_PERMISSION = 200
    private lateinit var record: AudioRecord
    private var isRecording = false
    private var recordThread: Thread? = null
    private var outputStream: FileOutputStream? = null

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
        binding.voiceViewModel = viewMode
        intent = Intent(requireActivity(), FindDetailsActivity::class.java)
        deleteAudioFile("record.pcm")
        initView()
        initListener()
    }

    private fun initView() {
        //裁剪图片参数
        val sampleRate = 8000
        val channelConfig = AudioFormat.CHANNEL_IN_MONO
        val audioFormat = AudioFormat.ENCODING_PCM_16BIT
        val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
        //保存录音文件
        val file = File(requireContext().filesDir, "record.pcm")
        if (file.exists()) file.delete()
        file.createNewFile()
        outputStream = FileOutputStream(file)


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
        // 用成员变量保存线程，方便停止和join
        recordThread = Thread {
            try {
                while (isRecording) {
                    val readCount = record.read(audioBuffer, 0, bufferSize)
                    if (readCount > 0) {
                        val maxAmplitude =
                            audioBuffer.take(readCount).maxOf { kotlin.math.abs(it.toInt()) }

                        val sensitivity = 2.0f
                        val threshold = 2000

                        val adjustedAmplitude = (maxAmplitude * sensitivity).toInt()
                        val effectiveAmplitude =
                            if (adjustedAmplitude > threshold) adjustedAmplitude - threshold else 0

                        val progress =
                            (effectiveAmplitude / (32767f - threshold) * 100).toInt().coerceIn(0, 100)

                        activity?.runOnUiThread {
                            val layerDrawable =
                                binding.ivVoiceChange.drawable as? LayerDrawable
                            val clipDrawable =
                                layerDrawable?.findDrawableByLayerId(android.R.id.progress) as? ClipDrawable
                            clipDrawable?.level = progress * 100
                        }

                        // 写入文件，异常捕获防止崩溃
                        try {
                            outputStream?.write(audioBuffer.copyOf(readCount).toByteArray())
                        } catch (e: Exception) {
                            Log.e(TAG, "写文件异常: ${e.message}")
                        }
                    }
                }
                Log.d(TAG, "录音线程退出循环，准备结束")
            } finally {
                // 停止录音和关闭资源
                record.stop()
                record.release()
                try {
                    outputStream?.flush()
                    outputStream?.close()
                } catch (e: Exception) {
                    Log.e(TAG, "关闭流异常: ${e.message}")
                }
                isRecording = false
            }
        }
        recordThread?.start()
    }

    fun ShortArray.toByteArray(): ByteArray {
        val byteArray = ByteArray(this.size * 2)
        for (i in this.indices) {
            byteArray[i * 2] = (this[i].toInt() and 0x00FF).toByte()
            byteArray[i * 2 + 1] = (this[i].toInt() shr 8).toByte()
        }
        return byteArray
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
        binding.cvVoiceFinish.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> v.alpha = 0.6f
                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_CANCEL -> v.alpha = 1f
            }
            false
        }

        binding.cvVoiceFinish.setOnClickListener {
            isRecording = false
            Thread {
                try {
                    recordThread?.join()
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }
                Log.d(TAG, "录音线程已停止")
            }.start()
            uploadAndTranslateVoice()
        }
    }

    private fun deleteAudioFile(fileName: String) {
        val file = File(requireContext().filesDir, fileName)
        if (file.exists()) {
            if (file.delete()) {
                Log.d(TAG, "录音文件删除成功：${file.absolutePath}")
            } else {
                Log.e(TAG, "录音文件删除失败")
            }
        } else {
            Log.d(TAG, "录音文件不存在：${file.absolutePath}")
        }
    }

    private fun uploadAndTranslateVoice() {
        val file = File(requireContext().filesDir, "record.pcm")
        if (!file.exists()) {
            Log.e(TAG, "录音文件不存在")
            return
        }

        val appId = "20250714002406297"
        val secretKey = "o3R9wRGNUAhphOAu_A5J"
        val timestamp = (System.currentTimeMillis() / 1000).toString()
        val voiceBase64 = encodeFileToBase64(file)
        val sign = calculateSign(appId, timestamp, voiceBase64, secretKey)

        val requestBody = VoiceRequest(
            from = "zh",
            to = "en",
            format = "pcm",
            voice = voiceBase64
        )

        RetrofitClient.voiceService.translateVoice(
            appId, timestamp, sign,
            body = requestBody
        ).enqueue(object : retrofit2.Callback<VoiceResponse> {
            override fun onResponse(call: Call<VoiceResponse>, response: Response<VoiceResponse>) {
                val result = response.body()
                if (result?.code == 0) {
                    intent.putExtra("result", result.data?.target)
                    intent.putExtra("query", result.data?.source)
                    startActivity(intent)
                    dismiss()
                } else {
                    Log.e(TAG, "翻译失败：${result?.msg}")
                }
            }

            override fun onFailure(call: Call<VoiceResponse>, t: Throwable) {
                Log.e(TAG, "网络错误：${t.message}")
            }
        })

    }

}