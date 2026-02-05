import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.ext.tool.SayToUser
import ai.koog.prompt.executor.llms.all.simpleAnthropicExecutor
import ai.koog.prompt.executor.clients.anthropic.AnthropicModels
import kotlinx.coroutines.runBlocking

/**
 * Basic Agent met tools en configuratie
 * 
 * Dit voorbeeld laat zien hoe je een agent configureert met:
 * - System prompt
 * - Temperature voor output variatie
 * - Tools voor specifieke capabilities
 * - Max iterations om oneindige loops te voorkomen
 */
fun main() = runBlocking {
    // Snippet uit https://docs.koog.ai/basic-agents/
    val agent = AIAgent(
        promptExecutor = simpleAnthropicExecutor(Config.anthropicApiKey),
        systemPrompt = "You are a helpful assistant. Answer user questions concisely.",
        llmModel = AnthropicModels.Sonnet_4,
        
        /**
         * Temperature (0.0-1.0): bepaalt creativiteit vs voorspelbaarheid
         * 0.0 = deterministisch/feitelijk, 0.7 = gebalanceerd, 1.0 = zeer creatief
         * Use cases:
         * - 0.0-0.3: Code generation, math, factual Q&A
         * - 0.5-0.7: Conversational agents, creative writing
         * - 0.8-1.0: Brainstorming, verhalen schrijven
         */
        temperature = 0.7,
        
        /**
         * ToolRegistry: geeft de agent capabilities/functies die hij kan gebruiken
         * 
         * Zonder tools:
         * - Output: directe LLM response als string
         * - Voorbeeld: "Hello! I'm Claude, an AI assistant..."
         * 
         * Met tools (zoals SayToUser):
         * - Output: geprefixed door de tool
         * - Voorbeeld: "Agent says: Hello! I'm here to help..."
         * 
         * Tool voorbeelden:
         * - SayToUser: Stuur een bericht aan de gebruiker
         * - AskUser: Stel een vraag aan de gebruiker
         * - Custom tools: Database queries, file operations, API calls, etc.
         */
        toolRegistry = ToolRegistry {
            tool(SayToUser)
        },
        
        /**
         * maxIterations: Maximum aantal stappen voordat de agent stopt
         * Voorkomt oneindige loops bij tool calling
         */
        maxIterations = 30
    )

    // Run de agent en print het resultaat
    val result = agent.run("Hello! How can you help me?")
    println(result)
}

