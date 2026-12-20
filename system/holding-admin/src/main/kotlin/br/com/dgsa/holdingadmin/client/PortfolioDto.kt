package br.com.dgsa.holdingadmin.client

import java.time.LocalDate

data class PortfolioDto(
	val id: Long? = null,
	val description: String = "",
	val startDate: LocalDate? = null,
	val currentDate: LocalDate? = null,
)
