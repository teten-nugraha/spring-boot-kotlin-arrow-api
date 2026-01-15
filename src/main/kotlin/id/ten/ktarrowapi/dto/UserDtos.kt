package id.ten.ktarrowapi.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class CreateUserRequest(
  @field:NotBlank val name: String,
  @field:Email val email: String,
)

data class UpdateUserRequest(
  val name: String?,
  @field:Email val email: String?,
)

data class UserResponse(
  val id: Long,
  val name: String,
  val email: String,
)
