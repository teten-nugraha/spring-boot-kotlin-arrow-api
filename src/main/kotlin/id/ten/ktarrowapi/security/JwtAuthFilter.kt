package id.ten.ktarrowapi.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthFilter(private val jwtService: JwtService) : OncePerRequestFilter() {
  override fun doFilterInternal(
    request: HttpServletRequest,
    response: HttpServletResponse,
    chain: FilterChain
  ) {
    val header = request.getHeader("Authorization")
    if (header?.startsWith("Bearer ") == true) {
      val token = header.substring("Bearer ".length)
      val claimsEither = jwtService.parse(token)
      claimsEither.fold(
        { _ ->
          // On invalid token, respond 401 and short-circuit
          response.status = HttpStatus.UNAUTHORIZED.value()
          response.contentType = "application/json"
          response.writer.write("""{"error":"Unauthorized"}""")
          return
        },
        { claims ->
          val username = claims.subject
          val roles = (claims["roles"] as? List<*>)?.filterIsInstance<String>().orEmpty()
          val authorities = roles.map { SimpleGrantedAuthority("ROLE_$it") }
          val auth = UsernamePasswordAuthenticationToken(username, null, authorities)
          SecurityContextHolder.getContext().authentication = auth
        }
      )
    }
    chain.doFilter(request, response)
  }
}
