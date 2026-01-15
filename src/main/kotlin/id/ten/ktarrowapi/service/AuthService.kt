package id.ten.ktarrowapi.service

import arrow.core.Either
import arrow.core.flatMap
import arrow.core.left
import arrow.core.right
import id.ten.ktarrowapi.domain.Conflict
import id.ten.ktarrowapi.domain.DomainError
import id.ten.ktarrowapi.domain.NotFound
import id.ten.ktarrowapi.domain.PersistenceError
import id.ten.ktarrowapi.domain.Unauthorized
import id.ten.ktarrowapi.domain.ValidationError
import id.ten.ktarrowapi.dto.LoginRequest
import id.ten.ktarrowapi.dto.RegisterRequest
import id.ten.ktarrowapi.dto.TokenResponse
import id.ten.ktarrowapi.entity.RefreshToken
import id.ten.ktarrowapi.entity.Role
import id.ten.ktarrowapi.entity.User
import id.ten.ktarrowapi.repository.RefreshTokenRepository
import id.ten.ktarrowapi.repository.RoleRepository
import id.ten.ktarrowapi.repository.UserRepository
import id.ten.ktarrowapi.security.JwtService
import java.security.MessageDigest
import java.time.Instant
import java.util.UUID
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthService(
  private val users: UserRepository,
  private val roles: RoleRepository,
  private val refreshTokens: RefreshTokenRepository,
  private val jwt: JwtService,
  private val encoder: PasswordEncoder,
) {

  fun register(req: RegisterRequest): Either<DomainError, Unit> {
    if (req.username.isBlank() || req.password.isBlank()) {
      return ValidationError(
          "Invalid input",
          mapOf("username" to "required", "password" to "required")
        )
        .left()
    }

    if (users.existsByUsername(req.username)) {
      return Conflict("Username already exists").left()
    }
    val assignedRoles = req.roles.mapNotNull { roles.findByName(it) }.toMutableSet()
    if (assignedRoles.isEmpty()) {
      // Ensure at least USER role exists
      val fallback = roles.findByName("USER") ?: roles.save(Role("USER"))
      assignedRoles.add(fallback)
    }

    return Either.catch {
        val saved =
          users.save(
            User(
              username = req.username,
              passwordHash = encoder.encode(req.password),
              roles = assignedRoles,
              email = req.email
            )
          )
        saved
      }
      .map { Unit }
      .mapLeft { PersistenceError("Failed to register user") }
  }

  fun login(req: LoginRequest): Either<DomainError, TokenResponse> {
    val user =
      users.findByUsername(req.username) ?: return Unauthorized("Invalid credentials").left()

    if (!encoder.matches(req.password, user.passwordHash)) {
      return Unauthorized("Invalid credentials").left()
    }

    val roles = user.roles.map { it.name }
    val accessEither = jwt.generateAccessToken(user.username, roles)

    return accessEither.flatMap { (access, expSeconds) ->
      val refreshPlain = UUID.randomUUID().toString()
      val now = Instant.now()
      val expires = now.plusSeconds(60L * 60L * 24L * 14L) // 14 days, align with config if needed
      val tokenHash = sha256(refreshPlain)

      Either.catch {
          refreshTokens.save(
            RefreshToken(
              user = user,
              tokenHash = tokenHash,
              issuedAt = now,
              expiresAt = expires,
              revoked = false
            )
          )
        }
        .mapLeft { PersistenceError("Failed to persist refresh token") }
        .map {
          TokenResponse(accessToken = access, refreshToken = refreshPlain, expiresIn = expSeconds)
        }
    }
  }

  fun refresh(refreshTokenPlan: String): Either<DomainError, TokenResponse> {
    val hash = sha256(refreshTokenPlan)
    val stored = refreshTokens.findByTokenHash(hash)
      ?: return Unauthorized("Invalid refresj token").left()

    if(stored.revoked || stored.expiresAt.isBefore(Instant.now())) {
      return Unauthorized("Refresh token expired or revoked").left()
    }

    val user = stored.user
    val roles = user.roles.map { it.name }

    return jwt.generateAccessToken(user.username, roles)
      .flatMap { (access, expSeconds) ->
        // Rotate refresh token: revoke old, issue new
        val newRefresh = UUID.randomUUID().toString()
        val now = Instant.now()
        val expires = now.plusSeconds(60L * 60L * 24L * 14L)
        val newHash = sha256(newRefresh)

        Either.catch {
          stored.revoked = true
          refreshTokens.save(stored)
          refreshTokens.save(
            RefreshToken(
              user = user,
              tokenHash = newHash,
              issuedAt = now,
              expiresAt = expires,
              revoked = false
            )
          )
        }.mapLeft { PersistenceError("Failed to rotate refresh token") }
          .map {
            TokenResponse(
              accessToken = access,
              refreshToken = newRefresh,
              expiresIn = expSeconds,
            )
          }
      }
  }

  fun revoke(refreshTokenPlan: String): Either<DomainError, Unit> {
    val hash = sha256(refreshTokenPlan)
    val stored = refreshTokens.findByTokenHash(hash)
      ?: return NotFound("Refresh token not found").left()
    if (stored.revoked) return Unit.right()

    return Either.catch {
      stored.revoked  =true
      refreshTokens.save(stored)
    }.mapLeft { PersistenceError("Failed to revoke refresh token") }
      .map { Unit }
  }

  private fun sha256(plain: String): String {
    val md = MessageDigest.getInstance("SHA-256")
    val digest = md.digest(plain.toByteArray())
    return digest.joinToString("") { "%02x".format(it) }
  }
}
