package id.ten.ktarrowapi.security

import arrow.core.Either
import id.ten.ktarrowapi.domain.PersistenceError
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import io.jsonwebtoken.security.Keys
import java.security.Key
import java.time.Instant
import java.util.Date
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service

@Service
class JwtService(
  @Value("\${security.jwt.secret}") private val secret: String,
  @Value("\${security.jwt.issuer}") private val issuer: String,
  @Value("\${security.jwt.access-exp-minutes}") private val accessExpMinutes: Long,
) {
  private val key: Key = Keys.hmacShaKeyFor(secret.toByteArray())

  fun generateAccessToken(
    subject: String,
    roles: List<String>
  ): Either<PersistenceError, Pair<String, Long>> =
    Either.catch {
        val now = Instant.now()
        val exp = now.plusSeconds(accessExpMinutes * 60)
        val token =
          Jwts.builder()
            .setSubject(subject)
            .setIssuer(issuer)
            .setIssuedAt(Date.from(now))
            .setExpiration(Date.from(exp))
            .claim("roles", roles)
            .signWith(key, SignatureAlgorithm.HS256)
            .compact()
        token to (accessExpMinutes * 60)
      }
      .mapLeft { PersistenceError("Failed to generate access token") }

  fun parse(token: String): Either<PersistenceError, Claims> =
    Either.catch { Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).body }
      .mapLeft { PersistenceError("Invalid or expired token") }
}
