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
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.client.RestClient

@RestController
@RequestMapping("/api/portfolios")
class PortfolioController(
	private val portfolioAdminClient: RestClient,
) {

	@GetMapping
	fun list(): ResponseEntity<String> = proxy {
		portfolioAdminClient.get()
			.uri("/api/portfolios")
			.retrieve()
			.toEntity(String::class.java)
	}

	@GetMapping("/{id}")
	fun get(@PathVariable id: Long): ResponseEntity<String> = proxy {
		portfolioAdminClient.get()
			.uri("/api/portfolios/{id}", id)
			.retrieve()
			.toEntity(String::class.java)
	}

	@PostMapping
	fun create(@RequestBody body: String): ResponseEntity<String> = proxy {
		portfolioAdminClient.post()
			.uri("/api/portfolios")
			.contentType(MediaType.APPLICATION_JSON)
			.body(body)
			.retrieve()
			.toEntity(String::class.java)
	}

	@PutMapping("/{id}")
	fun update(@PathVariable id: Long, @RequestBody body: String): ResponseEntity<String> = proxy {
		portfolioAdminClient.put()
			.uri("/api/portfolios/{id}", id)
			.contentType(MediaType.APPLICATION_JSON)
			.body(body)
			.retrieve()
			.toEntity(String::class.java)
	}

	@DeleteMapping("/{id}")
	fun delete(@PathVariable id: Long): ResponseEntity<String> = proxy {
		portfolioAdminClient.delete()
			.uri("/api/portfolios/{id}", id)
			.retrieve()
			.toEntity(String::class.java)
	}
}
