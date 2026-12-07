import java.io.File


fun main() {
    val fileName = "C:\\Users\\nicol\\IdeaProjects\\advent-of-code-2026\\src\\main\\resources\\05-01.txt"
    var commands = mutableListOf<(Int) -> Int>()
    File(fileName).forEachLine { line ->
        line.split(" ").map { it.slice(1..<it.length - 1) }.forEach {
            Regex("^([0-9]+)$").find(it)?.groupValues?.let { groups ->
                // *10 +x
                commands.add { prev -> (prev * 10 + groups[1].toInt()) }
            }
            Regex("^\\*([0-9]+)$").find(it)?.groupValues?.let { groups ->
                //*x
                commands.add { prev -> prev * groups[1].toInt() }
            }
            Regex("^/([0-9]+)$").find(it)?.groupValues?.let { groups ->
                commands.add { prev -> prev / groups[1].toInt() }
            }
            Regex("^([0-9]+)->([0-9]+)$").find(it)?.groupValues?.let { groups ->
                commands.add { prev ->
                    prev.toString().replace(groups[1], groups[2]).toInt()
                }
            }
            Regex("^oct$").find(it)?.groupValues?.let {
                commands.add { prev ->
                    prev.toString(8).toInt()
                }
            }
            Regex("^bksp$").find(it)?.groupValues?.let {
                commands.add { prev ->
                    prev / 10
                }
            }

        }

    }

    val exploredValues = mutableSetOf<Int>()
    recursive_presses(commands, 0, exploredValues)

    println(exploredValues.sum())

}

fun recursive_presses(
    commands: List<(Int) -> Int>,
    currentValue: Int,
    exploredValues: MutableSet<Int>,
    deepMax: Int? = null,
    deep: Int = 0
) {
    if (deepMax != null && deep >= deepMax)
        return
    for (command in commands) {
        val newValue = command(currentValue)
        //disable pruning if we are with capped deepness

        if (deepMax == null && (newValue in exploredValues || newValue > 9999)) {
            continue
        }

        exploredValues.add(newValue)
        recursive_presses(commands, newValue, exploredValues, deepMax, deep + 1)
    }
}
