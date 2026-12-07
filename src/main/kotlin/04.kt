import java.io.File

fun main() {
    val fileName = "C:\\Users\\nicol\\IdeaProjects\\advent-of-code-2026\\src\\main\\resources\\04-01.txt"
    var commands = 0;
    File(fileName).forEachLine { line ->
        commands+=extractShortestCommandSize(line)

    }

    // part 2
    var part2Commands = 0;
    File(fileName).readLines().joinToString("").let { line ->
        part2Commands = extractShortestCommandSize(line)
    }
    println(commands)
    println(part2Commands)


}

fun extractShortestCommandSize(line: String): Int {
    for (lineLength in 1..line.length) {
        val splitted = line.chunked(lineLength)

        val mappedChars = Array(lineLength) { mutableSetOf<Char>() }
        splitted.forEach {
            it.chars().toArray().forEachIndexed { index, c ->
                mappedChars[index].add(c.toChar())
            }
        }

        if (mappedChars.map { it.filter { char -> char != '?' } }.all { it.size <=1 }){
            return lineLength
        }

    }
    throw Exception("no solution")
}