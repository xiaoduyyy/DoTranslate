package com.example.dotranslate.study.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dotranslate.study.model.StudyModel
import com.example.dotranslate.study.model.ArticleItem
import com.example.dotranslate.study.model.VideoItem
import kotlinx.coroutines.launch

class StudyViewModel : ViewModel() {
    private val _videoList = MutableLiveData<List<VideoItem>>(emptyList())
    val videoList: LiveData<List<VideoItem>> get() = _videoList

    private val _articleList = MutableLiveData<List<ArticleItem>>(emptyList())
    val articleList: LiveData<List<ArticleItem>> get() = _articleList

    fun updateVideoList() {
        viewModelScope.launch {
            val newList = StudyModel().getVideoList()
            _videoList.value = newList
        }
    }

    fun updateArticleList() {
        viewModelScope.launch {
            val newList = StudyModel().getArticleList()
            _articleList.value = newList
        }
    }
}