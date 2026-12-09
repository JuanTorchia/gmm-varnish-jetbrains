package net.gmmhub.vcl

internal object VclDetection {
    fun matchesByName(name: String): Boolean = name.endsWith(".vcl", ignoreCase = true)
    fun looksLikeVclConfig(text: CharSequence): Boolean =
        text.lineSequence().take(40).any { Regex("""^\s*vcl\s+4\.[01]\s*;""").containsMatchIn(it) }
}
