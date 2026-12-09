package com.tonicminds

import java.io.File

fun main() {

    val fileName = resourcePath("08.txt")

    val file = File(fileName).readLines().map { it.split(": ").last() }

    val seed= file[0]
    val passwordStart= file[1].toInt()
    val passwordLenght= file[2].toInt()

    println(seed)
    println(passwordStart)
    println(passwordLenght)


    var realSeed =seed

    var windowSize = 1

    while (realSeed.length < passwordStart + passwordLenght) {
        val string = realSeed.subSequence(windowSize-1, windowSize-1+windowSize).reversed()
        realSeed += string
        windowSize++
    }

    println(realSeed.subSequence(passwordStart-1, passwordStart-1+passwordLenght))




}
