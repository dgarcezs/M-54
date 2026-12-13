package br.com.dgsa.holdingadmin.service

import br.com.dgsa.holdingadmin.client.TransactionDto
import br.com.dgsa.holdingadmin.domain.Holding
import br.com.dgsa.holdingadmin.repository.HoldingRepository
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
	private val transactionAdminClient: RestClient,
) {

	@Transactional
	fun recalculate(): List<Holding> {
		val transactions = fetchTransactions()
		val positions = computePositions(transactions)

		holdingRepository.deleteAll()
		holdingRepository.flush()
		val saved = positions.map { (assetId, pos) ->
			Holding(
				assetId = assetId,
				quantity = pos.quantity,
				averagePrice = pos.averagePrice,
				totalCost = pos.quantity.multiply(pos.averagePrice),
			).apply { updatedAt = Instant.now() }
		}
		return holdingRepository.saveAll(saved)
	}

	private fun fetchTransactions(): List<TransactionDto> {
		val array = transactionAdminClient.get()
			.uri("/api/transactions")
			.retrieve()
			.body(Array<TransactionDto>::class.java)
		return array?.toList() ?: emptyList()
	}

	private fun computePositions(transactions: List<TransactionDto>): Map<Long, Position> {
		val sorted = transactions.sortedWith(
			compareBy<TransactionDto> { it.tradeDate ?: LocalDate.MIN }
				.thenBy { it.id ?: 0L },
		)
		val positions = linkedMapOf<Long, Position>()
		for (tx in sorted) {
			val pos = positions.getOrPut(tx.assetId) { Position() }
			when (tx.type.uppercase()) {
				"BUY" -> pos.buy(tx.quantity, tx.unitPrice)
				"SELL" -> pos.sell(tx.quantity)
			}
		}
		return positions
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
	}
}
