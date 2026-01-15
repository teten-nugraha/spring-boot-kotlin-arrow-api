package id.ten.ktarrowapi.security

import id.ten.ktarrowapi.repository.UserRepository
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.stereotype.Service

@Service
class CustomUserDetailsService(private val repo: UserRepository) : UserDetailsService {
  override fun loadUserByUsername(username: String): UserDetails {
    val user = repo.findByUsername(username) ?: throw RuntimeException("User not found")
    val authorities = user.roles.map { SimpleGrantedAuthority("ROLE_${it.name}") }
    return User(user.username, user.passwordHash, user.enabled, true, true, true, authorities)
  }
}
