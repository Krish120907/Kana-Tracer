package com.example.n5study.ui.nav

/** Bottom navigation destinations, in tab order. Pure data so unit tests can check them. */
enum class Tab(val route: String, val label: String) {
    HOME("home", "Home"),
    LEARN("learn", "Learn"),
    PRACTICE("practice", "Practice"),
    TEST("test", "Test"),
    PROGRESS("progress", "Progress"),
}

object Routes {
    const val SETTINGS = "settings"
    const val KANA_TRACE = "kana-trace"
    const val FLASHCARDS = "flashcards"
    const val GRAMMAR_DRILL = "grammar-drill"
    const val READING = "reading"
    const val LISTENING = "listening"
}
