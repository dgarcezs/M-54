package br.com.dgsa.holdingadmin.client

import java.math.BigDecimal
import java.time.LocalDate

data class TransactionDto(
	val id: Long? = null,
	val assetId: Long = 0,
	val portfolioId: Long? = null,
	val type: String = "",
	val quantity: BigDecimal = BigDecimal.ZERO,
	val unitPrice: BigDecimal = BigDecimal.ZERO,
	val tradeDate: LocalDate? = null,
)
