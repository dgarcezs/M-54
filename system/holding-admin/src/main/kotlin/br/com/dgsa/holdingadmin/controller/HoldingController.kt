package br.com.dgsa.holdingadmin.controller

import br.com.dgsa.holdingadmin.domain.Holding
import br.com.dgsa.holdingadmin.repository.HoldingRepository
import br.com.dgsa.holdingadmin.service.HoldingService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/holdings")
class HoldingController(
	private val holdingRepository: HoldingRepository,
	private val holdingService: HoldingService,
) {

	@GetMapping
	fun list(
		@RequestParam(required = false) portfolioId: Long?,
		@RequestParam(required = false) assetId: Long?,
	): List<Holding> = when {
		portfolioId != null && assetId != null ->
			holdingRepository.findByPortfolioIdAndAssetIdOrderByHoldingDateDesc(portfolioId, assetId)
		portfolioId != null -> holdingRepository.findByPortfolioIdOrderByAssetIdAscHoldingDateDesc(portfolioId)
		else -> holdingRepository.findAllByOrderByPortfolioIdAscAssetIdAscHoldingDateDesc()
	}

	@GetMapping("/latest")
	fun latest(
		@RequestParam(required = false) portfolioId: Long?,
	): List<Holding> =
		(portfolioId?.let { holdingRepository.findByPortfolioIdOrderByAssetIdAscHoldingDateDesc(it) }
			?: holdingRepository.findAllByOrderByPortfolioIdAscAssetIdAscHoldingDateDesc())
			.sortedByDescending { it.holdingDate }
			.groupBy { it.portfolioId to it.assetId }
			.mapValues { it.value.first() }
			.values.toList()

	@GetMapping("/{portfolioId}/{assetId}")
	fun get(@PathVariable portfolioId: Long, @PathVariable assetId: Long): List<Holding> =
		holdingRepository.findByPortfolioIdAndAssetIdOrderByHoldingDateDesc(portfolioId, assetId)
			.ifEmpty { throw ResponseStatusException(HttpStatus.NOT_FOUND, "No holding for asset $assetId in portfolio $portfolioId") }

	@PostMapping("/recalculate")
	fun recalculate(): List<Holding> = holdingService.recalculate()
}
