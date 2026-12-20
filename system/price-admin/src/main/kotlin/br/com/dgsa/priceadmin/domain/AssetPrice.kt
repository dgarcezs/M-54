package br.com.dgsa.priceadmin.domain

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
	name = "asset_prices",
	uniqueConstraints = [UniqueConstraint(columnNames = ["asset_id", "price_date"])],
)
class AssetPrice(
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	val id: Long? = null,

	@Column(name = "asset_id", nullable = false)
	var assetId: Long = 0,

	@Column(name = "price_date", nullable = false)
	var priceDate: LocalDate = LocalDate.now(),

	@Column(name = "unit_price", precision = 19, scale = 8)
	var unitPrice: BigDecimal = BigDecimal.ZERO,
) {
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	var createdAt: Instant = Instant.now()
}
