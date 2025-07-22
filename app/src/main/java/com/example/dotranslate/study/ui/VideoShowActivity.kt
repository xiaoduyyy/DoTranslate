package com.example.dotranslate.study.ui

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import com.example.dotranslate.R
import com.example.dotranslate.databinding.ActivityVideoDetailBinding
import com.example.dotranslate.study.model.VideoItem
import com.example.dotranslate.utils.StudyTimeManager
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem

class VideoShowActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVideoDetailBinding
    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_video_detail)
        ViewCompat.setOnApplyWindowInsetsListener(binding.videoMain) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding.lifecycleOwner = this

        initView()
        initListener()
    }

    fun initView() {
        val title = intent.getStringExtra("videoTitle") ?: ""
        val coverResId = intent.getIntExtra("coverResId", 0)
        val videoResId = intent.getIntExtra("videoResId", 0)
        val duration = intent.getStringExtra("duration") ?: ""
        val likes = intent.getStringExtra("likes") ?: ""
        val uploader = intent.getStringExtra("uploader") ?: ""
        val views = intent.getStringExtra("views") ?: ""
        val uploadTime = intent.getStringExtra("uploadTime") ?: ""
        val tag = intent.getStringExtra("tag") // 可以为 null
        binding.video = VideoItem(
            id = "",
            title = title,
            coverResId = coverResId,
            videoResId = videoResId,
            duration = duration,
            likes = likes,
            uploader = uploader,
            views = views,
            uploadTime = uploadTime,
            tag = tag
        )
        val uri = Uri.parse("android.resource://$packageName/$videoResId")
        if (videoResId == 0) {
            Toast.makeText(this, "视频资源未找到", Toast.LENGTH_SHORT).show()
            return
        }
        player = ExoPlayer.Builder(this).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
            playWhenReady = true
        }
        binding.pvVideoShow.player = player
    }
    fun initListener() {

    }

    override fun onDestroy() {
        super.onDestroy()
        player?.release()
        player = null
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