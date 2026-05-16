package com.example.selectfilepathdemo.infra.persistence

data class CachedSelectedFile(
    val displayName: String,
    val cachedAbsolutePath: String,
    val originalUri: String,
)
