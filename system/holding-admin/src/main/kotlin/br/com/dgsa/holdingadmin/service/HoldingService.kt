package br.com.dgsa.holdingadmin.service

import br.com.dgsa.holdingadmin.client.PortfolioDto
import br.com.dgsa.holdingadmin.client.PriceDto
import br.com.dgsa.holdingadmin.client.TransactionDto
import br.com.dgsa.holdingadmin.domain.Holding
import br.com.dgsa.holdingadmin.repository.HoldingRepository
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.client.RestClient
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate

@Service
class HoldingService(
	private val holdingRepository: HoldingRepository,
	@Qualifier("transactionAdminClient") private val transactionAdminClient: RestClient,
	@Qualifier("priceAdminClient") private val priceAdminClient: RestClient,
	@Qualifier("portfolioAdminClient") private val portfolioAdminClient: RestClient,
) {

	@Transactional
	fun recalculate(): List<Holding> {
		val portfolios = fetchPortfolios()
		val transactions = fetchTransactions()
		val prices = fetchPrices().associateBy { it.assetId to it.priceDate }

		val holdings = mutableListOf<Holding>()
		portfolios.forEach { portfolio ->
			val startDate = portfolio.startDate ?: LocalDate.MIN
			val endDate = portfolio.currentDate ?: LocalDate.MAX

			transactions
				.filter { it.portfolioId == portfolio.id }
				.filter { (it.tradeDate ?: LocalDate.MIN) in startDate..endDate }
				.groupBy { it.assetId }
				.forEach { (assetId, txs) ->
					val position = Position()
					txs.sortedWith(compareBy<TransactionDto> { it.tradeDate ?: LocalDate.MIN }.thenBy { it.id ?: 0L })
						.groupBy { it.tradeDate ?: LocalDate.now() }
						.toSortedMap()
						.forEach { (date, dayTransactions) ->
							dayTransactions.forEach { tx ->
								when (tx.type.uppercase()) {
									"BUY" -> position.buy(tx.quantity, tx.unitPrice)
									"SELL" -> position.sell(tx.quantity)
									"CARREGAMENTO" -> position.carregar(tx.quantity, tx.unitPrice)
								}
							}
							val pu = prices[assetId to date]?.unitPrice
							holdings += Holding(
								portfolioId = portfolio.id ?: 0L,
								assetId = assetId,
								holdingDate = date,
								quantity = position.quantity,
								averagePrice = position.averagePrice,
								unitPrice = pu,
								totalValue = pu?.let { position.quantity.multiply(it) },
								totalCost = position.quantity.multiply(position.averagePrice),
							).apply { updatedAt = Instant.now() }
						}
				}
		}

		holdingRepository.deleteAll()
		holdingRepository.flush()
		return holdingRepository.saveAll(holdings)
	}

	private fun fetchPortfolios(): List<PortfolioDto> {
		val array = portfolioAdminClient.get()
			.uri("/api/portfolios")
			.retrieve()
			.body(Array<PortfolioDto>::class.java)
		return array?.toList() ?: emptyList()
	}

	private fun fetchTransactions(): List<TransactionDto> {
		val array = transactionAdminClient.get()
			.uri("/api/transactions")
			.retrieve()
			.body(Array<TransactionDto>::class.java)
		return array?.toList() ?: emptyList()
	}

	private fun fetchPrices(): List<PriceDto> {
		val array = priceAdminClient.get()
			.uri("/api/prices")
			.retrieve()
			.body(Array<PriceDto>::class.java)
		return array?.toList() ?: emptyList()
	}

	private class Position {
		var quantity: BigDecimal = BigDecimal.ZERO
		var averagePrice: BigDecimal = BigDecimal.ZERO

		fun buy(qty: BigDecimal, price: BigDecimal) {
			val totalCost = quantity.multiply(averagePrice).add(qty.multiply(price))
			quantity = quantity.add(qty)
			averagePrice = if (quantity.signum() > 0) {
				totalCost.divide(quantity, 8, RoundingMode.HALF_UP)
			} else {
				BigDecimal.ZERO
			}
		}

		fun sell(qty: BigDecimal) {
			val newQty = quantity.subtract(qty)
			if (newQty.signum() <= 0) {
				quantity = BigDecimal.ZERO
				averagePrice = BigDecimal.ZERO
			} else {
				quantity = newQty
			}
		}

		fun carregar(qty: BigDecimal, price: BigDecimal) {
			quantity = qty
			averagePrice = price
		}
	}
}
