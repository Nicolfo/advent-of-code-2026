import com.tonicminds.resourcePath
import java.io.File
import kotlin.collections.forEach

fun main() {

    val fileName = resourcePath("09-01.txt")
    val costs = mapOf(
        'F' to 5,
        'L' to 11,
        'J' to 13,
        '7' to 7,
        '-' to 3,
        '|' to 2,
    )
    val table = File(fileName).readLines().map { it.toCharArray().toTypedArray() }.toTypedArray()
    val getValue = { x: Int, y: Int ->
        if (x < 0 || y < 0 || x >= table[0].size || y >= table.size)
            '#'
        else
            table[y][x]
    }
    val isLeftConnectable = { x: Int, y: Int ->
        getValue(x - 1, y) == '-' || getValue(x - 1, y) == 'F' || getValue(x - 1, y) == 'L' || getValue(x - 1, y) == '.'
    }
    val isRightConnectable = { x: Int, y: Int ->
        getValue(x + 1, y) == '-' || getValue(x + 1, y) == '7' || getValue(x + 1, y) == 'J' || getValue(x + 1, y) == '.'
    }
    val isUpConnectable = { x: Int, y: Int ->
        getValue(x, y - 1) == '|' || getValue(x, y - 1) == '7' || getValue(x, y - 1) == 'F' || getValue(x, y - 1) == '.'
    }
    val isDownConnectable = { x: Int, y: Int ->
        getValue(x, y + 1) == '|' || getValue(x, y + 1) == 'J' || getValue(x, y + 1) == 'L' || getValue(x, y + 1) == '.'
    }


    // Parte 1
    if (!propagate(table, mutableListOf(), isLeftConnectable, isRightConnectable, isUpConnectable, isDownConnectable)) {
        println("Input contraddittorio")
        return
    }
    println("____")

    val res = recursiveFix(
        table,
        Pair(0, 0),
        Pair(0, 0),
        0,
        isLeftConnectable,
        isRightConnectable,
        isUpConnectable,
        isDownConnectable
    )
    println(res)
    var cost: Long = 0
    for (i in 0..<table.size) {
        for (j in 0..<table[i].size) {
            print(getValue(j, i))
            cost += (i + 1 + j * 1000) * (costs[getValue(j, i)] ?: 0)
        }
        println()
    }
    println("____")


    println(cost)

}

fun propagate(
    table: Array<Array<Char>>,
    changed: MutableList<Pair<Int, Int>>,
    isLeftConnectable: (Int, Int) -> Boolean,
    isRightConnectable: (Int, Int) -> Boolean,
    isUpConnectable: (Int, Int) -> Boolean,
    isDownConnectable: (Int, Int) -> Boolean
): Boolean {
    val getValue = { x: Int, y: Int ->
        if (x < 0 || y < 0 || x >= table[0].size || y >= table.size)
            '#'
        else
            table[y][x]
    }
    val isLeftConnected = { x: Int, y: Int ->
        getValue(x - 1, y) == '-' || getValue(x - 1, y) == 'F' || getValue(x - 1, y) == 'L'
    }
    val isRightConnected = { x: Int, y: Int ->
        getValue(x + 1, y) == '-' || getValue(x + 1, y) == '7' || getValue(x + 1, y) == 'J'
    }
    val isUpConnected = { x: Int, y: Int ->
        getValue(x, y - 1) == '|' || getValue(x, y - 1) == '7' || getValue(x, y - 1) == 'F'
    }
    val isDownConnected = { x: Int, y: Int ->
        getValue(x, y + 1) == '|' || getValue(x, y + 1) == 'J' || getValue(x, y + 1) == 'L'
    }

    var changes = true

    while (changes) {
        changes = false

        for (y in 0..<table.size) {
            for (x in 0..<table[y].size) {
                if (getValue(x, y) != '.')
                    continue

                // Contraddizione: meno di 2 lati collegabili oppure più di 2 vicini che puntano qui
                val connectable = listOf(
                    isUpConnectable(x, y), isDownConnectable(x, y), isLeftConnectable(x, y), isRightConnectable(x, y)
                ).count { it }
                val connected = listOf(
                    isUpConnected(x, y), isDownConnected(x, y), isLeftConnected(x, y), isRightConnected(x, y)
                ).count { it }
                if (connectable < 2 || connected > 2) return false

                val value = when {
                    // Connessioni sopra e sotto
                    isUpConnected(x, y) && isDownConnected(x, y) -> '|'

                    // Connessioni sinistra e destra
                    isLeftConnected(x, y) && isRightConnected(x, y) -> '-'

                    // Connessioni sopra e destra
                    isUpConnected(x, y) && isRightConnected(x, y) -> 'L'

                    // Connessioni sopra e sinistra
                    isLeftConnected(x, y) && isUpConnected(x, y) -> 'J'

                    // Connessioni sinistra e sotto
                    isLeftConnected(x, y) && isDownConnected(x, y) -> '7'

                    // Connessioni destra e sotto
                    isRightConnected(x, y) && isDownConnected(x, y) -> 'F'


                    // Cornered sopra, sotto e destra o sinistra
                    !isUpConnectable(x, y) && !isDownConnectable(x, y) &&
                            (!isRightConnectable(x, y) || !isLeftConnectable(x, y)) -> '-'

                    // Cornered destra, sinistra e sopra o sotto
                    !isRightConnectable(x, y) && !isLeftConnectable(x, y) &&
                            (!isUpConnectable(x, y) || !isDownConnectable(x, y)) -> '|'

                    // Cornered sopra e sinistra
                    !isUpConnectable(x, y) && !isLeftConnectable(x, y) -> 'F'

                    // Cornered sopra e destra
                    !isUpConnectable(x, y) && !isRightConnectable(x, y) -> '7'

                    // Cornered sotto e sinistra
                    !isDownConnectable(x, y) && !isLeftConnectable(x, y) -> 'L'

                    // Cornered sotto e destra
                    !isDownConnectable(x, y) && !isRightConnectable(x, y) -> 'J'

                    // Cornered destra e sinistra
                    !isRightConnectable(x, y) && !isLeftConnectable(x, y) -> '|'

                    // Cornered sopra e sotto
                    !isUpConnectable(x, y) && !isDownConnectable(x, y) -> '-'

                    else -> continue
                }
                table[y][x] = value
                changed.add(Pair(x, y))
                changes = true
            }
        }
    }
    return true
}


fun allConnected(table: Array<Array<Char>>): Boolean {
    val exits = { x: Int, y: Int ->
        if (table[y][x] == '.')
            listOf(Pair(x + 1, y), Pair(x - 1, y), Pair(x, y + 1), Pair(x, y - 1))
        else
            getPossibleDirection(table[y][x], x, y)
    }
    val visited = mutableSetOf(Pair(0, 0))
    val toVisit = mutableListOf(Pair(0, 0))
    while (toVisit.isNotEmpty()) {
        val curr = toVisit.removeLast()
        for (next in exits(curr.first, curr.second)) {
            val (x, y) = next
            if (x < 0 || y < 0 || y >= table.size || x >= table[y].size) continue
            // il vicino deve poter uscire verso questa cella
            if (next in visited || !exits(x, y).contains(curr)) continue
            visited.add(next)
            toVisit.add(next)
        }
    }
    return visited.size == table.sumOf { row -> row.count { it != '#' } }
}

fun recursiveFix(
    table: Array<Array<Char>>,
    curr: Pair<Int, Int>,
    prev: Pair<Int, Int>,
    depth: Int,
    isLeftConnectable: (Int, Int) -> Boolean,
    isRightConnectable: (Int, Int) -> Boolean,
    isUpConnectable: (Int, Int) -> Boolean,
    isDownConnectable: (Int, Int) -> Boolean
): Boolean {
    val (x, y) = curr

    if (depth >= table.size * table.size || curr==Pair(0,0)&&prev!=Pair(0,0)) {
        val prevCheck = table.any { it.any { it == '.' } }
        if (prevCheck) return false
        val coverageMap = Array(table.size) { Array(table[0].size) { 0 } }
        for ((i, element) in table.withIndex())
            for ((j, element1) in element.withIndex())
                if (element1 == '#')
                    coverageMap[i][j] = 1
        recursiveCheckCoverage(table, Pair(0, 0), Pair(0, 0), coverageMap)

        return coverageMap.all { it.all { it == 1 } }
    }



    val direction = getPossibleDirection(table[y][x], x, y).toMutableList()

    if (direction.isEmpty()) {
        val options = mutableListOf<Char>()
        when (Pair(prev.first - curr.first, prev.second - curr.second)) {
            //arrivo da destra
            Pair(1, 0) -> {
                if (isUpConnectable(x, y))
                    options.add('L')
                if (isLeftConnectable(x, y))
                    options.add('-')
                if (isDownConnectable(x, y))
                    options.add('F')
            }
            //arrivo da sinistra
            Pair(-1, 0) -> {
                if (isUpConnectable(x, y))
                    options.add('J')
                if (isRightConnectable(x, y))
                    options.add('-')
                if (isDownConnectable(x, y))
                    options.add('7')
            }
            //arrivo da sopra
            Pair(0, -1) -> {
                if (isLeftConnectable(x, y))
                    options.add('J')
                if (isDownConnectable(x, y))
                    options.add('|')
                if (isRightConnectable(x, y))
                    options.add('L')
            }
            // arrivo da sotto
            Pair(0, 1) -> {
                if (isLeftConnectable(x, y))
                    options.add('7')
                if (isUpConnectable(x, y))
                    options.add('|')
                if (isRightConnectable(x, y))
                    options.add('F')
            }
        }
        if(options.isEmpty()) return false

        for (character in options) {
            val next = getPossibleDirection(character, x, y).firstOrNull { it != prev }
            if(next == null) continue

            table[y][x] = character

            // Rilancia la fase 1: se porta a una contraddizione il ramo muore subito
            val changed = mutableListOf<Pair<Int, Int>>()
            val result = propagate(
                table,
                changed,
                isLeftConnectable,
                isRightConnectable,
                isUpConnectable,
                isDownConnectable
            ) && allConnected(table) && recursiveFix(
                table,
                next,
                curr,
                depth + 1,
                isLeftConnectable,
                isRightConnectable,
                isUpConnectable,
                isDownConnectable
            )
            if(result) return true
            // Annulla la scelta e tutto quello che la propagazione ha riempito
            changed.forEach { (cx, cy) -> table[cy][cx] = '.' }
            table[y][x] = '.'

        }
    } else {
        direction.remove(prev)
        return recursiveFix(
            table,
            direction.first(),
            curr,
            depth + 1,
            isLeftConnectable,
            isRightConnectable,
            isUpConnectable,
            isDownConnectable
        )
    }
    return false
}

fun recursiveCheckCoverage(
    table: Array<Array<Char>>,
    curr: Pair<Int, Int>,
    prev: Pair<Int, Int>,
    coverageMap: Array<Array<Int>>
) {
    val (x, y) = curr

    if (y >= table.size || curr == Pair(0, 0) && prev != Pair(0, 0))
        return
    if (table[y][x] == '#') {
        val newX = (x + 1) % table[y].size
        val newY = if (newX == 0) y + 1 else y
        recursiveCheckCoverage(table, Pair(newX, newY), curr, coverageMap)
        return
    }


    val direction = getPossibleDirection(table[y][x], x, y).toMutableList()

    direction.removeIf { coverageMap[it.second][it.first] > 1 }
    direction.remove(prev)


    if (curr == Pair(0, 0) && prev == Pair(0, 0)) {
        coverageMap[direction.first().second][direction.first().first]++
        recursiveCheckCoverage(table, Pair(direction.first().first, direction.first().second), curr, coverageMap)
    } else
        for ((x1, y1) in direction) {
            coverageMap[y1][x1]++
            recursiveCheckCoverage(table, Pair(x1, y1), curr, coverageMap)
        }
}

fun getPossibleDirection(char: Char, x: Int, y: Int): List<Pair<Int, Int>> {
    val direction = mutableListOf<Pair<Int, Int>>()
    if (char == '|') {
        direction.add(Pair(x, y - 1))
        direction.add(Pair(x, y + 1))
    }
    if (char == '-') {
        direction.add(Pair(x + 1, y))
        direction.add(Pair(x - 1, y))
    }
    if (char == 'L') {
        direction.add(Pair(x + 1, y))
        direction.add(Pair(x, y - 1))
    }
    if (char == 'F') {
        direction.add(Pair(x + 1, y))
        direction.add(Pair(x, y + 1))
    }
    if (char == 'J') {
        direction.add(Pair(x, y - 1))
        direction.add(Pair(x - 1, y))
    }
    if (char == '7') {
        direction.add(Pair(x - 1, y))
        direction.add(Pair(x, y + 1))
    }
    return direction
}
