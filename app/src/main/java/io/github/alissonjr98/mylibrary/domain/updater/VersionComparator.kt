package io.github.alissonjr98.mylibrary.domain.updater

object VersionComparator {
    /**
     * Retorna true se [remoteVersion] for estritamente mais nova que [currentVersion].
     * Aceita formatos como "v1.2.3", "1.2.3", "1.2.3-debug".
     */
    fun isNewer(remoteVersion: String, currentVersion: String): Boolean {
        val remoteParts = parseParts(remoteVersion)
        val currentParts = parseParts(currentVersion)
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r != c) return r > c
        }
        return false
    }

    private fun parseParts(raw: String): List<Int> {
        val clean = raw.trim().removePrefix("v").removePrefix("V").substringBefore("-")
        return clean.split(".").map { it.toIntOrNull() ?: 0 }
    }
}
