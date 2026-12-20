package br.com.dgsa.transactionadmin.controller

import br.com.dgsa.transactionadmin.client.HoldingAdminNotifier
import br.com.dgsa.transactionadmin.domain.AssetTransaction
import br.com.dgsa.transactionadmin.domain.TransactionType
import br.com.dgsa.transactionadmin.repository.AssetTransactionRepository
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.math.BigDecimal

@RestController
@RequestMapping("/api/transactions")
class TransactionController(
	private val transactionRepository: AssetTransactionRepository,
	private val holdingAdminNotifier: HoldingAdminNotifier,
) {

	@GetMapping
	fun list(
		@RequestParam(required = false) assetId: Long?,
		@RequestParam(required = false) portfolioId: Long?,
		@RequestParam(required = false) type: TransactionType?,
	): List<AssetTransaction> = when {
		portfolioId != null && assetId != null && type != null ->
			transactionRepository.findByPortfolioIdAndAssetIdAndTypeOrderByTradeDateDesc(portfolioId, assetId, type)
		portfolioId != null && assetId != null ->
			transactionRepository.findByPortfolioIdAndAssetIdOrderByTradeDateDesc(portfolioId, assetId)
		portfolioId != null && type != null ->
			transactionRepository.findByPortfolioIdAndTypeOrderByTradeDateDesc(portfolioId, type)
		portfolioId != null ->
			transactionRepository.findByPortfolioIdOrderByTradeDateDesc(portfolioId)
		assetId != null && type != null ->
			transactionRepository.findByAssetIdAndTypeOrderByTradeDateDesc(assetId, type)
		assetId != null ->
			transactionRepository.findByAssetIdOrderByTradeDateDesc(assetId)
		else -> transactionRepository.findAllByOrderByTradeDateDesc()
	}

	@GetMapping("/{id}")
	fun get(@PathVariable id: Long): AssetTransaction =
		transactionRepository.findById(id)
			.orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction $id not found") }

	@PostMapping
	fun create(@Valid @RequestBody transaction: AssetTransaction): ResponseEntity<AssetTransaction> {
		validate(transaction)
		val saved = transactionRepository.save(transaction)
		holdingAdminNotifier.notifyRecalculate()
		return ResponseEntity.status(HttpStatus.CREATED).body(saved)
	}

	@PutMapping("/{id}")
	fun update(
		@PathVariable id: Long,
		@Valid @RequestBody transaction: AssetTransaction,
	): AssetTransaction {
		validate(transaction)
		val existing = transactionRepository.findById(id)
			.orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction $id not found") }
		existing.assetId = transaction.assetId
		existing.portfolioId = transaction.portfolioId
		existing.type = transaction.type
		existing.quantity = transaction.quantity
		existing.unitPrice = transaction.unitPrice
		existing.fees = transaction.fees
		existing.tradeDate = transaction.tradeDate
		existing.notes = transaction.notes
		val saved = transactionRepository.save(existing)
		holdingAdminNotifier.notifyRecalculate()
		return saved
	}

	@DeleteMapping("/{id}")
	fun delete(@PathVariable id: Long): ResponseEntity<Void> {
		if (!transactionRepository.existsById(id)) {
			throw ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction $id not found")
		}
		transactionRepository.deleteById(id)
		holdingAdminNotifier.notifyRecalculate()
		return ResponseEntity.noContent().build()
	}

	private fun validate(transaction: AssetTransaction) {
		if (transaction.assetId <= 0) {
			throw ResponseStatusException(HttpStatus.BAD_REQUEST, "assetId must be positive")
		}
		if (transaction.quantity <= BigDecimal.ZERO) {
			throw ResponseStatusException(HttpStatus.BAD_REQUEST, "quantity must be positive")
		}
		if (transaction.unitPrice < BigDecimal.ZERO) {
			throw ResponseStatusException(HttpStatus.BAD_REQUEST, "unitPrice must not be negative")
		}
		if (transaction.fees < BigDecimal.ZERO) {
			throw ResponseStatusException(HttpStatus.BAD_REQUEST, "fees must not be negative")
		}
	}
}
