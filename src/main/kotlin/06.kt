package com.tonicminds

import java.io.File
import kotlin.collections.mutableSetOf
import kotlin.math.sqrt

fun main() {

    val fileName = "C:\\Users\\nicol\\IdeaProjects\\advent-of-code-2026\\src\\main\\resources\\06-01.txt"
    val inputTable = emptyMap<Int, MutableSet<Int>>().toMutableMap()
    File(fileName).readLines().map {
        val splitted = it.split("-")
        splitted[0].toInt() to splitted[1].split(",").map { it2 -> it2.toInt() }
    }.forEach {
        inputTable.putIfAbsent(it.first, mutableSetOf())
        for (i in it.second) {
            inputTable.putIfAbsent(i, mutableSetOf())
            inputTable[i]?.add(it.first)
            inputTable[it.first]?.add(i)
        }
    }


    val mat_size = sqrt(inputTable.size.toDouble()).toInt()
    var matrix: Array<Array<Pair<Int, MutableSet<Int>>>> = Array(mat_size) { Array(mat_size) { 0 to mutableSetOf() } }
    for(seed in 0..3){
        val bySize = inputTable.toList()
            .groupBy { it.second.size }
        matrix = Array(mat_size) { Array(mat_size) { 0 to mutableSetOf() } }
        recursive_insert(matrix, 0, 0, bySize as Map<Int, MutableList<Pair<Int, MutableSet<Int>>>>,seed)




        println(matrix[mat_size / 2][mat_size / 2].first)

        val coordinate_forced = mapOf(1 to Pair(47, 30), 2 to Pair(29, 59), 3 to Pair(56, 35))

        val real_coordinates = mutableMapOf<Int, Pair<Int, Int>>()

        for (i in 0..matrix.size - 1) {
            for (j in 0..matrix[i].size - 1) {
                if (matrix[i][j].first == 1 || matrix[i][j].first == 2 || matrix[i][j].first == 3) {
                    real_coordinates.putIfAbsent(matrix[i][j].first, Pair(j, i))
                }

            }
        }


        val offset = real_coordinates.entries.sortedBy { it.key }.map {
            Pair(
                coordinate_forced[it.key]?.first!! - it.value.first,
                coordinate_forced[it.key]?.second!! - it.value.second
            )
        }
        val offset_reversed_x = real_coordinates.entries.sortedBy { it.key }.map {
            Pair(
                coordinate_forced[it.key]?.first!! + it.value.first,
                coordinate_forced[it.key]?.second!! - it.value.second
            )
        }
        val offset_reversed_y = real_coordinates.entries.sortedBy { it.key }.map {
            Pair(
                coordinate_forced[it.key]?.first!! - it.value.first,
                coordinate_forced[it.key]?.second!! + it.value.second
            )
        }
        val offset_reversed_all = real_coordinates.entries.sortedBy { it.key }.map {
            Pair(
                coordinate_forced[it.key]?.first!! + it.value.first,
                coordinate_forced[it.key]?.second!! + it.value.second
            )
        }

        println("offset: $offset")
        println("offset_reversed_x: $offset_reversed_x")
        println("offset_reversed_y: $offset_reversed_y")
        println("offset_reversed_all: $offset_reversed_all")


        if(offset.all({it.first==offset.first().first && it.second==offset.first().second})) {
            println("found Seed $seed, no rotation")
            for (i in 0..matrix.size - 1) {
                for (j in 0..matrix[i].size - 1) {
                    if (matrix[i][j].first == 2026) {
                        val x = j + offset.first().first
                        val y = i + offset.first().second
                        println("Position: $x $y")
                    }

                }
            }
            break
        }
        if(offset_reversed_x.all({it.first==offset_reversed_x.first().first && it.second==offset_reversed_x.first().second})) {
            println("found Seed $seed, reversed x")

            for (i in 0..matrix.size - 1) {
                for (j in 0..matrix[i].size - 1) {
                    if (matrix[i][j].first == 2026) {
                        val x = -j + offset_reversed_x.first().first
                        val y = i + offset_reversed_x.first().second
                        println("Position: $x $y")
                    }

                }
            }


            break
        }
        if(offset_reversed_y.all({it.first==offset_reversed_y.first().first && it.second==offset_reversed_y.first().second})) {
            println("found Seed $seed, reversed y")

            for (i in 0..matrix.size - 1) {
                for (j in 0..matrix[i].size - 1) {
                    if (matrix[i][j].first == 2026) {
                        val x = j + offset_reversed_y.first().first
                        val y = -i + offset_reversed_y.first().second
                        println("Position: $x $y")
                    }

                }
            }

            break
        }
        if(offset_reversed_all.all({it.first==offset_reversed_all.first().first && it.second==offset_reversed_all.first().second})) {
            println("found Seed $seed, reversed all")

            for (i in 0..matrix.size - 1) {
                for (j in 0..matrix[i].size - 1) {
                    if (matrix[i][j].first == 2026) {
                        val x = -j + offset_reversed_all.first().first
                        val y = -i + offset_reversed_all.first().second
                        println("Position: $x $y")
                    }

                }
            }

            break
        }
    }




}

fun recursive_insert(
    matrix: Array<Array<Pair<Int, MutableSet<Int>>>>,
    x: Int,
    y: Int,
    bySize: Map<Int, MutableList<Pair<Int, MutableSet<Int>>>>,
    seed: Int = 0
): Boolean {
    if (y >= matrix.size)
        return true
    val isEdge = (x == 0 || (x == matrix.size - 1) || y == 0 || (y == matrix.size - 1))
    val isCorner =
        (x == 0 && y == 0) || (x == matrix.size - 1 && y == 0) || (x == 0 && y == matrix.size - 1) || (x == matrix.size - 1 && y == matrix.size - 1)
    val new_x = (x + 1) % matrix.size
    val new_y = if (new_x == 0) (y + 1) else y

    var possible_values = mutableListOf<Int>()




    while (true) {


        if (isCorner) {
            // se siamo nella parte superiore sinistra
            if (x == 0 && y == 0) {
                matrix[y][x] = bySize[2]?.first()!!
                val filter = bySize[2]!!
                if (possible_values.isEmpty())
                    possible_values = filter!!.map { it.first }.toMutableList()
                else
                    filter!!.filter { possible_values.contains(it.first) }
                matrix[y][x] = filter!!.get(seed)
                bySize[2]?.remove( filter!!.get(seed))
            }
            // se siamo nella parte superiore destra
            if (x == matrix.size - 1 && y == 0) {
                val left = matrix[y][x - 1]
                val filter = bySize[2]?.filter { left.second.contains(it.first) }
                if (possible_values.isEmpty())
                    possible_values = filter!!.map { it.first }.toMutableList()
                else
                    filter!!.filter { possible_values.contains(it.first) }
                matrix[y][x] = filter!!.first()
                bySize[2]?.remove(filter.first())
            }
            // se siamo nella parte a sinistra in basso
            if (x == 0 && y == matrix.size - 1) {
                val up = matrix[y - 1][x]
                val filter = bySize[2]?.filter { up.second.contains(it.first) }
                if (possible_values.isEmpty())
                    possible_values = filter!!.map { it.first }.toMutableList()
                else
                    filter!!.filter { possible_values.contains(it.first) }
                matrix[y][x] = filter!!.first()
                bySize[2]?.remove(filter.first())
            }

            if (x == matrix.size - 1 && y == matrix.size - 1) {
                val up = matrix[y - 1][x]
                val left = matrix[y][x - 1]
                val filter = bySize[2]?.filter {
                    up.second.contains(it.first) && left.second.contains(it.first)
                }
                if (possible_values.isEmpty())
                    possible_values = filter!!.map { it.first }.toMutableList()
                else
                    filter!!.filter { possible_values.contains(it.first) }
                matrix[y][x] = filter!!.first()
                bySize[2]?.remove(filter.first())
            }

            possible_values.remove(matrix[y][x].first)
        }

        if (isEdge && !isCorner) {
            // se siamo nella colonna di sinistra
            if (x == 0) {
                val up = matrix[y - 1][x]

                val filter = bySize[3]?.filter {
                    up.second.contains(it.first)
                }
                if (possible_values.isEmpty())
                    possible_values = filter!!.map { it.first }.toMutableList()
                else
                    filter!!.filter { possible_values.contains(it.first) }
                matrix[y][x] = filter!!.first()
                bySize[3]?.remove(filter.first())
                possible_values.remove(matrix[y][x].first)
            }
            // se siamo nella colonna di sinistra
            if (x == matrix.size - 1) {
                val up = matrix[y - 1][x]
                val left = matrix[y][x - 1]
                val filter = bySize[3]?.filter {
                    up.second.contains(it.first) && left.second.contains(it.first)
                }
                if (possible_values.isEmpty())
                    possible_values = filter!!.map { it.first }.toMutableList()
                else
                    filter!!.filter { possible_values.contains(it.first) }
                matrix[y][x] = filter!!.first()
                bySize[3]?.remove(filter.first())
                possible_values.remove(matrix[y][x].first)
            }
            // se siamo nella riga in alto
            if (y == 0) {
                val left = matrix[y][x - 1]

                val filter = bySize[3]?.filter {
                    left.second.contains(it.first)
                }
                if (possible_values.isEmpty())
                    possible_values = filter!!.map { it.first }.toMutableList()
                else
                    filter!!.filter { possible_values.contains(it.first) }
                matrix[y][x] = filter!!.first()
                bySize[3]?.remove(filter.first())
                possible_values.remove(matrix[y][x].first)
            }
            // se siamo nella riga in basso
            if (y == matrix.size - 1) {
                val left = matrix[y][x - 1]
                val up = matrix[y - 1][x]
                val filter = bySize[3]?.filter {
                    left.second.contains(it.first) && up.second.contains(it.first)
                }
                if (possible_values.isEmpty())
                    possible_values = filter!!.map { it.first }.toMutableList()
                else
                    filter!!.filter { possible_values.contains(it.first) }
                matrix[y][x] = filter!!.first()
                bySize[3]?.remove(filter.first())
                possible_values.remove(matrix[y][x].first)
            }

        }

        if (!isCorner && !isEdge) {
            val up = matrix[y - 1][x]
            val left = matrix[y][x - 1]
            //val right = matrix[y][x+1]
            //val down = matrix[y+1][x]

            val filter = bySize[4]?.filter {
                up.second.contains(it.first) && left.second.contains(it.first)
            }
            if (possible_values.isEmpty())
                possible_values = filter!!.map { it.first }.toMutableList()
            else
                filter!!.filter { possible_values.contains(it.first) }
            matrix[y][x] = filter!!.first()
            bySize[4]?.remove(filter.first())
            possible_values.remove(matrix[y][x].first)
        }



        try {
            val found = recursive_insert(matrix, new_x, new_y, bySize)
            if (found)
                return true

        } catch (e: Exception) {


        }
        // se mi è fallito o se ho trovato tutti i possibili valori backtrack

        if (isCorner) {
            bySize[2]?.add(matrix[y][x])
        }
        if (isEdge && !isCorner) {
            bySize[3]?.add(matrix[y][x])
        }
        if (!isCorner && !isEdge) {
            bySize[4]?.add(matrix[y][x])
        }

        // se ho trovato tutti i possibili valori esci
        if (possible_values.isEmpty())
            return false

    }
}
