package wordsvirtuoso


fun main() {
    println("Input a 5-letter string:")
    val guess = readln().uppercase()
    if (!validateInput(guess)) return
}

fun validateInput(input: String) : Boolean {
    // check that the input is exactly 5 characters long
    if (input.length != 5) {
        println("The input isn't a 5-letter string.")
        return false
    }
    // check that the input is only A-Z
    if (!input.matches(Regex("^[A-Z]{5}$"))) {
        println("The input has invalid characters.")
        return false
    }
    // check that the input has no repeated characters
    if (!hasUniqueCharacters(input)) {
        println("The input has duplicate letters.")
        return false
    }
    // all good, return true
    println("The input is a valid string.")
    return true
}

fun hasUniqueCharacters(text: String) : Boolean = text.toSet().size == text.length