package id.ten.ktarrowapi.service

import arrow.core.Either
import arrow.core.flatMap
import arrow.core.left
import arrow.core.right
import id.ten.ktarrowapi.domain.Conflict
import id.ten.ktarrowapi.domain.DomainError
import id.ten.ktarrowapi.domain.NotFound
import id.ten.ktarrowapi.domain.PersistenceError
import id.ten.ktarrowapi.domain.ValidationError
import id.ten.ktarrowapi.dto.CreateUserRequest
import id.ten.ktarrowapi.dto.UpdateUserRequest
import id.ten.ktarrowapi.dto.UserResponse
import id.ten.ktarrowapi.entity.User
import id.ten.ktarrowapi.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class UserService(private val repo: UserRepository) {

  fun list(): Either<DomainError, List<UserResponse>> =
    Either.catch { repo.findAll().map { it.toResponse() } }
      .mapLeft { PersistenceError("Failed to list users") }

  fun get(id: Long): Either<DomainError, UserResponse> =
    Either.catch { repo.findById(id).orElse(null) }
      .mapLeft { PersistenceError("Failed to fetch user") }
      .flatMap { entity ->
        if (entity == null) NotFound("User $id not found").left() else entity.toResponse().right()
      }

  fun create(req: CreateUserRequest): Either<DomainError, UserResponse> =
    validateCreate(req)
      .fold(
        { it.left() },
        {
          Either.catch {
              if (repo.existsByEmail(req.email)) return Conflict("Email already registered").left()
              repo.save(User(username = req.name, passwordHash = "", email = req.email)).toResponse()
            }
            .mapLeft { PersistenceError("Failed to create user") }
        }
      )

  fun update(id: Long, req: UpdateUserRequest): Either<DomainError, UserResponse> =
    validateUpdate(req)
      .fold(
        { it.left() },
        {
          getEntity(id).flatMap { entity ->
            val newName = req.name ?: entity.username
            val newEmail = req.email ?: entity.email

            if (newEmail != entity.email && repo.existsByEmail(newEmail)) {
              return Conflict("Email already in use").left()
            }

            entity.username = newName
            entity.username = newName
            entity.email = newEmail

            Either.catch { repo.save(entity).toResponse() }
              .mapLeft { PersistenceError("Failed to update user") }
          }
        }
      )

  fun delete(id: Long): Either<DomainError, Unit> =
    getEntity(id).flatMap { entity ->
      Either.catch { repo.delete(entity) }
        .mapLeft { PersistenceError("Failed to delete user") }
        .map { Unit }
    }

  private fun getEntity(id: Long): Either<DomainError, User> =
    Either.catch { repo.findById(id).orElse(null) }
      .mapLeft { PersistenceError("User $id not found") }
      .flatMap { entity ->
        if (entity == null) NotFound("User $id not found").left() else entity.right()
      }

  private fun validateCreate(req: CreateUserRequest): Either<DomainError, CreateUserRequest> {
    val errors = mutableMapOf<String, String>()
    if (req.name.isBlank()) errors["name"] = "Name must not be blank"
    if (req.email.isBlank()) errors["email"] = "Email must not be blank"
    return if (errors.isNotEmpty()) ValidationError("Invalid input", errors).left() else req.right()
  }

  private fun validateUpdate(req: UpdateUserRequest): Either<DomainError, UpdateUserRequest> {
    val errors = mutableMapOf<String, String>()
    if (req.name != null && req.name.isBlank()) errors["name"] = "Name must not be blank"
    if (req.email != null && req.email.isBlank()) errors["email"] = "Email must not be blank"

    return if (errors.isNotEmpty()) ValidationError("Invalid input", errors).left() else req.right()
  }

  private fun User.toResponse() =
    UserResponse(
      id = requireNotNull(id),
      name = this.username,
      email = this.email,
    )
}
