package br.com.dgsa.assetadmin.controller

import br.com.dgsa.assetadmin.domain.Asset
import br.com.dgsa.assetadmin.repository.AssetRepository
import br.com.dgsa.assetadmin.repository.AssetTypeRepository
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

@RestController
@RequestMapping("/api/assets")
class AssetController(
	private val assetRepository: AssetRepository,
	private val assetTypeRepository: AssetTypeRepository,
) {

	@GetMapping
	fun list(
		@RequestParam(required = false) type: String?,
	): List<Asset> =
		if (type != null) assetRepository.findByType(type) else assetRepository.findAll()

	@GetMapping("/{id}")
	fun get(@PathVariable id: Long): Asset =
		assetRepository.findById(id)
			.orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Asset $id not found") }

	@PostMapping
	fun create(@Valid @RequestBody asset: Asset): ResponseEntity<Asset> {
		validate(asset)
		assetRepository.findByTickerIgnoreCase(asset.ticker)?.let {
			throw ResponseStatusException(HttpStatus.CONFLICT, "Ticker ${asset.ticker} already exists")
		}
		val saved = assetRepository.save(asset)
		return ResponseEntity.status(HttpStatus.CREATED).body(saved)
	}

	@PutMapping("/{id}")
	fun update(
		@PathVariable id: Long,
		@Valid @RequestBody asset: Asset,
	): Asset {
		validate(asset)
		val existing = assetRepository.findById(id)
			.orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Asset $id not found") }
		existing.ticker = asset.ticker
		existing.name = asset.name
		existing.type = asset.type
		existing.currency = asset.currency
		existing.sector = asset.sector
		existing.description = asset.description
		existing.averagePrice = asset.averagePrice
		return assetRepository.save(existing)
	}

	@DeleteMapping("/{id}")
	fun delete(@PathVariable id: Long): ResponseEntity<Void> {
		if (!assetRepository.existsById(id)) {
			throw ResponseStatusException(HttpStatus.NOT_FOUND, "Asset $id not found")
		}
		assetRepository.deleteById(id)
		return ResponseEntity.noContent().build()
	}

	private fun validate(asset: Asset) {
		if (asset.type.isBlank()) {
			throw ResponseStatusException(HttpStatus.BAD_REQUEST, "type must not be blank")
		}
		assetTypeRepository.findByCodeIgnoreCase(asset.type)
			?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown asset type: ${asset.type}")
	}
}
