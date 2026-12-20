package br.com.dgsa.caadmin.controller

import br.com.dgsa.caadmin.domain.ProventType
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
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/provent-types")
class ProventTypeController(
	private val proventTypeRepository: ProventTypeRepository,
) {

	@GetMapping
	fun list(): List<ProventType> = proventTypeRepository.findAll()

	@GetMapping("/{id}")
	fun get(@PathVariable id: Long): ProventType =
		proventTypeRepository.findById(id)
			.orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "ProventType $id not found") }

	@PostMapping
	fun create(@Valid @RequestBody proventType: ProventType): ResponseEntity<ProventType> {
		validate(proventType)
		proventTypeRepository.findByCodeIgnoreCase(proventType.code)?.let {
			throw ResponseStatusException(HttpStatus.CONFLICT, "Provent type ${proventType.code} already exists")
		}
		val saved = proventTypeRepository.save(proventType)
		return ResponseEntity.status(HttpStatus.CREATED).body(saved)
	}

	@PutMapping("/{id}")
	fun update(@PathVariable id: Long, @Valid @RequestBody proventType: ProventType): ProventType {
		validate(proventType)
		val existing = proventTypeRepository.findById(id)
			.orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "ProventType $id not found") }
		proventTypeRepository.findByCodeIgnoreCase(proventType.code)
			?.takeIf { it.id != id }
			?.let { throw ResponseStatusException(HttpStatus.CONFLICT, "Provent type ${proventType.code} already exists") }
		existing.code = proventType.code
		existing.description = proventType.description
		return proventTypeRepository.save(existing)
	}

	@DeleteMapping("/{id}")
	fun delete(@PathVariable id: Long): ResponseEntity<Void> {
		if (!proventTypeRepository.existsById(id)) {
			throw ResponseStatusException(HttpStatus.NOT_FOUND, "ProventType $id not found")
		}
		proventTypeRepository.deleteById(id)
		return ResponseEntity.noContent().build()
	}

	private fun validate(proventType: ProventType) {
		if (proventType.code.isBlank()) {
			throw ResponseStatusException(HttpStatus.BAD_REQUEST, "code must not be blank")
		}
	}
}
