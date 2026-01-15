package id.ten.ktarrowapi.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.Table

@Entity
@Table(name = "users")
class User(
  @Column(nullable = false, unique = true) var username: String,
  @Column(nullable = false) var passwordHash: String,
  @Column(nullable = false) var email: String,
  @ManyToMany(fetch = FetchType.EAGER)
  @JoinTable(
    name = "user_roles",
    joinColumns = [JoinColumn(name = "user_id")],
    inverseJoinColumns = [JoinColumn(name = "role_id")]
  )
  var roles: MutableSet<Role> = mutableSetOf(),
  @Column(nullable = false) var enabled: Boolean = true,
) {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) var id: Long? = null
}
