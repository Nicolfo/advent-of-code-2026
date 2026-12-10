package com.tonicminds

import jdk.internal.org.jline.keymap.KeyMap.key
import java.io.File
import java.text.FieldPosition
import java.util.Optional
import java.util.PriorityQueue
import kotlin.collections.mutableSetOf
import kotlin.jvm.optionals.getOrElse

fun main() {

    val fileName = resourcePath("10.txt")
    val mazes = mutableListOf<ArrayList<ArrayList<Char>>>()
    mazes.add(ArrayList())
    var foundMazes = 0
    File(fileName).readLines().map { it.toCharArray().toTypedArray() }.forEach {
        if (it.isEmpty()) {
            foundMazes++
            mazes.add(ArrayList())
        } else {
            mazes[foundMazes].add(it.toList() as ArrayList<Char>)
        }
    }
    val v = mutableListOf<Long>()
    for (maze in mazes) {
        val robots = maze.mapIndexed { rowNumber, row ->
            row.mapIndexed { columnNumber, ch -> if (ch == '@') Pair(rowNumber, columnNumber) else null }
                .filterNotNull()
        }.flatten()
        val shelters = maze.mapIndexed { rowNumber, row ->
            row.mapIndexed { columnNumber, ch -> if (ch == 'S') Pair(rowNumber, columnNumber) else null }
                .filterNotNull()
        }.flatten()
        // dis indica per ogni robot la distanza minima verso ogni shelter
        val dis = mutableListOf<Map<Pair<Int, Int>, Int>>()
        for (robot in robots) {
            val map = mutableMapOf<Pair<Int, Int>, Int>()
            for (shelter in shelters) {
                val distance = exploreGraph(maze, robot, shelter, null)
                if (distance.isPresent)
                    map[shelter] = distance.get()
            }

            dis.add(map)
        }

        //get minimum robot to shelter distance without duplicate
        // per ogni robot
        v.add(recursiveBestShelter(dis,0, mutableSetOf(),0L))


    }

    println(v.fold(1L) { acc, x -> acc * x })


    // Parte 2
    var accumulator = 1L;
    for (maze in mazes) {
        val robots = maze.mapIndexed { rowNumber, row ->
            row.mapIndexed { columnNumber, ch -> if (ch == '@') Pair(rowNumber, columnNumber) else null }
                .filterNotNull()
        }.flatten()
        val shelters = maze.mapIndexed { rowNumber, row ->
            row.mapIndexed { columnNumber, ch -> if (ch == 'S') Pair(rowNumber, columnNumber) else null }
                .filterNotNull()
        }.flatten()

        val bestDistance = exploreGraphPt2BFS(maze, robots, shelters.toSet())
        accumulator *= bestDistance.getOrElse { 1L }
    }

    println(accumulator)

}

fun recursiveBestShelter(dis:List<Map<Pair<Int, Int>, Int>>,pos:Int,visitedShelter:MutableSet<Pair<Int, Int>>, currentDistance:Long,bestDistance:Long=-1L):Long{

    var bestDistance:Long = bestDistance

    if(visitedShelter.size==dis.size)
        return currentDistance

    for((key, value1) in dis[pos].filter { !visitedShelter.contains(it.key) }){
        visitedShelter.add(key)
        val currentRecursion = recursiveBestShelter(dis,pos+1,visitedShelter,currentDistance + value1,bestDistance)
        if(currentRecursion<bestDistance || bestDistance==-1L)
            bestDistance = currentRecursion
        visitedShelter.remove(key)
    }


    return bestDistance;
}

fun exploreGraph(
    maze: ArrayList<ArrayList<Char>>,
    currentPosition: Pair<Int, Int>,
    shelter: Pair<Int, Int>,
    visitedNodes: MutableSet<Pair<Int, Int>>?,
    bestDistance: Int = -1
): Optional<Int> {
    val visitedNodes = visitedNodes ?: mutableSetOf()
    if(bestDistance!=-1 && visitedNodes.size>bestDistance)
        return Optional.empty()

    if(currentPosition==shelter)
        return Optional.of(visitedNodes.size)



    val positionDirections = mutableListOf(Pair(0, 1), Pair(0, -1), Pair(1, 0), Pair(-1, 0)).filter {
        try {
            return@filter maze[currentPosition.first + it.first][currentPosition.second + it.second] == '.' || maze[currentPosition.first + it.first][currentPosition.second + it.second] == 'S'
        } catch (e: IndexOutOfBoundsException) {
            return@filter false
        }
    }

    if(positionDirections.isEmpty()){
        return Optional.empty()
    }
    var minimumDistance = bestDistance
    for (position in positionDirections){
        val newPosition = Pair(currentPosition.first + position.first, currentPosition.second + position.second)

        if(!visitedNodes.contains(newPosition)){
            visitedNodes.add(newPosition)
            val distance = exploreGraph(maze, newPosition, shelter, visitedNodes,bestDistance)
            if(distance.isPresent && (minimumDistance==-1 || minimumDistance>distance.get())){
                minimumDistance = distance.get()
            }
            visitedNodes.remove(newPosition)
        }
    }
    if(minimumDistance==-1)
        return Optional.empty<Int>()

    return Optional.of(minimumDistance)
}

fun exploreGraphPt2BFS(
    maze: ArrayList<ArrayList<Char>>,
    currentPosition: List<Pair<Int, Int>>,
    shelter: Set<Pair<Int, Int>>
): Optional<Long> {

    val visited = mutableSetOf<List<Pair<Int, Int>>>()
    val queue = ArrayDeque<Pair<List<Pair<Int, Int>>, Long>>()


    val commands = listOf(
        Pair(0, 1),
        Pair(0, -1),
        Pair(1, 0),
        Pair(-1, 0)
    )

    queue.addLast(currentPosition to 0L)
    visited.add(currentPosition)

    while (queue.isNotEmpty()) {

        val (positions, distance) = queue.removeFirst()

        if (shelter.containsAll(positions))
            return Optional.of(distance)

        for ((dx, dy) in commands) {

            val newPosition = positions.map { (x, y) ->

                if (maze[x + dx][y + dy] != '#')
                    Pair(x +dx, y + dy)
                else
                    Pair(x, y)
            }

            if (newPosition.distinct().size < newPosition.size)
                continue

            if (visited.add(newPosition)) {
                queue.addLast(newPosition to (distance + 1))
            }
        }
    }

    return Optional.empty()
}


fun exploreGraphPt2(
    maze: ArrayList<ArrayList<Char>>,
    currentPosition: List<Pair<Int, Int>>,
    shelter: List<Pair<Int, Int>>,
    visitedPositions: MutableSet<List<Pair<Int, Int>>>?,
    bestDistance: Long = -1L
): Optional<Long> {

    val visitedPositions = visitedPositions ?: mutableSetOf()

    if (visitedPositions.isEmpty())
        visitedPositions.add(currentPosition)

    val currentDistance = visitedPositions.size.toLong() - 1L

    if (bestDistance != -1L && currentDistance > bestDistance)
        return Optional.empty()

    if (shelter.containsAll(currentPosition))
        return Optional.of(currentDistance)

    val commands = mutableListOf(
        Pair(0, 1), Pair(0, -1),
        Pair(1, 0), Pair(-1, 0)
    )

    var minimumDistance = -1L

    for (command in commands) {
        val newPosition = currentPosition.map { (x, y) ->

            if (maze[x + command.first][y + command.second] != '#')
                Pair(x + command.first, y + command.second)
            else
                Pair(x, y)
        }

        if (newPosition.distinct().size < newPosition.size)
            continue

        if (!visitedPositions.contains(newPosition)) {
            visitedPositions.add(newPosition)

            val distance = exploreGraphPt2(
                maze,
                newPosition,
                shelter,
                visitedPositions,
                if (minimumDistance == -1L)
                    bestDistance
                else
                    minimumDistance
            )

            visitedPositions.remove(newPosition)

            if (distance.isPresent &&
                (minimumDistance == -1L || minimumDistance > distance.get())
            ) {
                minimumDistance = distance.get()
            }
        }
    }

    if (minimumDistance == -1L)
        return Optional.empty()

    return Optional.of(minimumDistance)
}


