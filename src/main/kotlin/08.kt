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


    var realSeed = seed

    var windowSize = 1

    while (realSeed.length < passwordStart + passwordLenght) {
        val string = realSeed.subSequence(windowSize - 1, windowSize - 1 + windowSize).reversed()
        realSeed += string
        windowSize++
    }
    println(realSeed.subSequence(passwordStart - 1, passwordStart - 1 + passwordLenght))
    //PART2
    var realPasswordStart = 100000000000000L+passwordStart
    val a = minSteps(realPasswordStart)
    for(i in 0 until passwordLenght){
        println(recursiveSol(realSeed,realPasswordStart+i,a))
    }


}
fun minSteps(k: Long): Long =
    ((sqrt(8.0 * k + 1) - 1) / 2).toLong() + 1

fun recursiveSol(seed:String,pos:Long,windowSize:Long):Char{

    return 's'
}