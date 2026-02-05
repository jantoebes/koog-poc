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

fun main() = runBlocking {
// Create an AIAgent instance and provide a system prompt, prompt executor, and LLM
    val mathAgent = AIAgent<String, String>(
        systemPrompt = "You are a precise math assistant.",
        systemPrompt = "You are a precise math assistant.",
        promptExecutor = simpleAnthropicExecutor(Config.anthropicApiKey),
        strategy = functionalStrategy { input -> // Define the agent logic
            // The first LLM call to produce an initial draft based on the user input
            val draft = requestLLM("Draft: $input").asAssistantMessage().content
            // The second LLM call to improve the draft by prompting the LLM again with the draft content
            val improved = requestLLM("Improve and clarify.").asAssistantMessage().content
            // The final LLM call to format the improved text and return the final formatted result
            requestLLM("Format the result as bold.").asAssistantMessage().content
        }
    )

// Run the agent with a user input and print the result
    val result = mathAgent.run("What is 12 × 9?")
    println(result)
    // Run the agent with a user input that requires tool usage
    val reply = mathWithTools.run("Please multiply 12 and 4, then tell me what you did.")
    println("User: Please multiply 12 and 4, then tell me what you did.")
    println("Agent: $reply")
}

