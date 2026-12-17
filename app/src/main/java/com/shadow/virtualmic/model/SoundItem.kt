package com.shadow.virtualmic.model

data class SoundItem(
    val id: String,
    val title: String,
    val fileName: String,
    val category: String,
    val isCustom: Boolean = false,
    val customUri: String? = null
)
