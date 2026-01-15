package id.ten.ktarrowapi.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.ProviderManager
import org.springframework.security.authentication.dao.DaoAuthenticationProvider
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration
@EnableMethodSecurity
class SecurityConfig(
  private val jwtAuthFilter: JwtAuthFilter,
  private val userDetailService: UserDetailsService
) {

  @Bean fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

  @Bean
  fun authenticationManager(passwordEncoder: PasswordEncoder): AuthenticationManager {
    val provider = DaoAuthenticationProvider()
    provider.setUserDetailsService(userDetailService)
    provider.setPasswordEncoder(passwordEncoder)
    return ProviderManager(provider)
  }

  @Bean
  fun filterChain(http: HttpSecurity): SecurityFilterChain {
    http
      .csrf { it.disable() }
      .authorizeHttpRequests {
        it
          .requestMatchers("/api/auth/**").permitAll()
          .requestMatchers("/admin/**").hasRole("ADMIN")
          .requestMatchers("/products/**").hasAnyRole("ADMIN", "MANAGER")
          .anyRequest()
          .authenticated()
      }
      .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter::class.java)
      .sessionManagement { it.disable() }
    return http.build()
  }
}
