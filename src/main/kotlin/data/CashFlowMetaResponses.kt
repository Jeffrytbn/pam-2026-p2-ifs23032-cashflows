package org.delcom.data

import kotlinx.serialization.Serializable
import org.delcom.entities.CashFlow

@Serializable
data class CashFlowIdResponse(
    val cashFlowId: String
)

@Serializable
data class CashFlowItemResponse(
    val cashFlow: CashFlow
)

@Serializable
data class CashFlowTypesResponse(
    val types: List<String>,
    val cashFlowTypes: List<String>,
    val total: Int
)

@Serializable
data class CashFlowSourcesResponse(
    val sources: List<String>,
    val cashFlowSources: List<String>,
    val total: Int
)

@Serializable
data class CashFlowLabelsResponse(
    val labels: List<String>,
    val cashFlowLabels: List<String>,
    val total: Int
)
