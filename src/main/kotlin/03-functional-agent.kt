import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.asTools
import ai.koog.prompt.executor.llms.all.simpleAnthropicExecutor
import ai.koog.prompt.executor.clients.anthropic.AnthropicModels
import kotlinx.coroutines.runBlocking

/**
 * Functional Agent: Lightweight agent zonder complex strategy graph
 * 
 * BELANGRIJK: Dit voorbeeld werkt niet in huidige Koog versie (0.6.0)
 * De functionalStrategy API is niet beschikbaar/stabiel.
 * 
 * Voor nu: gebruik Basic Agent (02-basic-agent.kt)
 * Later: upgrade naar Complex Workflow Agent met strategy graphs
 * 
 * Conceptueel verschil:
 * - Basic Agent: Single LLM call met tools
 * - Functional Agent: Multi-step custom logic (als API beschikbaar was)
 * - Complex Workflow: Graph-based met persistence
 * 
 * Dit bestand is een placeholder voor toekomstige functionaliteit.
 */

/**
 * Custom tool: Calculator voor vermenigvuldiging
 */
@LLMDescription("Simple multiplier")
class MathTools {
    @Tool
    @LLMDescription("Multiplies two numbers and returns the result")
    fun multiply(a: Int, b: Int): Int {
        println("[Tool] Multiply called: $a × $b")
        return a * b
    }
}

fun main() = runBlocking {
    println("=== FUNCTIONAL AGENT DEMO ===\n")
    println("Let op: functionalStrategy API is niet beschikbaar in Koog 0.6.0")
    println("Gebruik 02-basic-agent.kt voor werkende voorbeelden\n")
    
    // TODO: Implementeer zodra functionalStrategy API stabiel is
    // Voor nu demonstreren we wat het conceptueel zou doen:
    
    println("Conceptueel zou een Functional Agent:")
    println("1. Meerdere LLM calls kunnen maken (draft -> improve -> format)")
    println("2. Custom loops kunnen draaien (tool calling tot klaar)")
    println("3. Volledige controle geven over de flow in plain Kotlin")
    println()
    println("Voor production: gebruik Complex Workflow Agent met strategy graphs")
}

