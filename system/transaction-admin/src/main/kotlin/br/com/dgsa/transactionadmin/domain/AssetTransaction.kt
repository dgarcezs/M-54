package br.com.dgsa.transactionadmin.domain

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@Entity
@Table(name = "asset_transactions")
class AssetTransaction(
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	val id: Long? = null,

	var assetId: Long = 0,

	@Column(name = "portfolio_id")
	var portfolioId: Long? = null,

	@Enumerated(EnumType.STRING)
	var type: TransactionType = TransactionType.BUY,

	@Column(precision = 19, scale = 8)
	var quantity: BigDecimal = BigDecimal.ZERO,

	@Column(precision = 19, scale = 8)
	var unitPrice: BigDecimal = BigDecimal.ZERO,

	@Column(precision = 19, scale = 2)
	var fees: BigDecimal = BigDecimal.ZERO,

	var tradeDate: LocalDate = LocalDate.now(),

	var notes: String? = null,
) {
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	var createdAt: Instant = Instant.now()

	val totalAmount: BigDecimal
		get() = quantity.multiply(unitPrice)
}

enum class TransactionType {
	BUY,
	SELL,
	CARREGAMENTO,
}
