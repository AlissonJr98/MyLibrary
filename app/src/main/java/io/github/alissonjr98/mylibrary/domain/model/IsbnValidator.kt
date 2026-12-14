package io.github.alissonjr98.mylibrary.domain.model

object IsbnValidator {

    fun normalize(raw: String): String =
        raw.replace("-", "").replace(" ", "").trim().uppercase()

    fun isValid(raw: String): Boolean {
        val clean = normalize(raw)
        return when (clean.length) {
            10 -> isValidIsbn10(clean)
            13 -> isValidIsbn13(clean)
            else -> false
        }
    }

    fun isValidIsbn10(isbn: String): Boolean {
        val clean = normalize(isbn)
        if (clean.length != 10) return false
        var sum = 0
        for (i in 0 until 9) {
            val digit = clean[i].digitToIntOrNull() ?: return false
            sum += digit * (10 - i)
        }
        val last = if (clean[9] == 'X') 10 else clean[9].digitToIntOrNull() ?: return false
        sum += last
        return sum % 11 == 0
    }

    fun isValidIsbn13(isbn: String): Boolean {
        val clean = normalize(isbn)
        if (clean.length != 13 || !clean.all { it.isDigit() }) return false
        var sum = 0
        for (i in 0 until 12) {
            val digit = clean[i].digitToInt()
            sum += if (i % 2 == 0) digit else digit * 3
        }
        val checkDigit = (10 - (sum % 10)) % 10
        return checkDigit == clean[12].digitToInt()
    }
}
