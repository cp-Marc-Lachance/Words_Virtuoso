package wordsvirtuoso

import java.io.File
import java.io.FileNotFoundException

data class GuessResult(val word: String, val hint: String, val notUsed: MutableSet<Char> = mutableSetOf())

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
    val guesses = mutableListOf<String>()
    val usedLetters = mutableSetOf<Char>()
    val startTime = System.currentTimeMillis()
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
                    guesses.add(checkedWord.hint)
                    println(guesses.joinToString("\n"))
                    if (checkedWord.word == secretWord.uppercase()) {
                        println("Correct!")
                        if (guesses.size == 1) {
                            println("Amazing luck! The solution was found at once.")
                        } else {
                            val endTime = System.currentTimeMillis()
                            println("The solution was found after ${guesses.size} tries in ${(endTime - startTime) / 1000} seconds.")
                        }
                        gameOver = true
                    } else {
                        usedLetters.addAll(checkedWord.notUsed)
                        println(setColor(usedLetters.sorted().joinToString("").uppercase(), "azure"))
                    }
                } catch (error: IllegalArgumentException) {
                    println(error.message)
                }
            }
        }
    } while (!gameOver)
}

fun checkWord(word: String, haystack: String): GuessResult {
    val letters = word.toCharArray()
    var hint = ""
    val notUsed = mutableSetOf<Char>()
    val haystackAsArray = haystack.toCharArray()
    for ((index, letter) in letters.withIndex()) {
        hint += setColor(
            letter.uppercaseChar().toString(),
            if (haystackAsArray.contains(letter)) {
                if (haystackAsArray[index] == letter) "green" else "yellow"
            } else {
                notUsed.add(letter)
                "grey"
            }
        )
    }
    return GuessResult(word.uppercase(), hint, notUsed)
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

fun setColor(text: String, color: String = "grey") = when(color) {
    "azure" -> "\u001b[48:5:14m$text\u001b[0m"
    "green" -> "\u001b[48:5:10m$text\u001b[0m"
    "yellow" -> "\u001b[48:5:11m$text\u001b[0m"
    else -> "\u001b[48:5:7m$text\u001b[0m"
}