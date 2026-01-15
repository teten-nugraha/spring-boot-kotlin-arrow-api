package id.ten.ktarrowapi.controller

import arrow.core.Either
import arrow.core.right
import id.ten.ktarrowapi.domain.Conflict
import id.ten.ktarrowapi.domain.DomainError
import id.ten.ktarrowapi.domain.NotFound
import id.ten.ktarrowapi.domain.PersistenceError
import id.ten.ktarrowapi.domain.ValidationError
import id.ten.ktarrowapi.dto.CreateUserRequest
import id.ten.ktarrowapi.dto.UpdateUserRequest
import id.ten.ktarrowapi.service.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/users")
class UserController(private val service: UserService) {

  @GetMapping fun list(): ResponseEntity<Any> = service.list().right().toResponse()

  @GetMapping("/{id}")
  fun get(@PathVariable id: Long): ResponseEntity<Any> = service.get(id).right().toResponse()

  @PostMapping
  fun create(@Valid @RequestBody req: CreateUserRequest): ResponseEntity<Any> =
    service.create(req).toResponse()

  @PutMapping("/{id}")
  fun update(@PathVariable id: Long, @Valid @RequestBody req: UpdateUserRequest) =
    service.update(id, req).toResponse()

  @DeleteMapping("/{id}")
  fun delete(@PathVariable id: Long): ResponseEntity<Any> =
    service.delete(id).toResponse(HttpStatus.NO_CONTENT)
}
