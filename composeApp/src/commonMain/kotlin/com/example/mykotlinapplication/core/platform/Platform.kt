package com.example.mykotlinapplication.core.platform

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
