package wordsvirtuoso

import java.io.File
import java.io.FileNotFoundException


fun main(args: Array<String>) {
    if (args.size != 2) {
        println("Error: Wrong number of arguments.")
        return
    }
    val (wordsFilename, candidatesFilename) = args
    val wordLines = readWordsFile(wordsFilename)?.lines() ?: return
    val candidateLines = readWordsFile(candidatesFilename, "candidate words")?.lines() ?: return

    if (!validateWordList(wordLines, wordsFilename)) return
    if (!validateWordList(candidateLines, candidatesFilename)) return

    val words = wordLines.map { it.lowercase() }.toSet()
    val candidates = candidateLines.map { it.lowercase() }.toSet()

    if (!allWordsExist(candidates, words, wordsFilename)) return

    println("Words Virtuoso")
}

fun readWordsFile(filename: String, description: String = "words"): String? {
    try {
        return File(filename).readText()
    } catch (_: FileNotFoundException) {
        println("Error: The $description file $filename doesn't exist.")
        return null
    }
}

fun validateWordList(wordList: List<String>, filename: String): Boolean {
    var errorCount = 0
    for (word in wordList) {
        try {
            validateInput(word)
        } catch (_: IllegalArgumentException) {
            errorCount++
        }
    }
    if (errorCount > 0) {
        println("Error: $errorCount invalid words were found in the $filename file.")
        return false
    }
    return true
}

fun allWordsExist(needles: Set<String>, haystack: Set<String>, hayStackFilename: String): Boolean {
    var errorCount = 0
    for (needle in needles) {
        if (!haystack.contains(needle)) {
            errorCount++
        }
    }
    if (errorCount > 0) {
        println("Error: $errorCount candidate words are not included in the $hayStackFilename file.")
        return false
    }
    return true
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