package br.com.dgsa.webserver.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.client.RestClient

@RestController
@RequestMapping("/api/holdings")
class HoldingsController(
	private val holdingAdminClient: RestClient,
) {

	@GetMapping
	fun list(): ResponseEntity<String> = proxy {
		holdingAdminClient.get()
			.uri("/api/holdings")
			.retrieve()
			.toEntity(String::class.java)
	}

	@GetMapping("/{assetId}")
	fun get(@PathVariable assetId: Long): ResponseEntity<String> = proxy {
		holdingAdminClient.get()
			.uri("/api/holdings/{assetId}", assetId)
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
