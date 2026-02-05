import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.functionalStrategy
import ai.koog.agents.core.tools.Tool
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.tools.ToolSet
import ai.koog.agents.core.tools.annotation.LLMDescription
import ai.koog.prompt.executor.llms.all.simpleAnthropicExecutor
import ai.koog.prompt.executor.clients.anthropic.AnthropicModels
import kotlinx.coroutines.runBlocking

/**
 * Functional Agent Examples
 * 
 * Functional agents provide lightweight agent logic without building complex strategy graphs.
 * The agent logic is implemented as a lambda function that handles:
 * - User input
 * - LLM interaction
 * - Optional tool calls
 * - Final output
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
    // Example 1: Minimal functional agent with single LLM call
    minimalFunctionalAgent()
    
    println("\n" + "=".repeat(80) + "\n")
    
    // Example 2: Functional agent with multiple sequential LLM calls
    multipleSequentialCalls()
    
    println("\n" + "=".repeat(80) + "\n")
    
    // Example 3: Functional agent with tool support
    agentWithTools()
}

/**
 * Example 1: Minimal functional agent
 * 
 * This agent:
 * - Makes a single LLM call
 * - Returns the assistant message content
 * - No tools, just simple request-response
 */
suspend fun minimalFunctionalAgent() {
    println("=== Example 1: Minimal Functional Agent ===\n")
    
    // Create an AIAgent instance and provide system prompt, executor, and LLM
    val mathAgent = AIAgent<String, String>(
        systemPrompt = "You are a precise math assistant.",
        promptExecutor = simpleAnthropicExecutor(Config.anthropicApiKey),
        llmModel = AnthropicModels.Sonnet_4,
        strategy = functionalStrategy { input ->
            // Make one LLM call
            val response = requestLLM(input)
            // Extract and return the assistant message content
            response.asAssistantMessage().content
        }
    )
    
    // Run the agent with a user input and print the result
    val result = mathAgent.run("What is 12 × 9?")
    println("User: What is 12 × 9?")
    println("Agent: $result")
}

/**
 * Example 2: Multiple sequential LLM calls
 * 
 * This agent:
 * - Makes multiple sequential LLM calls
 * - Each call builds upon the previous response
 * - Demonstrates how to chain LLM interactions
 * - Useful for draft-review-improve workflows
 */
suspend fun multipleSequentialCalls() {
    println("=== Example 2: Multiple Sequential LLM Calls ===\n")
    
    // Create an AIAgent with a strategy that performs multiple sequential LLM calls
    val mathAgent = AIAgent<String, String>(
        systemPrompt = "You are a precise math assistant.",
        promptExecutor = simpleAnthropicExecutor(Config.anthropicApiKey),
        llmModel = AnthropicModels.Sonnet_4,
        strategy = functionalStrategy { input ->
            // First LLM call: produce an initial draft based on user input
            val draft = requestLLM("Draft: $input").asAssistantMessage().content
            
            // Second LLM call: improve the draft by prompting the LLM again
            val improved = requestLLM("Improve and clarify.").asAssistantMessage().content
            
            // Final LLM call: format the improved text and return the result
            requestLLM("Format the result as bold.").asAssistantMessage().content
        }
    )
    
    // Run the agent with a user input and print the result
    val result = mathAgent.run("What is 12 × 9?")
    println("User: What is 12 × 9?")
    println("Agent: $result")
}

/**
 * Example 3: Functional agent with tool support
 * 
 * This agent:
 * - Registers tools that the LLM can call
 * - Loops while the LLM requests tools
 * - Executes tools and sends results back to the LLM
 * - Returns final output when no more tool calls remain
 * 
 * Flow:
 * 1. User sends input to LLM
 * 2. LLM decides to call a tool (or respond directly)
 * 3. Agent executes the tool
 * 4. Agent sends tool results back to LLM
 * 5. Repeat 2-4 until LLM returns final response
 */
suspend fun agentWithTools() {
    println("=== Example 3: Functional Agent with Tools ===\n")
    
    // Create a tool registry and register the MathTools
    val toolRegistry = ToolRegistry {
        tools(MathTools())
    }
    
    // Create an AIAgent with tool support
    val mathWithTools = AIAgent<String, String>(
        systemPrompt = "You are a precise math assistant. When multiplication is needed, use the multiplication tool.",
        promptExecutor = simpleAnthropicExecutor(Config.anthropicApiKey),
        llmModel = AnthropicModels.Sonnet_4,
        toolRegistry = toolRegistry,
        strategy = functionalStrategy { input ->
            // Send the user input to the LLM
            var responses = requestLLMMultiple(input)
            
            // Loop while the LLM requests tools
            while (responses.containsToolCalls()) {
                // Extract tool calls from the response
                val pendingCalls = extractToolCalls(responses)
                
                // Execute the tools and return the results
                val results = executeMultipleTools(pendingCalls)
                
                // Send the tool results back to the LLM
                // The LLM may call more tools or return a final output
                responses = sendMultipleToolResults(results)
            }
            
            // When no tool calls remain, extract and return the assistant message content
            responses.single().asAssistantMessage().content
        }
    )
    
    // Run the agent with a user input that requires tool usage
    val reply = mathWithTools.run("Please multiply 12 and 4, then tell me what you did.")
    println("User: Please multiply 12 and 4, then tell me what you did.")
    println("Agent: $reply")
}
