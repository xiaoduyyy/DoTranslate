package com.example.dotranslate.model.response

data class VideoItem(
    val id: String,                // 唯一标识（如 UUID 或后端 ID）
    val title: String,             // 视频标题
    val coverUrl: String,          // 封面图 URL（或本地路径）
    val videoUrl: String,          // 视频播放地址（本地路径或网络地址）
    val duration: String,          // 时长（如 "03:22"）
    val likes: String,             // 点赞数（如 "6万点赞"）
    val uploader: String,          // UP主或作者
    val views: String,             // 播放量（如 "34.4万观看"）
    val uploadTime: String,        // 发布时间（如 "4小时前"）
    val tag: String? = null        // 可选标签（如“热门”“推荐”等）
)
