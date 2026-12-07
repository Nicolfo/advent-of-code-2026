package com.tonicminds

import java.io.File

fun main() {
    val fileName = "C:\\Users\\nicol\\IdeaProjects\\advent-of-code-2026\\src\\main\\resources\\02-01.txt"
    val sequence="oygbvr".toList()
    var position=5;
    var steps = 0
    File(fileName).readLines().first().toCharArray().toList().forEach { command ->
        val destination = sequence.indexOf(command)
        if(destination <= position ){
            steps += sequence.size - position + destination
        }else{
            steps += destination - position
        }

        position = destination
    }

    println(steps)
    // part 2
    steps = 0
    position=5

    File(fileName).readLines().last().toCharArray().toList().sortedByDescending {
        sequence.indexOf(it)
    }.forEach { command ->
        val destination = sequence.indexOf(command)
        if(destination <= position ){
            steps += sequence.size - position + destination
        }else{
            steps += destination - position
        }

        position = destination
    }

    println(steps)

}
