package id.ten.ktarrowapi.controller

import id.ten.ktarrowapi.service.AdminService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/admin")
class AdminController(
    private val svc: AdminService
) {
    @GetMapping("/secret")
    fun secret(): String = svc.adminOnlyAction()

    @GetMapping("/area")
    fun area(): String = svc.managerAction()
}