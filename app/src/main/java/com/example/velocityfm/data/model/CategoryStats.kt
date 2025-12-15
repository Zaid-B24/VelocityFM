package com.example.velocityfm.data.model

data class CategoryStats(
    val imageSize: String = "0 B",
    val videoSize: String = "0 B",
    val audioSize: String = "0 B",
    val docSize: String = "0 B",
    val imageCount: Int = 0,
    val videoCount: Int = 0,
    val audioCount: Int = 0,
    val docCount: Int = 0
)