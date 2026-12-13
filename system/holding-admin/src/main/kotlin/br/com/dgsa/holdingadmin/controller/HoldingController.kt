package br.com.dgsa.holdingadmin.controller

import br.com.dgsa.holdingadmin.domain.Holding
import br.com.dgsa.holdingadmin.repository.HoldingRepository
import br.com.dgsa.holdingadmin.service.HoldingService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/holdings")
class HoldingController(
	private val holdingRepository: HoldingRepository,
	private val holdingService: HoldingService,
) {

	@GetMapping
	fun list(): List<Holding> = holdingRepository.findAll()

	@GetMapping("/{assetId}")
	fun get(@PathVariable assetId: Long): Holding =
		holdingRepository.findByAssetId(assetId)
			?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "No holding for asset $assetId")

	@PostMapping("/recalculate")
	fun recalculate(): List<Holding> = holdingService.recalculate()
}
