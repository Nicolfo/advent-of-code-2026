package com.tonicminds

import java.io.File
import kotlin.math.sqrt

fun main() {

    val fileName = resourcePath("08.txt")

    val file = File(fileName).readLines().map { it.split(": ").last() }

    val seed = file[0]
    val passwordStart = file[1].toInt()
    val passwordLenght = file[2].toInt()

    println(seed)
    println(passwordStart)
    println(passwordLenght)

    println("PART 1")
    for (i in 0..<passwordLenght) {
        val char = simplify((passwordStart + i).toLong(), seed)
        print(char)
    }

    println()

    //PART2
    println("PART 2")
    var realPasswordStart: Long = passwordStart + 100000000000000L
    for (i in 0..<passwordLenght) {
        val char = simplify(realPasswordStart + i, seed)
        print(char)
    }


}

fun simplify(k: Long, seed: String): Char {
    val windowSize = ((sqrt(8.0 * (k - seed.length - 1) + 1) - 1) / 2).toLong() + 1

    var offset = k - seed.length - (windowSize * (windowSize - 1) / 2) - 1

    val new_pos = 2L * windowSize - 2 - offset

    if (new_pos < seed.length.toLong())
        return seed[new_pos.toInt()]
    else
        return simplify(new_pos + 1, seed)
}