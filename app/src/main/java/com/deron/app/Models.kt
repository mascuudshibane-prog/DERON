package com.deron.app

data class Community(
    val name: String,
    val description: String,
    val members: String,
    val symbol: String
)

data class FeedPost(
    val author: String,
    val community: String,
    val body: String,
    val likes: Int
)
