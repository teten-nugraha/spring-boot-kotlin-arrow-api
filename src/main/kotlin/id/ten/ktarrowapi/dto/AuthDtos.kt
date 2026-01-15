package id.ten.ktarrowapi.dto

import jakarta.validation.constraints.NotBlank

data class LoginRequest(
  @field:NotBlank val username: String,
  @field:NotBlank val password: String,
)

data class TokenResponse(
  val accessToken: String,
  val refreshToken: String,
  val tokenType: String = "Bearer",
  val expiresIn: Long
)

data class RefreshRequest(
  @field:NotBlank val refreshToken: String,
)

data class RegisterRequest(
  @field:NotBlank val username: String,
  @field:NotBlank val password: String,
  @field:NotBlank val email: String,
  val roles: List<String> = listOf("USER"),
)
