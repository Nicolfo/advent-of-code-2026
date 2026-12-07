package com.tonicminds

import java.io.File

fun main() {

    val fileName = "C:\\Users\\nicol\\IdeaProjects\\advent-of-code-2026\\src\\main\\resources\\01-01.txt"
    val highest = File(fileName).readLines().map {it.toInt()}.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(3).map { it.key }.reduce { acc, entry -> acc*entry }
    val lowest = File(fileName).readLines().map {it.toInt()}.groupingBy { it }.eachCount().entries.sortedBy { it.value }.take(3).map { it.key }.reduce { acc, entry -> acc*entry }

    println(highest)
    println(lowest)





}
