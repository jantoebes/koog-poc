import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.functionalStrategy
import ai.koog.agents.core.dsl.extension.asAssistantMessage
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.prompt.executor.llms.all.simpleAnthropicExecutor
import ai.koog.prompt.executor.clients.anthropic.AnthropicModels
import kotlinx.coroutines.runBlocking
@LLMDescription("Simple multiplier")
class MathTools : ToolSet {
    @Tool
    @LLMDescription("Multiplies two numbers and returns the result")
    fun multiply(a: Int, b: Int): Int {
        val result = a * b
        return result
    }
}

val toolRegistry = ToolRegistry {
    tools(MathTools())
}

fun main(): kotlin.Unit = runBlocking {
// Create an AIAgent instance and provide a system prompt, prompt executor, and LLM
    val mathAgent = AIAgent<String, String>(
        systemPrompt = "You are a precise math assistant.",
        promptExecutor = simpleAnthropicExecutor(Config.anthropicApiKey),
        llmModel = AnthropicModels.Sonnet_4,
        toolRegistry = toolRegistry,
        strategy = functionalStrategy { input -> // Define the agent logic extended with tool calls
            // Send the user input to the LLM
            var responses = requestLLMMultiple(input)

            // Only loop while the LLM requests tools
            while (responses.containsToolCalls()) {
                // Extract tool calls from the response
                val pendingCalls = extractToolCalls(responses)
                // Execute the tools and return the results
                val results = executeMultipleTools(pendingCalls)
                // Send the tool results back to the LLM. The LLM may call more tools or return a final output
                responses = sendMultipleToolResults(results)
            }

            // When no tool calls remain, extract and return the assistant message content from the response
            responses.single().asAssistantMessage().content
        }
    )

// Run the agent with a user input and print the result
    val reply = mathWithTools.run("Please multiply 12.5 and 4, then add 10 to the result.")
    println(reply)
}

