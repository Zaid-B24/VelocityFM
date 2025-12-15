package com.example.velocityfm.data.model

data class StorageInfo(
    val usedGb: String,
    val totalGb: String,
    val percent: Int,
    val usedFloat: Long,
    val totalFloat: Long
)