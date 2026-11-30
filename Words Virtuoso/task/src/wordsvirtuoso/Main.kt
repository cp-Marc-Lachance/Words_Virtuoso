package wordsvirtuoso

import java.io.File
import java.io.FileNotFoundException


fun main(args: Array<String>) {
    // load and verify the files
    if (args.size != 2) {
        println("Error: Wrong number of arguments.")
        return
    }
    val (wordsFilename, candidatesFilename) = args
    val (words, candidates) = readValidatedWordSets(wordsFilename, candidatesFilename) ?: return
    if (!allWordsExist(candidates, words, wordsFilename)) return

    // start the game
    println("Words Virtuoso")
    val secretWord = candidates.random()
    var gameOver = false
    do {
        println("Input a 5-letter word:")
        val input = readln().lowercase()
        when (input) {
            "exit" -> {
                println("The game is over.")
                gameOver = true
            }
            else -> {
                try {
                    validateInput(input)
                    validateWordExists(input, words)
                    val checkedWord = checkWord(input, secretWord)
                    if (checkedWord == secretWord.uppercase()) {
                        println("Correct!")
                        gameOver = true
                    } else {
                        println(checkedWord)
                    }
                } catch (error: IllegalArgumentException) {
                    println(error.message)
                }
            }
        }
    } while (!gameOver)
}

fun checkWord(word: String, haystack: String): String {
    val letters = word.toCharArray()
    var response = ""
    val haystackAsArray = haystack.toCharArray()
    for ((index, letter) in letters.withIndex()) {
        if (haystackAsArray.contains(letter)) {
            response += if (haystackAsArray[index] == letter) {
                letter.uppercaseChar()
            } else {
                letter.lowercaseChar()
            }
        } else {
            response += "_"
        }
    }
    return response
}

fun readValidatedWordSets(wordsFilename: String, candidatesFilename: String): Pair<Set<String>, Set<String>>? {
    val wordLines = readWordsFile(wordsFilename)?.lines() ?: return null
    val candidateLines = readWordsFile(candidatesFilename, "candidate words")?.lines() ?: return null

    if (!validateWordList(wordLines, wordsFilename)) return null
    if (!validateWordList(candidateLines, candidatesFilename)) return null

    return wordLines.map { it.lowercase() }.toSet() to
            candidateLines.map { it.lowercase() }.toSet()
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
        "The input isn't a 5-letter word."
    }
    require(string.matches(Regex("[a-zA-Z]+"))) {
        "One or more letters of the input aren't valid."
    }
    require(hasUniqueCharacters(string.uppercase())) {
        "The input has duplicate letters."
    }
}

fun validateWordExists(word: String, haystack: Set<String>) {
    require(haystack.contains(word)) {
        "The input word isn't included in my words list."
    }
}
fun hasUniqueCharacters(text: String): Boolean = text.toSet().size == text.length