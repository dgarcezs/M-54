package br.com.dgsa.priceadmin.service

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class QuoteImportScheduler(
	private val quoteImportService: QuoteImportService,
) {
	private val log = LoggerFactory.getLogger(javaClass)

	@Scheduled(cron = "\${price.import.cron:0 30 21 * * *}", zone = "America/Sao_Paulo")
	fun runDailyImport() {
		log.info("Scheduled quote import starting")
		val result = quoteImportService.importStockQuotes()
		log.info("Scheduled quote import finished: {} imported, {} skipped", result.imported, result.skipped)
	}
}
