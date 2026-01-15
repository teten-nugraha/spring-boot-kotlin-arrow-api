package id.ten.ktarrowapi.controller

import arrow.core.Either
import id.ten.ktarrowapi.domain.Conflict
import id.ten.ktarrowapi.domain.DomainError
import id.ten.ktarrowapi.domain.Forbidden
import id.ten.ktarrowapi.domain.NotFound
import id.ten.ktarrowapi.domain.PersistenceError
import id.ten.ktarrowapi.domain.Unauthorized
import id.ten.ktarrowapi.domain.ValidationError
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity

fun <T> Either<DomainError, T>.toResponse(
    successStatus: HttpStatus = HttpStatus.OK,
    successMessage: String = "Operation successful"
): ResponseEntity<Any> =
    fold(
        { err ->
            val (status, body) = when (err) {
                is NotFound -> HttpStatus.NOT_FOUND to mapOf("status" to "error", "error" to err.message)
                is Conflict -> HttpStatus.CONFLICT to mapOf("status" to "error", "error" to err.message)
                is ValidationError -> HttpStatus.BAD_REQUEST to mapOf(
                    "status" to "error",
                    "error" to err.message,
                    "details" to err.details
                )
                is Unauthorized -> HttpStatus.UNAUTHORIZED to mapOf("status" to "error", "error" to err.message)
                is Forbidden -> HttpStatus.FORBIDDEN to mapOf("status" to "error", "error" to err.message)
                is PersistenceError -> HttpStatus.INTERNAL_SERVER_ERROR to mapOf("status" to "error", "error" to err.message)
            }
            ResponseEntity.status(status).body(body)
        },
        { ok ->
            if (successStatus == HttpStatus.NO_CONTENT) {
                ResponseEntity.status(successStatus).body(
                    mapOf("status" to "success", "message" to successMessage)
                )
            } else {
                ResponseEntity.status(successStatus).body(
                    mapOf(
                        "status" to "success",
                        "message" to successMessage,
                        "data" to ok
                    )
                )
            }
        }
    )
