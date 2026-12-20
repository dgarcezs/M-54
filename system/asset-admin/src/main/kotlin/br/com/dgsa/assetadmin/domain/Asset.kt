package br.com.dgsa.assetadmin.domain

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "assets")
class Asset(
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	val id: Long? = null,

	var ticker: String = "",

	var name: String = "",

	var type: String = "",

	var currency: String = "BRL",

	var sector: String? = null,

	var description: String? = null,

	var averagePrice: BigDecimal? = null,
) {
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	var createdAt: Instant = Instant.now()
}
