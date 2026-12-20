package br.com.dgsa.holdingadmin.client

import java.math.BigDecimal
import java.time.LocalDate

data class PriceDto(
	val id: Long? = null,
	val assetId: Long = 0,
	val priceDate: LocalDate? = null,
	val unitPrice: BigDecimal = BigDecimal.ZERO,
)
