package io.github.deanalvero.trustmebro

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
