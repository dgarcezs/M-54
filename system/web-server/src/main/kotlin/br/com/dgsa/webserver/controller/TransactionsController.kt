package br.com.dgsa.webserver.controller

import org.springframework.http.HttpStatusCode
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
import org.springframework.web.client.RestClientResponseException

@RestController
@RequestMapping("/api/transactions")
class TransactionsController(
	private val transactionAdminClient: RestClient,
) {

	@GetMapping
	fun list(
		@RequestParam(required = false) assetId: Long?,
		@RequestParam(required = false) portfolioId: Long?,
		@RequestParam(required = false) type: String?,
	): ResponseEntity<String> = proxy {
		val uri = buildString {
			append("/api/transactions")
			val params = buildList {
				if (assetId != null) add("assetId=$assetId")
				if (portfolioId != null) add("portfolioId=$portfolioId")
				if (type != null) add("type=$type")
			}
			if (params.isNotEmpty()) append("?").append(params.joinToString("&"))
		}
		transactionAdminClient.get()
			.uri(uri)
			.retrieve()
			.toEntity(String::class.java)
	}

	@GetMapping("/{id}")
	fun get(@PathVariable id: Long): ResponseEntity<String> = proxy {
		transactionAdminClient.get()
			.uri("/api/transactions/{id}", id)
			.retrieve()
			.toEntity(String::class.java)
	}

	@PostMapping
	fun create(@RequestBody body: String): ResponseEntity<String> = proxy {
		transactionAdminClient.post()
			.uri("/api/transactions")
			.contentType(MediaType.APPLICATION_JSON)
			.body(body)
			.retrieve()
			.toEntity(String::class.java)
	}

	@PutMapping("/{id}")
	fun update(@PathVariable id: Long, @RequestBody body: String): ResponseEntity<String> = proxy {
		transactionAdminClient.put()
			.uri("/api/transactions/{id}", id)
			.contentType(MediaType.APPLICATION_JSON)
			.body(body)
			.retrieve()
			.toEntity(String::class.java)
	}

	@DeleteMapping("/{id}")
	fun delete(@PathVariable id: Long): ResponseEntity<String> = proxy {
		transactionAdminClient.delete()
			.uri("/api/transactions/{id}", id)
			.retrieve()
			.toEntity(String::class.java)
	}
}
