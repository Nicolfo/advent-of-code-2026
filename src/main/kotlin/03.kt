package com.tonicminds

import java.io.File

fun main() {

    val fileName = "/Users/nicolfo/Developer/IdeaProjects/advent-of-code-2026/src/main/resources/03-01.txt"
    val table = File(fileName).readLines().map {it.toCharArray()}.toTypedArray()

    for(row in table) {
        println(row)
    }

    var count = 0
    for(i in 0..table.size-1){
        for(j in 0..table[i].size-1) {

                for (x_inc in 1..table.size) {
                    for (y_inc in 1..table.size) {
                        if (x_inc + y_inc > table.size)
                            continue
                        try {
                            if(table[i][j]=='#' && table[i+x_inc][j+y_inc]=='#' && table[i+y_inc][j-x_inc]=='#' && table[i+y_inc+x_inc][j-x_inc+y_inc]=='#' ) {

                                count++;
                            }
                        } catch (e: Exception) {

                        }


                    }

            }
        }
    }
    println(count+ count_squares(table))

    //println(count_squares(table))



}

fun count_squares(table: Array<CharArray>) :Int{
    var count = 0
    for (square_size in 2..table.size ){
        for(i in 0..table.size-square_size){
            for(j in 0..table[i].size-square_size){
                if(table[i][j]=='#' && table[i+square_size-1][j]=='#' && table[i][j+square_size-1]=='#' && table[i+square_size-1][j+square_size-1]=='#' )
                    count++
            }
        }
    }
    return count
}
