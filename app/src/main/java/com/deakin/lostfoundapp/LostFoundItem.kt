package com.deakin.lostfoundapp

data class LostFoundItem(
    val id: Int = 0,
    val postType: String,
    val name: String,
    val phone: String,
    val description: String,
    val category: String,
    val location: String,
    val dateTime: String,
    val imageUri: String
)