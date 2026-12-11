package com.gem.expensetracker.util

import java.util.Locale

private val WHITESPACE = Regex("\\s+")

fun String.toTitleCase(): String {
    val trimmed = this.trim()
    if (trimmed.isEmpty()) return "Uncategorized"
    return trimmed.split(WHITESPACE)
        .filter { it.isNotEmpty() }
        .joinToString(" ") { word ->
            word.lowercase(Locale.getDefault())
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        }
}
