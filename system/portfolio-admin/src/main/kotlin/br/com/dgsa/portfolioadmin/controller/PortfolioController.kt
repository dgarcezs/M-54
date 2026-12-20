package br.com.dgsa.portfolioadmin.controller

import br.com.dgsa.portfolioadmin.domain.Portfolio
import br.com.dgsa.portfolioadmin.repository.PortfolioRepository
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
@RequestMapping("/api/portfolios")
class PortfolioController(
	private val portfolioRepository: PortfolioRepository,
) {

	@GetMapping
	fun list(): List<Portfolio> = portfolioRepository.findAll()

	@GetMapping("/{id}")
	fun get(@PathVariable id: Long): Portfolio =
		portfolioRepository.findById(id)
			.orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Portfolio $id not found") }

	@PostMapping
	fun create(@Valid @RequestBody portfolio: Portfolio): ResponseEntity<Portfolio> {
		validate(portfolio)
		val saved = portfolioRepository.save(portfolio)
		return ResponseEntity.status(HttpStatus.CREATED).body(saved)
	}

	@PutMapping("/{id}")
	fun update(@PathVariable id: Long, @Valid @RequestBody portfolio: Portfolio): Portfolio {
		validate(portfolio)
		val existing = portfolioRepository.findById(id)
			.orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Portfolio $id not found") }
		existing.description = portfolio.description
		existing.startDate = portfolio.startDate
		existing.currentDate = portfolio.currentDate
		existing.updatedAt = java.time.Instant.now()
		return portfolioRepository.save(existing)
	}

	@DeleteMapping("/{id}")
	fun delete(@PathVariable id: Long): ResponseEntity<Void> {
		if (!portfolioRepository.existsById(id)) {
			throw ResponseStatusException(HttpStatus.NOT_FOUND, "Portfolio $id not found")
		}
		portfolioRepository.deleteById(id)
		return ResponseEntity.noContent().build()
	}

	private fun validate(portfolio: Portfolio) {
		if (portfolio.description.isBlank()) {
			throw ResponseStatusException(HttpStatus.BAD_REQUEST, "description must not be blank")
		}
		if (portfolio.currentDate != null && portfolio.currentDate!!.isBefore(portfolio.startDate)) {
			throw ResponseStatusException(HttpStatus.BAD_REQUEST, "currentDate must not be before startDate")
		}
	}
}
