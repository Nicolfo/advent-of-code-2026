import org.ejml.dense.row.CommonOps_DDRM
import org.ejml.dense.row.misc.RrefGaussJordanRowPivot_DDRM
import java.io.File
    import org.ejml.simple.SimpleMatrix

    fun main() {
        val fileName = "C:\\Users\\nicol\\IdeaProjects\\advent-of-code-2026\\src\\main\\resources\\07-01.txt"
        val VAR_TO_NAME = mutableMapOf<String, Int>()
        var counter = 0
        val a = mutableMapOf<Int, Array<Double>>()
        val variables = Regex("([A-Z]+)").findAll(File(fileName).readText()).map { it.value }.toSet().count()
        val equation_count = File(fileName).readLines().size
        val b = Array(equation_count) { 0.0 }
        val b1 = Array(equation_count) { 0.0 }
        File(fileName).forEachLine { line ->
            val zeroes = Array(variables) { 0.0 }
            Regex("([A-Z]+) is at (-?[0-9]+,-?[0-9]+)").find(line)?.groupValues?.let {
                if(!VAR_TO_NAME.containsKey(it[1]))
                    VAR_TO_NAME[it[1]] = counter++
                zeroes[VAR_TO_NAME[it[1]]!!]=1.0
                b[a.size]=it[2].split(",")[0].toDouble()
                b1[a.size]=it[2].split(",")[1].toDouble()
                a[a.size]=zeroes
            }
            Regex("([A-Z]+) is ([+,-]?[0-9]+,[+,-]?[0-9]+) from ([A-Z]+)").find(line)?.groupValues?.let {
                // B-A=q

                if(!VAR_TO_NAME.containsKey(it[1]))
                    VAR_TO_NAME[it[1]] = counter++
                if(!VAR_TO_NAME.containsKey(it[3]))
                    VAR_TO_NAME[it[3]] = counter++
                zeroes[VAR_TO_NAME[it[1]]!!]=1.0
                zeroes[VAR_TO_NAME[it[3]]!!]=-1.0
                b[a.size]=it[2].split(",")[0].toDouble()
                b1[a.size]=it[2].split(",")[1].toDouble()
                a[a.size]=zeroes
            }
            Regex("([A-Z]+) is between ([A-Z]+) and ([A-Z]+)").find(line)?.groupValues?.let {
                // a = b/2 + c/2 => a-b/2 -c/2 = 0
                if(!VAR_TO_NAME.containsKey(it[1]))
                    VAR_TO_NAME[it[1]] = counter++
                if(!VAR_TO_NAME.containsKey(it[2]))
                    VAR_TO_NAME[it[2]] = counter++
                if(!VAR_TO_NAME.containsKey(it[3]))
                    VAR_TO_NAME[it[3]] = counter++

                zeroes[VAR_TO_NAME[it[1]]!!]=1.0
                zeroes[VAR_TO_NAME[it[2]]!!]=-0.5
                zeroes[VAR_TO_NAME[it[3]]!!]=-0.5
                b[a.size]=0.0
                b1[a.size]=0.0
                a[a.size]=zeroes



            }
        }


        val A = SimpleMatrix(
            a.map { it.value.toDoubleArray() }.toTypedArray()
        ).concatColumns(
            SimpleMatrix(b.toDoubleArray()),
            SimpleMatrix(b1.toDoubleArray())
        )

        RrefGaussJordanRowPivot_DDRM().reduce(A.ddrm, variables)
        println(A)
        // TRYHARD PER VEDERE SE CONTIENE LA SOL
        println("Shovel position, ${findVarValue(VAR_TO_NAME["SHOVEL"]!!, variables, A)}")
        println("X position, ${findVarValue(VAR_TO_NAME["X"]!!, variables, A)}")


    }

fun findVarValue(
    target:Int,
    variables:Int,
    reduced:SimpleMatrix,
):Pair<Double, Double>{
    val zeroes = Array(variables) { 0.0 }
    zeroes[target]=1.0

    for (i in 0..reduced.numRows){
        var found = true
        for (j in 0..<variables){
            if(reduced.get(i,j)!=zeroes[j]){
                found = false
                break
            }
        }
        if(found){
            return Pair(reduced.get(i,variables),reduced.get(i,variables+1))
        }
    }
   return Pair(0.0,0.0)

}