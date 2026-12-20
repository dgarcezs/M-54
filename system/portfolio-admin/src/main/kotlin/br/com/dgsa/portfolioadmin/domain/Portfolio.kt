package br.com.dgsa.portfolioadmin.domain

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.time.LocalDate

@Entity
@Table(name = "portfolios")
class Portfolio(
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	val id: Long? = null,

	@Column(nullable = false)
	var description: String = "",

	@Column(name = "start_date", nullable = false)
	var startDate: LocalDate = LocalDate.now(),

	@Column(name = "as_of_date")
	var currentDate: LocalDate? = null,
) {
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	var createdAt: Instant = Instant.now()

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	var updatedAt: Instant = Instant.now()
}
