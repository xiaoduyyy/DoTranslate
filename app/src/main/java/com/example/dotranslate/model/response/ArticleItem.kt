package com.example.dotranslate.model.response

data class ArticleItem(
    val id: Int,
    val title: String,
    val coverResId: Int,
    val contentEn: String,
    val contentZh: String
)
