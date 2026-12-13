package br.com.dgsa.holdingadmin.domain

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "holdings")
class Holding(
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	val id: Long? = null,

	@Column(name = "asset_id", nullable = false, unique = true)
	var assetId: Long = 0,

	@Column(precision = 19, scale = 8)
	var quantity: BigDecimal = BigDecimal.ZERO,

	@Column(name = "average_price", precision = 19, scale = 8)
	var averagePrice: BigDecimal = BigDecimal.ZERO,

	@Column(name = "total_cost", precision = 19, scale = 2)
	var totalCost: BigDecimal = BigDecimal.ZERO,
) {
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	var updatedAt: Instant = Instant.now()
}
