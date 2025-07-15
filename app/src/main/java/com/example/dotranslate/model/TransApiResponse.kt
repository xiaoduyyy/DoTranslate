package com.example.dotranslate.model

class TransApiResponse(
    val from: String,
    val to: String,
    val trans_result: List<TransResultItem>?,
    val error_code: String?,
    val error_msg: String?
)
