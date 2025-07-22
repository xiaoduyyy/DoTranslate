package com.example.dotranslate.personal.viewmodel

import androidx.lifecycle.ViewModel

class SettingViewModel : ViewModel() {

    fun getSettingList(): List<String> {
        return listOf(
            "昵称",
            "性别",
            "简介"
        )
    }
}