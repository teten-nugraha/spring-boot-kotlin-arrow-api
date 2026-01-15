package id.ten.ktarrowapi.controller

import id.ten.ktarrowapi.dto.LoginRequest
import id.ten.ktarrowapi.dto.RefreshRequest
import id.ten.ktarrowapi.dto.RegisterRequest
import id.ten.ktarrowapi.service.AuthService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val auth: AuthService
) {
    @PostMapping("/register")
    fun register(@Valid @RequestBody req: RegisterRequest): ResponseEntity<Any> =
        auth.register(req).toResponse(HttpStatus.CREATED)

    @PostMapping("/login")
    fun login(@Valid @RequestBody req: LoginRequest): ResponseEntity<Any> =
        auth.login(req).toResponse()

    @PostMapping("/refresh")
    fun refresh(@Valid @RequestBody req: RefreshRequest): ResponseEntity<Any> =
        auth.refresh(req.refreshToken).toResponse()

    @PostMapping("/logout")
    fun logout(@Valid @RequestBody req: RefreshRequest): ResponseEntity<Any> =
        auth.revoke(req.refreshToken).toResponse(HttpStatus.NO_CONTENT) }