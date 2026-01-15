package id.ten.ktarrowapi.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "refresh_token", indexes = [Index(columnList = "user_id")])
class RefreshToken(
  @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id", nullable = false) var user: User,
  @Column(nullable = false) var tokenHash: String, // store hash of the refresh token, not plaintext
  @Column(nullable = false) var issuedAt: Instant,
  @Column(nullable = false) var expiresAt: Instant,
  @Column(nullable = false) var revoked: Boolean = false
) {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) var id: Long? = null
}
