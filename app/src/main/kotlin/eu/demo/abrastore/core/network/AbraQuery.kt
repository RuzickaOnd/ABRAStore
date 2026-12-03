package eu.demo.abrastore.core.network

/** Helpers for the ABRA Gen API query language (`where`, `select`, …). */
object AbraQuery {
    /** Quotes a string literal for a `where` expression, escaping single quotes. */
    fun literal(value: String): String = "'" + value.replace("'", "''") + "'"

    /** Wildcard "contains" pattern for `like` (ABRA uses `*`, case-insensitive). */
    fun containsPattern(value: String): String = literal("*" + value.replace("*", "") + "*")
}
