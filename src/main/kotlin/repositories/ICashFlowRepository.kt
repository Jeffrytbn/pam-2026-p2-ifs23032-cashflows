package org.delcom.repositories

import org.delcom.data.CashFlowQuery
import org.delcom.entities.CashFlow

interface ICashFlowRepository {
    fun getAll(query: CashFlowQuery): List<CashFlow>
    fun getById(id: String): CashFlow?
    fun create(type: String, source: String, label: String, amount: Double, description: String): String
    fun createRaw(cashFlow: CashFlow): String
    fun update(id: String, type: String, source: String, label: String, amount: Double, description: String): Boolean
    fun delete(id: String): Boolean

    fun getTypes(): List<String>
    fun getSources(): List<String>
    fun getLabels(): List<String>
}
