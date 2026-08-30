package com.teamsquadx.karigarai.utils

object ImageUtils {
    /**
     * Converts a raw image string to a valid absolute URL or data URI.
     * - Returns directly if it starts with "http" or "data:".
     * - Prepends "data:image/jpeg;base64," if it appears to be a raw base64 string.
     * - Prepends the backend BASE_URL otherwise.
     */
    fun String?.toAbsoluteUrl(): String? {
        if (this == null) return null
        if (this.startsWith("http://", ignoreCase = true) || 
            this.startsWith("https://", ignoreCase = true) || 
            this.startsWith("data:", ignoreCase = true)) {
            return this
        }
        
        // Check if it looks like raw base64 (long string without slashes or file extensions)
        // Adjust the heuristic as needed, e.g. length check or specific chars
        if (this.length > 200 && !this.contains("/") && !this.contains(".")) {
            return "data:image/jpeg;base64,$this"
        }

        // It's likely a relative path
        val baseUrl = "https://karigarai-mw4o.onrender.com"
        return if (this.startsWith("/")) {
            "$baseUrl$this"
        } else {
            "$baseUrl/$this"
        }
    }
}
