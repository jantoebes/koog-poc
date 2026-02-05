import ai.koog.agents.core.agent.AIAgent
import ai.koog.prompt.executor.llms.all.simpleAnthropicExecutor
import ai.koog.prompt.executor.clients.anthropic.AnthropicModels

suspend fun main() {
    simpleAnthropicExecutor(Config.anthropicApiKey).use { executor ->

        val agent = AIAgent(
            promptExecutor = executor,
            llmModel = AnthropicModels.Sonnet_4
        )

        val result = agent.run("Hello! How can you help me?")

        println(result)
    }
}
