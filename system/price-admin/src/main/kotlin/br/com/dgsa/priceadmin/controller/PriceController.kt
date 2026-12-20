package br.com.dgsa.priceadmin.controller

import br.com.dgsa.priceadmin.domain.AssetPrice
import br.com.dgsa.priceadmin.repository.AssetPriceRepository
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
import java.time.LocalDate

@RestController
@RequestMapping("/api/prices")
class PriceController(
	private val priceRepository: AssetPriceRepository,
) {

	@GetMapping
	fun list(
		@RequestParam(required = false) assetId: Long?,
		@RequestParam(required = false) from: LocalDate?,
		@RequestParam(required = false) to: LocalDate?,
	): List<AssetPrice> = when {
		assetId != null && from != null && to != null ->
			priceRepository.findByAssetIdAndPriceDateBetweenOrderByPriceDateAsc(assetId, from, to)
		assetId != null && from != null ->
			priceRepository.findByAssetIdAndPriceDateBetweenOrderByPriceDateAsc(assetId, from, LocalDate.MAX)
		assetId != null && to != null ->
			priceRepository.findByAssetIdAndPriceDateBetweenOrderByPriceDateAsc(assetId, LocalDate.MIN, to)
		assetId != null -> priceRepository.findByAssetIdOrderByPriceDateDesc(assetId)
		from != null && to != null -> priceRepository.findByPriceDateBetweenOrderByPriceDateAscAssetIdAsc(from, to)
		else -> priceRepository.findAllByOrderByPriceDateDescAssetIdAsc()
	}

	@GetMapping("/{id}")
	fun get(@PathVariable id: Long): AssetPrice =
		priceRepository.findById(id)
			.orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Price $id not found") }

	@PostMapping
	fun create(@Valid @RequestBody price: AssetPrice): ResponseEntity<AssetPrice> {
		validate(price)
		priceRepository.findByAssetIdAndPriceDate(price.assetId, price.priceDate)?.let {
			throw ResponseStatusException(HttpStatus.CONFLICT, "Price for asset ${price.assetId} on ${price.priceDate} already exists")
		}
		val saved = priceRepository.save(price)
		return ResponseEntity.status(HttpStatus.CREATED).body(saved)
	}

	@PutMapping("/{id}")
	fun update(@PathVariable id: Long, @Valid @RequestBody price: AssetPrice): AssetPrice {
		validate(price)
		val existing = priceRepository.findById(id)
			.orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Price $id not found") }
		priceRepository.findByAssetIdAndPriceDate(price.assetId, price.priceDate)
			?.takeIf { it.id != id }
			?.let { throw ResponseStatusException(HttpStatus.CONFLICT, "Price for asset ${price.assetId} on ${price.priceDate} already exists") }
		existing.assetId = price.assetId
		existing.priceDate = price.priceDate
		existing.unitPrice = price.unitPrice
		return priceRepository.save(existing)
	}

	@DeleteMapping("/{id}")
	fun delete(@PathVariable id: Long): ResponseEntity<Void> {
		if (!priceRepository.existsById(id)) {
			throw ResponseStatusException(HttpStatus.NOT_FOUND, "Price $id not found")
		}
		priceRepository.deleteById(id)
		return ResponseEntity.noContent().build()
	}

	private fun validate(price: AssetPrice) {
		if (price.assetId <= 0) {
			throw ResponseStatusException(HttpStatus.BAD_REQUEST, "assetId must be positive")
		}
		if (price.unitPrice < BigDecimal.ZERO) {
			throw ResponseStatusException(HttpStatus.BAD_REQUEST, "unitPrice must not be negative")
		}
	}
}
