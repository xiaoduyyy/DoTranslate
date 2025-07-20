package com.example.dotranslate.translate.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
 import androidx.core.content.ContextCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.dotranslate.translate.model.VoiceRequest
import com.example.dotranslate.translate.model.VoiceResponse
import com.example.dotranslate.network.RetrofitClient
import com.example.dotranslate.utils.Md5Util.calculateSign
import com.example.dotranslate.utils.Md5Util.encodeFileToBase64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs

class VoiceRecordViewModel : ViewModel() {

    val amplitudeLevel = MutableLiveData<Int>()  // 0-100

    private var _isRecording = false
    private var recordThread: Thread? = null
    private var outputStream: FileOutputStream? = null
    private lateinit var record: AudioRecord

    fun startRecording(context: Context, onComplete: () -> Unit) {
        val sampleRate = 8000
        val channelConfig = AudioFormat.CHANNEL_IN_MONO
        val audioFormat = AudioFormat.ENCODING_PCM_16BIT
        val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
        val file = File(context.filesDir, "record.pcm")
        if (file.exists()) file.delete()
        file.createNewFile()
        outputStream = FileOutputStream(file)
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.e("VoiceRecord", "录音权限未授权")
            return
        }
        record = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            channelConfig,
            audioFormat,
            bufferSize
        )
        if (record.state != AudioRecord.STATE_INITIALIZED) return

        record.startRecording()
        _isRecording = true

        val audioBuffer = ShortArray(bufferSize)

        recordThread = Thread {
            while (_isRecording) {
                val readCount = record.read(audioBuffer, 0, bufferSize)
                if (readCount > 0) {
                    // 计算振幅
                    val maxAmplitude = audioBuffer.take(readCount).maxOf { abs(it.toInt()) }
                    val adjusted = (maxAmplitude * 2f).toInt().coerceAtLeast(0) - 2000
                    val progress = ((adjusted / (32767f - 2000)) * 100).toInt().coerceIn(0, 100)
                    amplitudeLevel.postValue(progress)

                    // 写入
                    try {
                        outputStream?.write(audioBuffer.copyOf(readCount).toByteArray())
                    } catch (_: Exception) {
                    }
                }
            }
            record.stop()
            record.release()
            outputStream?.flush()
            outputStream?.close()
            onComplete()
        }
        recordThread?.start()
    }

    fun stopRecording() {
        _isRecording = false
    }

    suspend fun uploadVoiceAndTranslate(context: Context): VoiceResponse? =
        withContext(Dispatchers.IO) {
            val file = File(context.filesDir, "record.pcm")
            if (!file.exists()) return@withContext null

            val appId = "20250714002406297"
            val secretKey = "o3R9wRGNUAhphOAu_A5J"
            val timestamp = (System.currentTimeMillis() / 1000).toString()
            val voiceBase64 = encodeFileToBase64(file)
            val sign = calculateSign(appId, timestamp, voiceBase64, secretKey)

            val requestBody = VoiceRequest(
                from = "zh", to = "en", format = "pcm", voice = voiceBase64
            )

            try {
                val response =
                    RetrofitClient.voiceService.translateVoice(appId, timestamp, sign, requestBody)
                        .execute()
                response.body()
            } catch (e: Exception) {
                null
            }
        }

    private fun ShortArray.toByteArray(): ByteArray {
        val byteArray = ByteArray(this.size * 2)
        for (i in this.indices) {
            byteArray[i * 2] = (this[i].toInt() and 0x00FF).toByte()
            byteArray[i * 2 + 1] = (this[i].toInt() shr 8).toByte()
        }
        return byteArray
    }
}
