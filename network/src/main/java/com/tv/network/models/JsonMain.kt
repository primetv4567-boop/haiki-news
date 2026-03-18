package com.tv.network.models

class JsonMain : ArrayList<Item>()

data class Item(
    val id: String,
    val image: String,
    val paid: Boolean,
    val streamURL: String,
    val title: String,
    var isSelected: Boolean = false,
)