package br.com.dgsa.caadmin.controller

import br.com.dgsa.caadmin.domain.CashProvent
import br.com.dgsa.caadmin.repository.CashProventRepository
import br.com.dgsa.caadmin.repository.ProventTypeRepository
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
import java.math.RoundingMode
import java.time.LocalDate

@RestController
@RequestMapping("/api/provents")
class CashProventController(
	private val proventRepository: CashProventRepository,
	private val proventTypeRepository: ProventTypeRepository,
) {

	@GetMapping
	fun list(
		@RequestParam(required = false) portfolioId: Long?,
		@RequestParam(required = false) assetId: Long?,
		@RequestParam(required = false) type: String?,
		@RequestParam(required = false) from: LocalDate?,
		@RequestParam(required = false) to: LocalDate?,
	): List<CashProvent> = when {
		portfolioId != null && assetId != null && type != null ->
			proventRepository.findByPortfolioIdAndAssetIdAndTypeOrderByPaymentDateDesc(portfolioId, assetId, type)
		portfolioId != null && assetId != null ->
			proventRepository.findByPortfolioIdAndAssetIdOrderByPaymentDateDesc(portfolioId, assetId)
		portfolioId != null && type != null ->
			proventRepository.findByPortfolioIdAndTypeOrderByPaymentDateDesc(portfolioId, type)
		portfolioId != null ->
			if (from != null && to != null)
				proventRepository.findByPortfolioIdAndPaymentDateBetweenOrderByPaymentDateDesc(portfolioId, from, to)
			else proventRepository.findByPortfolioIdOrderByPaymentDateDesc(portfolioId)
		else -> proventRepository.findAllByOrderByPaymentDateDesc()
	}

	@GetMapping("/{id}")
	fun get(@PathVariable id: Long): CashProvent =
		proventRepository.findById(id)
			.orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Provent $id not found") }

	@PostMapping
	fun create(@Valid @RequestBody provent: CashProvent): ResponseEntity<CashProvent> {
		apply(provent)
		val saved = proventRepository.save(provent)
		return ResponseEntity.status(HttpStatus.CREATED).body(saved)
	}

	@PutMapping("/{id}")
	fun update(@PathVariable id: Long, @Valid @RequestBody provent: CashProvent): CashProvent {
		val existing = proventRepository.findById(id)
			.orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Provent $id not found") }
		apply(provent)
		existing.portfolioId = provent.portfolioId
		existing.assetId = provent.assetId
		existing.paymentDate = provent.paymentDate
		existing.type = provent.type
		existing.baseQuantity = provent.baseQuantity
		existing.grossValue = provent.grossValue
		existing.taxAmount = provent.taxAmount
		existing.taxRate = provent.taxRate
		existing.netValue = provent.netValue
		return proventRepository.save(existing)
	}

	@DeleteMapping("/{id}")
	fun delete(@PathVariable id: Long): ResponseEntity<Void> {
		if (!proventRepository.existsById(id)) {
			throw ResponseStatusException(HttpStatus.NOT_FOUND, "Provent $id not found")
		}
		proventRepository.deleteById(id)
		return ResponseEntity.noContent().build()
	}

	private fun apply(provent: CashProvent) {
		if (provent.portfolioId <= 0) {
			throw ResponseStatusException(HttpStatus.BAD_REQUEST, "portfolioId must be positive")
		}
		if (provent.assetId <= 0) {
			throw ResponseStatusException(HttpStatus.BAD_REQUEST, "assetId must be positive")
		}
		if (provent.type.isBlank()) {
			throw ResponseStatusException(HttpStatus.BAD_REQUEST, "type must not be blank")
		}
		proventTypeRepository.findByCodeIgnoreCase(provent.type)
			?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown provent type: ${provent.type}")
		if (provent.baseQuantity < BigDecimal.ZERO || provent.grossValue < BigDecimal.ZERO ||
			provent.taxAmount < BigDecimal.ZERO || provent.taxRate < BigDecimal.ZERO
		) {
			throw ResponseStatusException(HttpStatus.BAD_REQUEST, "values must not be negative")
		}
		provent.netValue = provent.grossValue.subtract(provent.taxAmount)
			.setScale(2, RoundingMode.HALF_UP)
	}
}
