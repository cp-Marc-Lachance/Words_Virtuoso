package wordsvirtuoso

import java.io.File
import java.io.FileNotFoundException
import kotlin.system.exitProcess


fun main() {
    val wordsFiles = readln().split(" ")
    if (wordsFiles.count() != 2) {
        println("Error: Wrong number of arguments.")
        exitProcess(1)
    }
    var errorCount = 0
    try {
        val wordsFile = File(wordsFiles[0]).readText()
        val words = wordsFile.lines()
        for (word in words) {
            try {
                validateInput(word)
            } catch (_: IllegalArgumentException) {
                errorCount++
            }
        }
        if (errorCount > 0) {
            println("Warning: $errorCount invalid words were found in the ${wordsFiles[0]} file.")
        }
    } catch (error: FileNotFoundException) {
        println("Error: The words file ${error.message} doesn't exist.")
    }
    println("Words Virtuoso")

//    println("Input a 5-letter string:")
//    val guess = readln().uppercase()
//    if (!validateInput(guess)) return
}

fun validateInput(string: String) {
    require(string.length == 5) {
        "The input isn't a 5-letter string."
    }
    require(string.matches(Regex("[a-zA-Z]+"))) {
        "The input has invalid characters."
    }
    require(hasUniqueCharacters(string.uppercase())) {
        "The input has duplicate letters."
    }
}

fun hasUniqueCharacters(text: String): Boolean = text.toSet().size == text.length