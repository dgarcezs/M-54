package br.com.dgsa.caadmin.domain

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@Entity
@Table(name = "cash_provents")
class CashProvent(
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	val id: Long? = null,

	@Column(name = "portfolio_id", nullable = false)
	var portfolioId: Long = 0,

	@Column(name = "asset_id", nullable = false)
	var assetId: Long = 0,

	@Column(name = "payment_date", nullable = false)
	var paymentDate: LocalDate = LocalDate.now(),

	@Column(nullable = false, length = 50)
	var type: String = "",

	@Column(name = "base_quantity", precision = 19, scale = 8)
	var baseQuantity: BigDecimal = BigDecimal.ZERO,

	@Column(name = "gross_value", precision = 19, scale = 2)
	var grossValue: BigDecimal = BigDecimal.ZERO,

	@Column(name = "tax_amount", precision = 19, scale = 2)
	var taxAmount: BigDecimal = BigDecimal.ZERO,

	@Column(name = "tax_rate", precision = 19, scale = 8)
	var taxRate: BigDecimal = BigDecimal.ZERO,
) {
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	var createdAt: Instant = Instant.now()

	@Column(name = "net_value", precision = 19, scale = 2)
	var netValue: BigDecimal = BigDecimal.ZERO
}
