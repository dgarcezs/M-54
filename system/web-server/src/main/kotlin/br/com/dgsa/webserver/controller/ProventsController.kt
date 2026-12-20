package br.com.dgsa.webserver.controller

import org.springframework.http.MediaType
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
import org.springframework.web.client.RestClient

@RestController
@RequestMapping("/api/provents")
class ProventsController(
	private val caAdminClient: RestClient,
) {

	@GetMapping
	fun list(
		@RequestParam(required = false) portfolioId: Long?,
		@RequestParam(required = false) assetId: Long?,
		@RequestParam(required = false) type: String?,
		@RequestParam(required = false) from: String?,
		@RequestParam(required = false) to: String?,
	): ResponseEntity<String> = proxy {
		caAdminClient.get()
			.uri { uri ->
				uri.path("/api/provents")
				if (portfolioId != null) uri.queryParam("portfolioId", portfolioId)
				if (assetId != null) uri.queryParam("assetId", assetId)
				if (type != null) uri.queryParam("type", type)
				if (from != null) uri.queryParam("from", from)
				if (to != null) uri.queryParam("to", to)
				uri.build()
			}
			.retrieve()
			.toEntity(String::class.java)
	}

	@GetMapping("/{id}")
	fun get(@PathVariable id: Long): ResponseEntity<String> = proxy {
		caAdminClient.get()
			.uri("/api/provents/{id}", id)
			.retrieve()
			.toEntity(String::class.java)
	}

	@PostMapping
	fun create(@RequestBody body: String): ResponseEntity<String> = proxy {
		caAdminClient.post()
			.uri("/api/provents")
			.contentType(MediaType.APPLICATION_JSON)
			.body(body)
			.retrieve()
			.toEntity(String::class.java)
	}

	@PutMapping("/{id}")
	fun update(@PathVariable id: Long, @RequestBody body: String): ResponseEntity<String> = proxy {
		caAdminClient.put()
			.uri("/api/provents/{id}", id)
			.contentType(MediaType.APPLICATION_JSON)
			.body(body)
			.retrieve()
			.toEntity(String::class.java)
	}

	@DeleteMapping("/{id}")
	fun delete(@PathVariable id: Long): ResponseEntity<String> = proxy {
		caAdminClient.delete()
			.uri("/api/provents/{id}", id)
			.retrieve()
			.toEntity(String::class.java)
	}
}
