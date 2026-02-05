import java.io.File

object Config {
    val anthropicApiKey: String by lazy {
        System.getenv("ANTHROPIC_API_KEY")
            ?: loadFromEnvFile("ANTHROPIC_API_KEY")
            ?: error("ANTHROPIC_API_KEY not set in environment or .env file")
    }

    private fun loadFromEnvFile(key: String): String? {
        val envFile = File(".env")
        if (!envFile.exists()) return null

        return envFile.readLines()
            .filter { it.isNotBlank() && !it.trim().startsWith("#") }
            .mapNotNull { line ->
                val parts = line.split("=", limit = 2)
                if (parts.size == 2 && parts[0].trim() == key) {
                    parts[1].trim()
                } else null
            }
            .firstOrNull()
    }
}
