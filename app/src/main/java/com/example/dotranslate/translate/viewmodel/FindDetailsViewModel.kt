package com.example.dotranslate.translate.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class FindDetailsViewModel : ViewModel() {

    val _src = MutableLiveData<String>("原文")
    val src: LiveData<String> = _src

    val _dst = MutableLiveData<String>("翻译")
    val dst: LiveData<String> = _dst

    fun setSrcAndDst(src: String, dst: String) {
        _src.value = src
        _dst.value = dst
    }
}