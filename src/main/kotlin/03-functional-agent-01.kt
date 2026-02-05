import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.functionalStrategy
import ai.koog.agents.core.dsl.extension.asAssistantMessage
import ai.koog.agents.core.dsl.extension.requestLLM
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.tools.reflect.ToolSet
import ai.koog.agents.core.tools.reflect.asTools
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.prompt.executor.llms.all.simpleAnthropicExecutor
import ai.koog.prompt.executor.clients.anthropic.AnthropicModels
import kotlinx.coroutines.runBlocking

/**
 * Functional agents provide lightweight agent logic without building complex strategy graphs.
 */

// Tool definition for math operations
@LLMDescription("Simple multiplier")
class MathTools : ToolSet {
    @Tool
    @LLMDescription("Multiplies two numbers and returns the result")
    fun multiply(a: Int, b: Int): Int {
        return a * b
    }
}


fun main() = runBlocking {
    val mathAgent = AIAgent<String, String>(
        systemPrompt = "You are a precise math assistant.",
        promptExecutor = simpleAnthropicExecutor(Config.anthropicApiKey),
        llmModel = AnthropicModels.Sonnet_4,
        strategy = functionalStrategy { input -> // Define the agent logic
            // Make one LLM call
            val response = requestLLM(input)
            // Extract and return the assistant message content from the response
            response.asAssistantMessage().content
        }
    )

    val result = mathAgent.run("What is 12 × 9?")

    println(result)
}

