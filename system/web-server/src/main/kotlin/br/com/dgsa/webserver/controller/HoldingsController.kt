package br.com.dgsa.webserver.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.client.RestClient

@RestController
@RequestMapping("/api/holdings")
class HoldingsController(
	private val holdingAdminClient: RestClient,
) {

	@GetMapping
	fun list(
		@RequestParam(required = false) portfolioId: Long?,
		@RequestParam(required = false) assetId: Long?,
	): ResponseEntity<String> = proxy {
		holdingAdminClient.get()
			.uri { uri ->
				uri.path("/api/holdings")
				if (portfolioId != null) uri.queryParam("portfolioId", portfolioId)
				if (assetId != null) uri.queryParam("assetId", assetId)
				uri.build()
			}
			.retrieve()
			.toEntity(String::class.java)
	}

	@GetMapping("/latest")
	fun latest(
		@RequestParam(required = false) portfolioId: Long?,
	): ResponseEntity<String> = proxy {
		holdingAdminClient.get()
			.uri { uri ->
				uri.path("/api/holdings/latest")
				if (portfolioId != null) uri.queryParam("portfolioId", portfolioId)
				uri.build()
			}
			.retrieve()
			.toEntity(String::class.java)
	}

	@GetMapping("/{portfolioId}/{assetId}")
	fun get(@PathVariable portfolioId: Long, @PathVariable assetId: Long): ResponseEntity<String> = proxy {
		holdingAdminClient.get()
			.uri("/api/holdings/{portfolioId}/{assetId}", portfolioId, assetId)
			.retrieve()
			.toEntity(String::class.java)
	}

	@PostMapping("/recalculate")
	fun recalculate(): ResponseEntity<String> = proxy {
		holdingAdminClient.post()
			.uri("/api/holdings/recalculate")
			.retrieve()
			.toEntity(String::class.java)
	}
}
