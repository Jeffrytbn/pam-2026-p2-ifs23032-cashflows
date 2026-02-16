package org.delcom.entities

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class CashFlow(
    val id: String = UUID.randomUUID().toString(),
    var type: String,
    var source: String,
    var label: String,
    var amount: Double,
    var description: String,
    var createdAt: String = java.time.Instant.now().toString(),
    var updatedAt: String = java.time.Instant.now().toString(),
)
