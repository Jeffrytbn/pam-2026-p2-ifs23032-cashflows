package org.delcom.services

import org.delcom.data.CashFlowQuery
import org.delcom.entities.CashFlow
import org.delcom.repositories.ICashFlowRepository

class CashFlowService(private val cashFlowRepository: ICashFlowRepository) : ICashFlowService {
    override fun getAllCashFlows(query: CashFlowQuery): List<CashFlow> {
        return cashFlowRepository.getAll(query)
    }

    override fun getCashFlowById(id: String): CashFlow? {
        return cashFlowRepository.getById(id)
    }

    override fun createCashFlow(
        type: String,
        source: String,
        label: String,
        amount: Double,
        description: String,
    ): String {
        return cashFlowRepository.create(type, source, label, amount, description)
    }

    override fun createRawCashFlow(
        id: String,
        type: String,
        source: String,
        label: String,
        amount: Double,
        description: String,
        createdAt: String,
        updatedAt: String,
    ): String {
        val cf = CashFlow(
            id = id,
            type = type,
            source = source,
            label = label,
            amount = amount,
            description = description,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
        return cashFlowRepository.createRaw(cf)
    }

    override fun updateCashFlow(
        id: String,
        type: String,
        source: String,
        label: String,
        amount: Double,
        description: String,
    ): Boolean {
        return cashFlowRepository.update(id, type, source, label, amount, description)
    }

    override fun removeCashFlow(id: String): Boolean {
        return cashFlowRepository.delete(id)
    }

    override fun getTypes(): List<String> = cashFlowRepository.getTypes()
    override fun getSources(): List<String> = cashFlowRepository.getSources()
    override fun getLabels(): List<String> = cashFlowRepository.getLabels()
}
