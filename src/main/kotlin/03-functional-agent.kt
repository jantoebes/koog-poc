import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.functionalStrategy
import ai.koog.agents.core.dsl.extension.*
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.tools.reflect.ToolSet
import ai.koog.agents.core.tools.reflect.asTools
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.prompt.executor.llms.all.simpleAnthropicExecutor
import ai.koog.prompt.executor.clients.anthropic.AnthropicModels
import kotlinx.coroutines.runBlocking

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
    // Create tool registry with math tools
    val toolRegistry = ToolRegistry {
        tools(MathTools().asTools())
    }

    // Create an AIAgent instance with functional strategy and manual tool handling
    val mathAgent = AIAgent<String, String>(
        systemPrompt = "You are a precise math assistant.",
        promptExecutor = simpleAnthropicExecutor(Config.anthropicApiKey),
        llmModel = AnthropicModels.Sonnet_4,
        toolRegistry = toolRegistry,
        strategy = functionalStrategy { input: String ->
            /**
             * Flow Diagram:
             * User Input: "Please multiply 12 and 4"
             *     ↓
             * requestLLMMultiple() → LLM denkt: "Ik moet multiply() aanroepen"
             *     ↓
             * containsToolCalls() = true
             *     ↓
             * extractToolCalls() → [multiply(12, 4)]
             *     ↓
             * executeMultipleTools() → [48]
             *     ↓
             * sendMultipleToolResults() → LLM krijgt resultaat: 48
             *     ↓
             * containsToolCalls() = false (LLM is klaar)
             *     ↓
             * Return: "I multiplied 12 and 4, which equals 48"
             */
            var responses = requestLLMMultiple(input)

            while (responses.containsToolCalls()) {
                val pendingCalls = extractToolCalls(responses)

                val results = executeMultipleTools(pendingCalls)

                responses = sendMultipleToolResults(results)
            }

            responses.single().asAssistantMessage().content
        }
    )

    // Run the agent with a user input and print the result
    val reply = mathAgent.run("Please multiply 12 and 4, then tell me what you did.")
    println(reply)
}
