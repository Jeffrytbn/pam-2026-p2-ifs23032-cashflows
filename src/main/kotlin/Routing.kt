
package org.delcom

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.routing.*
import io.ktor.server.response.*
import org.delcom.controllers.CashFlowController
import org.delcom.data.ErrorResponse
import org.delcom.data.AppException
import org.delcom.helpers.parseMessageToMap
import org.koin.ktor.ext.inject

fun Application.configureRouting() {
    val cashFlowController: CashFlowController by inject()

    install(StatusPages) {
        // Tangkap AppException
        exception<AppException> { call, cause ->
            val dataMap: Map<String, List<String>> = parseMessageToMap(cause.message)

            call.respond(
                status = HttpStatusCode.fromValue(cause.code),
                message = ErrorResponse(
                    status = "fail",
                    message = if (dataMap.isEmpty()) cause.message else "Data yang dikirimkan tidak valid!",
                    data = dataMap
                )
            )
        }

        // Tangkap semua Throwable lainnya
        exception<Throwable> { call, cause ->
            call.respond(
                status = HttpStatusCode.fromValue(500),
                message = ErrorResponse(
                    status = "error",
                    message = cause.message ?: "Unknown error",
                )
            )
        }
    }

    routing {
        get("/") {
            call.respondText("ifs23032 - Cash Flows")
        }

        route("/cash-flows") {
            post("/setup") {
                cashFlowController.setupData(call)
            }

            get("/types") {
                cashFlowController.getCashFlowTypes(call)
            }
            get("/sources") {
                cashFlowController.getCashFlowSources(call)
            }
            get("/labels") {
                cashFlowController.getCashFlowLabels(call)
            }

            get {
                cashFlowController.getAllCashFlows(call)
            }
            post {
                cashFlowController.createCashFlow(call)
            }
            get("/{id}") {
                cashFlowController.getCashFlowById(call)
            }
            put("/{id}") {
                cashFlowController.updateCashFlow(call)
            }
            delete("/{id}") {
                cashFlowController.deleteCashFlow(call)
            }
        }

    }
}