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
@RequestMapping("/api/prices")
class PricesController(
	private val priceAdminClient: RestClient,
) {

	@GetMapping
	fun list(
		@RequestParam(required = false) assetId: Long?,
		@RequestParam(required = false) from: String?,
		@RequestParam(required = false) to: String?,
	): ResponseEntity<String> = proxy {
		val uri = buildString {
			append("/api/prices")
			val params = buildList {
				if (assetId != null) add("assetId=$assetId")
				if (from != null) add("from=$from")
				if (to != null) add("to=$to")
			}
			if (params.isNotEmpty()) append("?").append(params.joinToString("&"))
		}
		priceAdminClient.get()
			.uri(uri)
			.retrieve()
			.toEntity(String::class.java)
	}

	@GetMapping("/{id}")
	fun get(@PathVariable id: Long): ResponseEntity<String> = proxy {
		priceAdminClient.get()
			.uri("/api/prices/{id}", id)
			.retrieve()
			.toEntity(String::class.java)
	}

	@PostMapping("/import")
	fun importQuotes(
		@RequestParam(required = false) date: String?,
	): ResponseEntity<String> = proxy {
		priceAdminClient.post()
			.uri { builder ->
				builder.path("/api/prices/import").apply {
					if (date != null) queryParam("date", date)
				}.build()
			}
			.retrieve()
			.toEntity(String::class.java)
	}

	@PostMapping
	fun create(@RequestBody body: String): ResponseEntity<String> = proxy {
		priceAdminClient.post()
			.uri("/api/prices")
			.contentType(MediaType.APPLICATION_JSON)
			.body(body)
			.retrieve()
			.toEntity(String::class.java)
	}

	@PutMapping("/{id}")
	fun update(@PathVariable id: Long, @RequestBody body: String): ResponseEntity<String> = proxy {
		priceAdminClient.put()
			.uri("/api/prices/{id}", id)
			.contentType(MediaType.APPLICATION_JSON)
			.body(body)
			.retrieve()
			.toEntity(String::class.java)
	}

	@DeleteMapping("/{id}")
	fun delete(@PathVariable id: Long): ResponseEntity<String> = proxy {
		priceAdminClient.delete()
			.uri("/api/prices/{id}", id)
			.retrieve()
			.toEntity(String::class.java)
	}
}
