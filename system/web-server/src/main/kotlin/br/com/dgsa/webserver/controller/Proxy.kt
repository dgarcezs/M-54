package br.com.dgsa.webserver.controller

import org.springframework.http.HttpStatusCode
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.client.RestClientResponseException

internal fun proxy(block: () -> ResponseEntity<String>): ResponseEntity<String> =
	try {
		block()
	} catch (ex: RestClientResponseException) {
		ResponseEntity
			.status(ex.statusCode)
			.contentType(MediaType.APPLICATION_JSON)
			.body(ex.responseBodyAsString)
	} catch (ex: Exception) {
		ResponseEntity
			.status(HttpStatusCode.valueOf(502))
			.contentType(MediaType.APPLICATION_JSON)
			.body("""{"error":"upstream service unavailable"}""")
	}
