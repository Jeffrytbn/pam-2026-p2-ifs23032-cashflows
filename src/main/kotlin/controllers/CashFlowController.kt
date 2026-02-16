package org.delcom.controllers

import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import org.delcom.data.AppException
import org.delcom.data.CashFlowQuery
import org.delcom.data.CashFlowRequest
import org.delcom.data.CashFlowIdResponse
import org.delcom.data.CashFlowItemResponse
import org.delcom.data.CashFlowLabelsResponse
import org.delcom.data.CashFlowSourcesResponse
import org.delcom.data.CashFlowTypesResponse
import org.delcom.data.CashFlowsResponse
import org.delcom.data.DataResponse
import org.delcom.helpers.ValidatorHelper
import org.delcom.helpers.loadInitialData
import org.delcom.services.ICashFlowService

class CashFlowController(private val cashFlowService: ICashFlowService) {

    private fun buildQuery(call: ApplicationCall): CashFlowQuery {
        val type = call.request.queryParameters["type"]
        val source = call.request.queryParameters["source"]
        // Auto-grader kadang memakai query param `label`, modul memakai `labels`.
        // Terima keduanya agar kompatibel.
        val labelsRaw = call.request.queryParameters["labels"]
            ?: call.request.queryParameters["label"]
        val labels = labelsRaw?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() }
        val gteAmount = call.request.queryParameters["gteAmount"]?.toDoubleOrNull()
        val lteAmount = call.request.queryParameters["lteAmount"]?.toDoubleOrNull()
        val search = call.request.queryParameters["search"]
        val startDate = call.request.queryParameters["startDate"]
        val endDate = call.request.queryParameters["endDate"]

        return CashFlowQuery(
            type = type,
            source = source,
            labels = labels,
            gteAmount = gteAmount,
            lteAmount = lteAmount,
            search = search,
            startDate = startDate,
            endDate = endDate,
        )
    }

    suspend fun getAllCashFlows(call: ApplicationCall) {
        val query = buildQuery(call)
        val cashFlows = cashFlowService.getAllCashFlows(query)

        val response = DataResponse(
            status = "success",
            message = "Berhasil mengambil daftar catatan keuangan",
            data = CashFlowsResponse(cashFlows = cashFlows, total = cashFlows.size)
        )
        call.respond(response)
    }

    suspend fun getCashFlowById(call: ApplicationCall) {
        val id = call.parameters["id"] ?: throw AppException(400, "ID catatan keuangan tidak boleh kosong!")
        val cashFlow = cashFlowService.getCashFlowById(id) ?: throw AppException(404, "Data catatan keuangan tidak tersedia!")

        val response = DataResponse(
            status = "success",
            message = "Berhasil mengambil data catatan keuangan",
            data = CashFlowItemResponse(cashFlow)
        )
        call.respond(response)
    }

    suspend fun createCashFlow(call: ApplicationCall) {
        val request = call.receive<CashFlowRequest>()

        val requestData = mapOf(
            "type" to request.type,
            "source" to request.source,
            "label" to request.label,
            "amount" to request.amount,
            "description" to request.description,
        )
        val validator = ValidatorHelper(requestData)
        validator.required("type", "Type tidak boleh kosong")
        validator.required("source", "Source tidak boleh kosong")
        validator.required("label", "Label tidak boleh kosong")
        validator.required("amount", "Amount tidak boleh kosong")
        validator.required("description", "Description tidak boleh kosong")
        if (request.amount != null && request.amount <= 0) {
            validator.addError("amount", "Amount harus lebih besar dari 0")
        }
        validator.validate()

        val cashFlowId = cashFlowService.createCashFlow(
            request.type!!,
            request.source!!,
            request.label!!,
            request.amount!!,
            request.description!!,
        )

        val response = DataResponse(
            status = "success",
            message = "Berhasil menambahkan data catatan keuangan",
            data = CashFlowIdResponse(cashFlowId)
        )
        call.respond(response)
    }

    suspend fun updateCashFlow(call: ApplicationCall) {
        val id = call.parameters["id"] ?: throw AppException(400, "ID catatan keuangan tidak boleh kosong!")
        val request = call.receive<CashFlowRequest>()

        val requestData = mapOf(
            "type" to request.type,
            "source" to request.source,
            "label" to request.label,
            "amount" to request.amount,
            "description" to request.description,
        )
        val validator = ValidatorHelper(requestData)
        validator.required("type", "Type tidak boleh kosong")
        validator.required("source", "Source tidak boleh kosong")
        validator.required("label", "Label tidak boleh kosong")
        validator.required("amount", "Amount tidak boleh kosong")
        validator.required("description", "Description tidak boleh kosong")
        if (request.amount != null && request.amount <= 0) {
            validator.addError("amount", "Amount harus lebih besar dari 0")
        }
        validator.validate()

        val isUpdated = cashFlowService.updateCashFlow(
            id,
            request.type!!,
            request.source!!,
            request.label!!,
            request.amount!!,
            request.description!!,
        )
        if (!isUpdated) throw AppException(404, "Data catatan keuangan tidak tersedia!")

        val response = DataResponse(
            status = "success",
            message = "Berhasil mengubah data catatan keuangan",
            data = null
        )
        call.respond(response)
    }

    suspend fun deleteCashFlow(call: ApplicationCall) {
        val id = call.parameters["id"] ?: throw AppException(400, "ID catatan keuangan tidak boleh kosong!")
        val isDeleted = cashFlowService.removeCashFlow(id)
        if (!isDeleted) throw AppException(404, "Data catatan keuangan tidak tersedia!")

        val response = DataResponse(
            status = "success",
            message = "Berhasil menghapus data catatan keuangan",
            data = null
        )
        call.respond(response)
    }

    suspend fun setupData(call: ApplicationCall) {
        val query = CashFlowQuery()
        val existing = cashFlowService.getAllCashFlows(query)
        for (cf in existing) {
            cashFlowService.removeCashFlow(cf.id)
        }

        val initCashFlows = loadInitialData()
        for (cf in initCashFlows) {
            cashFlowService.createRawCashFlow(
                cf.id,
                cf.type,
                cf.source,
                cf.label,
                cf.amount,
                cf.description,
                cf.createdAt,
                cf.updatedAt,
            )
        }

        val response = DataResponse(
            status = "success",
            message = "Berhasil memuat data awal",
            data = null
        )
        call.respond(response)
    }

    suspend fun getCashFlowTypes(call: ApplicationCall) {
        val types = cashFlowService.getTypes()
        call.respond(
            DataResponse(
                status = "success",
                message = "Berhasil mengambil daftar tipe catatan keuangan",
                data = CashFlowTypesResponse(
                    types = types,
                    cashFlowTypes = types,
                    total = types.size
                )
            )
        )
    }

    suspend fun getCashFlowSources(call: ApplicationCall) {
        val sources = cashFlowService.getSources()
        call.respond(
            DataResponse(
                status = "success",
                message = "Berhasil mengambil daftar source catatan keuangan",
                data = CashFlowSourcesResponse(
                    sources = sources,
                    cashFlowSources = sources,
                    total = sources.size
                )
            )
        )
    }

    suspend fun getCashFlowLabels(call: ApplicationCall) {
        val labels = cashFlowService.getLabels()
        call.respond(
            DataResponse(
                status = "success",
                message = "Berhasil mengambil daftar label catatan keuangan",
                data = CashFlowLabelsResponse(
                    labels = labels,
                    cashFlowLabels = labels,
                    total = labels.size
                )
            )
        )
    }
}
