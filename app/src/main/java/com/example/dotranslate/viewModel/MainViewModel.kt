package com.example.dotranslate.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MainViewModel : ViewModel() {

    val _output = MutableLiveData<String>("初始文本")
    val output: LiveData<String> = _output

}
