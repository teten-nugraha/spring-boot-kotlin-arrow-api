package id.ten.ktarrowapi.repository

import id.ten.ktarrowapi.entity.RefreshToken
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface RefreshTokenRepository : JpaRepository<RefreshToken, Long> {
  fun findByTokenHash(hash: String): RefreshToken?
}
