package com.tonicminds

import java.io.File
import kotlin.collections.mutableMapOf

fun main() {
    val fileName = resourcePath("12.txt")
    var currentRoom = 'T'
    var isRecursive = false

    val roomRegex = Regex("""^Room "([A-Za-z0-9])":$""")

    val rooms = mutableMapOf<Char, Pair<MutableList<Array<Char>>, MutableList<Array<Char>>>>()

    File(fileName).readLines().forEach { rawLine ->
        val line = rawLine.trim()
        val match = roomRegex.matchEntire(line)

        when {
            match != null -> {
                currentRoom = match.groupValues[1].first()
                isRecursive = false
                rooms[currentRoom] = Pair(
                    mutableListOf(), mutableListOf()
                )
            }

            line.isBlank() -> {
                if (rooms[currentRoom]?.first?.isNotEmpty() == true) {
                    isRecursive = true
                }
            }

            !isRecursive -> {
                rooms[currentRoom]?.first?.add(
                    line.toCharArray().toTypedArray()
                )
            }

            else -> {
                rooms[currentRoom]?.second?.add(
                    line.toCharArray().toTypedArray()
                )
            }
        }
    }

    val fullDistanceCache = Array<MutableMap<Char, Array<Long>>>(10) { mutableMapOf() }

    for (characters in rooms.keys) {
        fullDistanceCache[9][characters] = calculateEndingDistance(rooms[characters]!!.second)
    }
    //[0] -> up to down
    //[1] -> right to left
    //[2] -> right to up
    //[3] -> right to down
    //[4] -> left to up
    //[5] -> left to down

    println(calculateMinDistance(currentChar = 'T', depth = 0, rooms = rooms, fullDistanceCache)[1] - 1)


}

fun calculateEndingDistance(map: List<Array<Char>>): Array<Long> {
    // elemento dove c'è un . a sinistra
    //[j][0]
    val left = Pair(map.indexOfFirst { it[0] == '.' }, 0)
    // elemento dove c'è un . a destra
    val right = Pair(map.indexOfLast { it[it.size - 1] == '.' }, map.size - 1)

    //colonna dove c'è un .
    val up = Pair(0, map[0].indexOfFirst { it == '.' })
    val down = Pair(map.size - 1, map[map.size - 1].indexOfFirst { it == '.' })
    val result = Array(size = 6) { 0L }
    //[0] -> up to down
    if (up.second == -1 || down.second == -1) result[0] = -1
    else result[0] = calculateDistanceRecursive(map, up, down, up, setOf(up), -1)
    //[1] -> right to left
    if (right.first == -1 || left.first == -1) result[1] = -1
    else result[1] = calculateDistanceRecursive(map, right, left, right, setOf(right), -1)
    //[2] -> right to up
    if (right.first == -1 || up.second == -1) result[2] = -1
    else {
        result[2] = calculateDistanceRecursive(map, right, up, right, setOf(right), -1)
    }
    //[3] -> right to down
    if (right.first == -1 || down.second == -1) result[3] = -1
    else result[3] = calculateDistanceRecursive(map, right, down, right, setOf(right), -1)
    //[4] -> left to up
    if (left.first == -1 || up.second == -1) result[4] = -1
    else result[4] = calculateDistanceRecursive(map, left, up, left, setOf(left), -1)
    //[5] -> left to down
    if (left.first == -1 || down.second == -1) result[5] = -1
    else result[5] = calculateDistanceRecursive(map, left, down, left, setOf(left), -1)






    return result
}


fun calculateDistanceRecursive(
    room: List<Array<Char>>,
    start: Pair<Int, Int>,
    end: Pair<Int, Int>,
    curr: Pair<Int, Int>,
    path: Set<Pair<Int, Int>>,
    best: Long = -1
): Long {
    var best = best
    if (curr == end && (best > path.size || best == -1L)) return path.size.toLong()

    val possiblePositions = listOf<Pair<Int, Int>>(
        Pair(curr.first - 1, curr.second),
        Pair(curr.first + 1, curr.second),
        Pair(curr.first, curr.second - 1),
        Pair(curr.first, curr.second + 1)
    ).filter { it.first >= 0 && it.second >= 0 && it.first < room.size && it.second < room[0]!!.size && room[it.first]!![it.second] != '#' }

    for (pos in possiblePositions) {
        if (!path.contains(pos)) {
            val newPath = path.toMutableSet()
            newPath.add(pos)
            val newBest = calculateDistanceRecursive(room, start, end, pos, newPath, best)
            if (newBest != -1L && (best == -1L || newBest < best)) best = newBest
            newPath.remove(pos)
        }
    }

    return best
}

fun calculateMinDistance(
    currentChar: Char,
    depth: Int,
    rooms: MutableMap<Char, Pair<MutableList<Array<Char>>, MutableList<Array<Char>>>>,
    fullDistanceCache: Array<MutableMap<Char, Array<Long>>>
): Array<Long> {
    //[0] -> up to down
    //[1] -> right to left
    //[2] -> right to up
    //[3] -> right to down
    //[4] -> left to up
    //[5] -> left to down
    if (fullDistanceCache[depth].containsKey(currentChar)) {
        return fullDistanceCache[depth][currentChar]!!
    }


    //check everything is in cache
    for (i in 0..<rooms[currentChar]!!.first.size) {
        for (j in 0..<rooms[currentChar]!!.first[i].size) {
            calculateMinDistance(rooms[currentChar]!!.first[i][j], depth + 1, rooms, fullDistanceCache)
        }
    }
    val distanceCache = fullDistanceCache[depth + 1]

    //calculate distances to all directions -> 0 is not reachable
    //[0] -> up to down
    //[1] -> right to left
    //[2] -> right to up
    //[3] -> right to down
    //[4] -> left to up
    //[5] -> left to down
    // topSet: quelli che hanno almeno un modo di andare su e sono nella prima riga
    val upSet = rooms[currentChar]!!.first[0].mapIndexed { index, ch -> Pair(Pair(0, index), ch) }.filter { (_, ch) ->
        distanceCache[ch]!![0] != -1L || distanceCache[ch]!![2] != -1L || distanceCache[ch]!![4] != -1L
    }.map { it.first }

    // leftSet: quelli che possono andare a sinistra e sono nella prima colonna
    val leftSet = rooms[currentChar]!!.first.mapIndexed { index, it -> Pair(Pair(index, 0), it[0]) }.filter { (_, ch) ->
        distanceCache[ch]!![1] != -1L || distanceCache[ch]!![4] != -1L || distanceCache[ch]!![5] != -1L
    }.map { it.first }

    // bottomSet: quelli che hanno almeno un modo di andare giù e sono nell'ultima riga
    val downSet = rooms[currentChar]!!.first[rooms[currentChar]!!.first.size - 1].mapIndexed { index, ch ->
        Pair(
            Pair(rooms[currentChar]!!.first.size - 1, index), ch
        )
    }.filter { (_, ch) ->
        distanceCache[ch]!![0] != -1L || distanceCache[ch]!![3] != -1L || distanceCache[ch]!![5] != -1L
    }.map { it.first }

    // rightSet: quelli che possono andare a destra e sono nell'ultima colonna
    val rightSet = rooms[currentChar]!!.first.mapIndexed { index, it ->
        Pair(Pair(index, it.size - 1), it[it.size - 1])
    }.filter { (_, ch) ->
        distanceCache[ch]!![1] != -1L || distanceCache[ch]!![2] != -1L || distanceCache[ch]!![3] != -1L
    }.map { it.first }

    val result = Array(size = 6) { -1L }
    //[0] -> up to down
    if (upSet.isNotEmpty() && downSet.isNotEmpty()) {
        var min = -1L
        for (up in upSet) {
            for (down in downSet) {
                //calcola la distanza tra up e down (somma 1, serve per uscire)
                val temp = calculateDistanceRecursive2(
                    rooms[currentChar]!!.first,
                    distanceCache,
                    up,
                    down,
                    Pair(up.first, up.second),
                    mutableSetOf(),
                    Pair(up.first - 1, up.second),
                    Pair(down.first + 1, down.second)
                )

                if (temp != -1L && (min == -1L || temp < min)) min = temp
            }
        }
        result[0] = min
    }
    //[1] -> right to left
    if (rightSet.isNotEmpty() && leftSet.isNotEmpty()) {
        var min = -1L
        for (right in rightSet)
            for (left in leftSet) {
                //calcola la distanza tra right e left
                val temp = calculateDistanceRecursive2(
                    rooms[currentChar]!!.first,
                    distanceCache,
                    right,
                    left,
                    Pair(right.first, right.second),
                    mutableSetOf(),
                    Pair(right.first, right.second + 1),
                    Pair(left.first, left.second - 1)
                )

                if (temp != -1L && (min == -1L || temp < min))
                    min = temp
            }
        result[1] = min
    }
    //[2] -> right to up
    if (rightSet.isNotEmpty() && upSet.isNotEmpty()) {
        var min = -1L
        for (right in rightSet)
            for (up in upSet) {
                //calcola la distanza tra right e left
                val temp = calculateDistanceRecursive2(
                    rooms[currentChar]!!.first,
                    distanceCache,
                    right,
                    up,
                    Pair(right.first, right.second),
                    mutableSetOf(),
                    Pair(right.first, right.second + 1),
                    Pair(up.first - 1, up.second)
                )

                if (temp != -1L && (min == -1L || temp < min))
                    min = temp
            }
        result[2] = min
    }
    //[3] -> right to down
    if (rightSet.isNotEmpty() && downSet.isNotEmpty()) {
        var min = -1L
        for (right in rightSet)
            for (down in downSet) {
                //calcola la distanza tra right e left
                val temp = calculateDistanceRecursive2(
                    rooms[currentChar]!!.first,
                    distanceCache,
                    right,
                    down,
                    Pair(right.first, right.second),
                    mutableSetOf(),
                    Pair(right.first, right.second + 1),
                    Pair(down.first + 1, down.second)
                )
                if (temp != -1L && (min == -1L || temp < min))
                    min = temp
            }
        result[3] = min
    }
    //[4] -> left to up
    if (leftSet.isNotEmpty() && upSet.isNotEmpty()) {
        var min = -1L
        for (left in leftSet)
            for (up in upSet) {
                //calcola la distanza tra right e left
                val temp = calculateDistanceRecursive2(
                    rooms[currentChar]!!.first,
                    distanceCache,
                    left,
                    up,
                    Pair(left.first, left.second),
                    mutableSetOf(),
                    Pair(left.first, left.second - 1),
                    Pair(up.first - 1, up.second)
                )
                if (temp != -1L && (min == -1L || temp < min))
                    min = temp
            }
        result[4] = min
    }
    //[5] -> left to down
    if (leftSet.isNotEmpty() && downSet.isNotEmpty()) {
        var min = -1L
        for (left in leftSet)
            for (down in downSet) {
                //calcola la distanza tra left e down
                val temp = calculateDistanceRecursive2(
                    rooms[currentChar]!!.first,
                    distanceCache,
                    left,
                    down,
                    Pair(left.first, left.second),
                    mutableSetOf(),
                    Pair(left.first, left.second - 1),
                    Pair(down.first + 1, down.second)
                )
                if (temp != -1L && (min == -1L || temp < min))
                    min = temp
            }
        result[5] = min
    }


    fullDistanceCache[depth][currentChar] = result

    return result
}

fun calculateDistanceRecursive2(
    room: MutableList<Array<Char>>,
    distances: Map<Char, Array<Long>>,
    start: Pair<Int, Int>,
    end: Pair<Int, Int>,
    curr: Pair<Int, Int>,
    //(posizione, posizione da cui arrivo): la stessa stanza puo' essere attraversata da lati diversi
    path: Set<Pair<Pair<Int, Int>, Pair<Int, Int>>>,
    prev: Pair<Int, Int>,
    //cella fuori dalla griglia dopo end: ci arrivo solo dopo aver pagato l'attraversamento di end
    exit: Pair<Int, Int>,
    best: Long = -1,
    currentCost: Long = 0L
): Long {
    var best = best
    //calcola il costo
    if (curr == exit) return if (best > currentCost || best == -1L) currentCost else best

    val possiblePositions = mutableSetOf<Triple<Int, Int, Long>>()
    val positionDifference = Pair(curr.first - prev.first, curr.second - prev.second)

    //[0] -> up to down
    //[1] -> right to left
    //[2] -> right to up
    //[3] -> right to down
    //[4] -> left to up
    //[5] -> left to down

    //arrivo da destra(colonna piu bassa di prima)
    if (positionDifference.second < 0) {
        //controllo tutto quello che passa per destra e nel caso lo aggiungo
        //left
        if (distances[room[curr.first][curr.second]]!![1] > 0L) {
            possiblePositions.add(Triple(curr.first, curr.second - 1, distances[room[curr.first][curr.second]]!![1]))
        }
        //up
        if (distances[room[curr.first][curr.second]]!![2] > 0L) {
            possiblePositions.add(Triple(curr.first - 1, curr.second, distances[room[curr.first][curr.second]]!![2]))
        }
        //down
        if (distances[room[curr.first][curr.second]]!![3] > 0L) {
            possiblePositions.add(Triple(curr.first + 1, curr.second, distances[room[curr.first][curr.second]]!![3]))
        }
    }
    //arrivo da sinistra(colonna piu alta di prima)
    if (positionDifference.second > 0) {
        //right
        if (distances[room[curr.first][curr.second]]!![1] > 0L) {
            possiblePositions.add(Triple(curr.first, curr.second + 1, distances[room[curr.first][curr.second]]!![1]))
        }
        //up
        if (distances[room[curr.first][curr.second]]!![4] > 0L) {
            possiblePositions.add(Triple(curr.first - 1, curr.second, distances[room[curr.first][curr.second]]!![4]))
        }
        //down
        if (distances[room[curr.first][curr.second]]!![5] > 0L) {
            possiblePositions.add(Triple(curr.first + 1, curr.second, distances[room[curr.first][curr.second]]!![5]))
        }
    }
    // arrivo dal basso(riga piu bassa di prima)
    if (positionDifference.first < 0) {
        //right
        if (distances[room[curr.first][curr.second]]!![3] > 0L) {
            possiblePositions.add(Triple(curr.first, curr.second + 1, distances[room[curr.first][curr.second]]!![3]))
        }
        //left
        if (distances[room[curr.first][curr.second]]!![5] > 0L) {
            possiblePositions.add(Triple(curr.first, curr.second - 1, distances[room[curr.first][curr.second]]!![5]))
        }
        //up
        if (distances[room[curr.first][curr.second]]!![0] > 0L) {
            possiblePositions.add(Triple(curr.first - 1, curr.second, distances[room[curr.first][curr.second]]!![0]))
        }
    }
    //arrivo dall'alto(riga piu alta di prima)
    if (positionDifference.first > 0) {
        //right
        if (distances[room[curr.first][curr.second]]!![2] > 0L) {
            possiblePositions.add(Triple(curr.first, curr.second + 1, distances[room[curr.first][curr.second]]!![2]))
        }
        //left
        if (distances[room[curr.first][curr.second]]!![4] > 0L) {
            possiblePositions.add(Triple(curr.first, curr.second - 1, distances[room[curr.first][curr.second]]!![4]))
        }
        //down
        if (distances[room[curr.first][curr.second]]!![0] > 0L) {
            possiblePositions.add(Triple(curr.first + 1, curr.second, distances[room[curr.first][curr.second]]!![0]))
        }
    }



    for (pos in possiblePositions.filter {
        (it.first >= 0 && it.second >= 0 && it.first < room.size && it.second < room.size) || (curr == end && Pair(
            it.first,
            it.second
        ) == exit)
    }) {
        if (best != -1L && currentCost + pos.third > best)
            continue
        if (!path.contains(Pair(Pair(pos.first, pos.second), curr))) {
            val newPath = path.toMutableSet()
            newPath.add(Pair(Pair(pos.first, pos.second), curr))
            val newBest = calculateDistanceRecursive2(
                room,
                distances,
                start,
                end,
                Pair(pos.first, pos.second),
                newPath,
                curr,
                exit,
                best,
                currentCost + pos.third
            )
            if (newBest != -1L && (best == -1L || newBest < best)) best = newBest
            newPath.remove(Pair(Pair(pos.first, pos.second), curr))
        }
    }

    return best
}