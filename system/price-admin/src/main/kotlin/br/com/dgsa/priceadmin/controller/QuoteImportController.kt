package br.com.dgsa.priceadmin.controller

import br.com.dgsa.priceadmin.service.QuoteImportService
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/api/prices")
class QuoteImportController(
	private val quoteImportService: QuoteImportService,
) {

	@PostMapping("/import")
	fun importQuotes(
		@RequestParam(required = false)
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
		date: LocalDate?,
	): ResponseEntity<QuoteImportService.ImportResult> =
		ResponseEntity.ok(quoteImportService.importStockQuotes(date))
}
