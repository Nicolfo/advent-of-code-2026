package com.tonicminds

import java.io.File

/** Resolves a file in src/main/resources through the classpath and returns its absolute path. */
fun resourcePath(name: String): String {
    val url = object {}.javaClass.getResource("/$name")
        ?: error("Resource not found: $name")
    return File(url.toURI()).path
}
