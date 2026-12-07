package com.tonicminds

import java.io.File
import kotlin.math.sqrt

/** Un nodo del grafo: id e insieme degli id adiacenti. */
private typealias Cell = Pair<Int, MutableSet<Int>>

/** Possibile orientamento della griglia ricostruita rispetto alle coordinate reali. */
private class Orientation(val label: String, val offsetName: String, val signX: Int, val signY: Int)

private val orientations = listOf(
    Orientation("no rotation", "offset", 1, 1),
    Orientation("reversed x", "offset_reversed_x", -1, 1),
    Orientation("reversed y", "offset_reversed_y", 1, -1),
    Orientation("reversed all", "offset_reversed_all", -1, -1),
)

fun main() {
    val fileName = "C:\\Users\\nicol\\IdeaProjects\\advent-of-code-2026\\src\\main\\resources\\06-01.txt"
    val inputTable = mutableMapOf<Int, MutableSet<Int>>()
    File(fileName).forEachLine { line ->
        val (idPart, neighboursPart) = line.split("-")
        val id = idPart.toInt()
        val neighbours = inputTable.getOrPut(id) { mutableSetOf() }
        for (neighbour in neighboursPart.split(",").map { it.toInt() }) {
            inputTable.getOrPut(neighbour) { mutableSetOf() }.add(id)
            neighbours.add(neighbour)
        }
    }

    val matSize = sqrt(inputTable.size.toDouble()).toInt()
    val forcedCoordinates = mapOf(1 to Pair(47, 30), 2 to Pair(29, 59), 3 to Pair(56, 35))

    for (seed in 0..3) {
        val bySize = inputTable.toList().groupByTo(mutableMapOf()) { it.second.size }
        val matrix: Array<Array<Cell>> = Array(matSize) { Array(matSize) { 0 to mutableSetOf() } }
        recursiveInsert(matrix, 0, 0, bySize, seed)

        println(matrix[matSize / 2][matSize / 2].first)

        val realCoordinates = mutableMapOf<Int, Pair<Int, Int>>()
        for (i in matrix.indices) {
            for (j in matrix[i].indices) {
                val id = matrix[i][j].first
                if (id in forcedCoordinates) {
                    realCoordinates.putIfAbsent(id, Pair(j, i))
                }
            }
        }

        val offsetsByOrientation = orientations.map { orientation ->
            orientation to realCoordinates.entries.sortedBy { it.key }.map { (id, real) ->
                val forced = forcedCoordinates.getValue(id)
                Pair(
                    forced.first - orientation.signX * real.first,
                    forced.second - orientation.signY * real.second
                )
            }
        }
        for ((orientation, offsets) in offsetsByOrientation) {
            println("${orientation.offsetName}: $offsets")
        }

        // l'orientamento giusto è quello in cui tutti i punti noti danno lo stesso offset
        val match = offsetsByOrientation.firstOrNull { (_, offsets) -> offsets.all { it == offsets.first() } }
        if (match != null) {
            val (orientation, offsets) = match
            println("found Seed $seed, ${orientation.label}")
            for (i in matrix.indices) {
                for (j in matrix[i].indices) {
                    if (matrix[i][j].first == 2026) {
                        val x = orientation.signX * j + offsets.first().first
                        val y = orientation.signY * i + offsets.first().second
                        println("Position: $x $y")
                    }
                }
            }
            break
        }
    }
}

private fun recursiveInsert(
    matrix: Array<Array<Cell>>,
    x: Int,
    y: Int,
    bySize: Map<Int, MutableList<Cell>>,
    seed: Int
): Boolean {
    if (y >= matrix.size)
        return true
    val last = matrix.size - 1
    val isOrigin = x == 0 && y == 0
    val onVerticalBorder = x == 0 || x == last
    val onHorizontalBorder = y == 0 || y == last
    // angoli: 2 vicini, bordi: 3 vicini, celle interne: 4 vicini
    val neighbourCount = when {
        onVerticalBorder && onHorizontalBorder -> 2
        onVerticalBorder || onHorizontalBorder -> 3
        else -> 4
    }
    val newX = (x + 1) % matrix.size
    val newY = if (newX == 0) (y + 1) else y

    val pool = bySize[neighbourCount]!!
    // candidati compatibili con le celle già piazzate a sinistra e sopra
    val candidates = {
        // se x=0 non guardo quelli a sinistra, se y=0 non guardo quelli sopra
        pool.filter {
            (x == 0 || matrix[y][x - 1].second.contains(it.first)) &&
                    (y == 0 || matrix[y - 1][x].second.contains(it.first))
        }
    }
    val possibleValues = candidates().map { it.first }.toMutableList()

    while (true) {
        // il seed sceglie solo l'angolo di partenza, altrove si prende il primo candidato
        val chosen = if (isOrigin) candidates()[seed] else candidates().first()
        matrix[y][x] = chosen
        pool.remove(chosen)
        possibleValues.remove(chosen.first)

        try {
            if (recursiveInsert(matrix, newX, newY, bySize, seed))
                return true
        } catch (e: Exception) {
            // nessun candidato più avanti: vale come fallimento
        }
        // se mi è fallito backtrack
        pool.add(chosen)

        // se ho provato tutti i possibili valori esci
        if (possibleValues.isEmpty())
            return false
    }
}
