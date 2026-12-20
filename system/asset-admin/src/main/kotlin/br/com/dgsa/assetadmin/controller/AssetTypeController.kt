package br.com.dgsa.assetadmin.controller

import br.com.dgsa.assetadmin.domain.AssetType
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
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/asset-types")
class AssetTypeController(
	private val assetTypeRepository: AssetTypeRepository,
) {

	@GetMapping
	fun list(): List<AssetType> = assetTypeRepository.findAll()

	@GetMapping("/{id}")
	fun get(@PathVariable id: Long): AssetType =
		assetTypeRepository.findById(id)
			.orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "AssetType $id not found") }

	@PostMapping
	fun create(@Valid @RequestBody assetType: AssetType): ResponseEntity<AssetType> {
		validate(assetType)
		assetTypeRepository.findByCodeIgnoreCase(assetType.code)?.let {
			throw ResponseStatusException(HttpStatus.CONFLICT, "Asset type ${assetType.code} already exists")
		}
		val saved = assetTypeRepository.save(assetType)
		return ResponseEntity.status(HttpStatus.CREATED).body(saved)
	}

	@PutMapping("/{id}")
	fun update(@PathVariable id: Long, @Valid @RequestBody assetType: AssetType): AssetType {
		validate(assetType)
		val existing = assetTypeRepository.findById(id)
			.orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "AssetType $id not found") }
		assetTypeRepository.findByCodeIgnoreCase(assetType.code)
			?.takeIf { it.id != id }
			?.let { throw ResponseStatusException(HttpStatus.CONFLICT, "Asset type ${assetType.code} already exists") }
		existing.code = assetType.code
		existing.description = assetType.description
		return assetTypeRepository.save(existing)
	}

	@DeleteMapping("/{id}")
	fun delete(@PathVariable id: Long): ResponseEntity<Void> {
		if (!assetTypeRepository.existsById(id)) {
			throw ResponseStatusException(HttpStatus.NOT_FOUND, "AssetType $id not found")
		}
		assetTypeRepository.deleteById(id)
		return ResponseEntity.noContent().build()
	}

	private fun validate(assetType: AssetType) {
		if (assetType.code.isBlank()) {
			throw ResponseStatusException(HttpStatus.BAD_REQUEST, "code must not be blank")
		}
	}
}
