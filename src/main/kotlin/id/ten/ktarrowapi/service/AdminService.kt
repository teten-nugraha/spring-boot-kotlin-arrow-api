package id.ten.ktarrowapi.service

import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.stereotype.Service

@Service
class AdminService {

    @PreAuthorize("hasRole('ADMIN')")
    fun adminOnlyAction(): String = "Top secret"

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    fun managerAction(): String = "Manager area"
}