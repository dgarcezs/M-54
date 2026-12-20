package br.com.dgsa.holdingadmin.domain

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@Entity
@Table(
	name = "holdings",
	uniqueConstraints = [UniqueConstraint(columnNames = ["portfolio_id", "asset_id", "holding_date"])],
)
class Holding(
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	val id: Long? = null,

	@Column(name = "portfolio_id", nullable = false)
	var portfolioId: Long = 0,

	@Column(name = "asset_id", nullable = false)
	var assetId: Long = 0,

	@Column(name = "holding_date", nullable = false)
	var holdingDate: LocalDate = LocalDate.now(),

	@Column(precision = 19, scale = 8)
	var quantity: BigDecimal = BigDecimal.ZERO,

	@Column(name = "average_price", precision = 19, scale = 8)
	var averagePrice: BigDecimal = BigDecimal.ZERO,

	@Column(name = "unit_price", precision = 19, scale = 8)
	var unitPrice: BigDecimal? = null,

	@Column(name = "total_value", precision = 19, scale = 2)
	var totalValue: BigDecimal? = null,

	@Column(name = "total_cost", precision = 19, scale = 2)
	var totalCost: BigDecimal = BigDecimal.ZERO,
) {
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	var updatedAt: Instant = Instant.now()
}
