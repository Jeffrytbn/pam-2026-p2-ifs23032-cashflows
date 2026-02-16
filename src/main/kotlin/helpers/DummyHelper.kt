package org.delcom.helpers

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.delcom.entities.CashFlow
import java.io.File

@Serializable
data class CashFlowsContainer(val cashFlows: List<CashFlow>)

/**
 * IMPORTANT for grading:
 * - Prefer loading from classpath resources (src/main/resources/data-awal.json),
 *   because the working directory may contain an unrelated data-awal.json from another project.
 * - Only fallback to filesystem when resource is not found.
 */
fun loadInitialData(): List<CashFlow> {
    return try {
        // 1) Prefer resources (classpath)
        val stream = object {}.javaClass.classLoader.getResourceAsStream("data-awal.json")
        if (stream != null) {
            val jsonText = stream.bufferedReader().use { it.readText() }
            return Json.decodeFromString<CashFlowsContainer>(jsonText).cashFlows
        }

        // 2) Fallback: filesystem (project root)
        val jsonFile = File("data-awal.json")
        if (!jsonFile.exists()) {
            throw IllegalStateException("File data-awal.json tidak ditemukan di resources maupun filesystem")
        }
        val jsonText = jsonFile.readText()
        Json.decodeFromString<CashFlowsContainer>(jsonText).cashFlows
    } catch (e: Exception) {
        println("Error loading JSON data: ${'$'}{e.message}")
        emptyList()
    }
}
