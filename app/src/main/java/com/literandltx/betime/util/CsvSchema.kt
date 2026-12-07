package com.literandltx.betime.util

internal object CsvSchema {
    const val SECTION_LABELS = "--- LABELS ---"
    const val SECTION_RECORDS = "--- RECORDS ---"
    const val SECTION_TIMER_OPTIONS = "--- TIMER_OPTIONS ---"

    val labelColumns = listOf(
        "id",
        "parentId",
        "name",
        "colorArgb",
        "orderIndex",
        "isUncertainOnly",
        "isArchived"
    )

    val recordColumns = listOf(
        "id",
        "value",
        "startTimestamp",
        "labelId",
        "dateTimeMode"
    )

    val timerOptionColumns = listOf(
        "id",
        "value"
    )

    fun escape(value: Any?): String {
        if (value == null) return ""
        val str = value.toString()
        return if (str.contains(',') || str.contains('"') || str.contains('\n') || str.contains('\r')) {
            "\"${str.replace("\"", "\"\"")}\""
        } else {
            str
        }
    }

    fun formatRow(values: List<Any?>): String = values.joinToString(",") { escape(it) }

    fun parseLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0

        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        current.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(c)
            }
            i++
        }
        result.add(current.toString())
        return result
    }
}

internal class CsvRow(
    private val headerIndex: Map<String, Int>,
    private val values: List<String>
) {
    fun getString(column: String): String? =
        headerIndex[column]?.let { values.getOrNull(it) }

    fun getInt(column: String): Int? =
        getString(column)?.takeIf { it.isNotBlank() }?.toIntOrNull()

    fun getLong(column: String): Long? =
        getString(column)?.takeIf { it.isNotBlank() }?.toLongOrNull()

    fun getBoolean(column: String): Boolean? =
        getString(column)?.takeIf { it.isNotBlank() }?.lowercase()?.toBooleanStrictOrNull()

    inline fun <reified T : Enum<T>> getEnum(column: String, default: T): T {
        val raw = getString(column)?.takeIf { it.isNotBlank() } ?: return default
        return enumValues<T>().firstOrNull { it.name == raw } ?: default
    }
}