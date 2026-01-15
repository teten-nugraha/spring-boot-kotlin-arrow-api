package id.ten.ktarrowapi.domain

sealed interface DomainError {
  val message: String
}

data class NotFound(override val message: String) : DomainError

data class Conflict(override val message: String) : DomainError

data class ValidationError(
  override val message: String,
  val details: Map<String, String> = emptyMap()
) : DomainError

data class Unauthorized(override val message: String) : DomainError
data class Forbidden(override val message: String) : DomainError
data class PersistenceError(override val message: String) : DomainError

