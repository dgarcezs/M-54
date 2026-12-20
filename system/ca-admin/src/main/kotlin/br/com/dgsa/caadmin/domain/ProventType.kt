package br.com.dgsa.caadmin.domain

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "provent_types")
class ProventType(
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	val id: Long? = null,

	@Column(nullable = false, unique = true, length = 50)
	var code: String = "",

	var description: String? = null,
) {
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	var createdAt: Instant = Instant.now()
}
