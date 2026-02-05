import ai.koog.agents.core.agent.AIAgent
import ai.koog.prompt.executor.llms.all.simpleAnthropicExecutor
import ai.koog.prompt.executor.clients.anthropic.AnthropicModels

/**
 * Minimale AI Agent - Getting Started
 * 
 * Dit is de simpelste vorm van een agent:
 * - Geen system prompt
 * - Geen tools
 * - Alleen een executor en model
 */
suspend fun main() {
    // Haal de API key op via Config
    simpleAnthropicExecutor(Config.anthropicApiKey).use { executor ->
        
        // Creëer een agent met alleen de essentiële parameters
        val agent = AIAgent(
            promptExecutor = executor,
            llmModel = AnthropicModels.Sonnet_4
        )

        // Run de agent met een simpele vraag
        val result = agent.run("Hello! How can you help me?")
        println(result)
    }
}
