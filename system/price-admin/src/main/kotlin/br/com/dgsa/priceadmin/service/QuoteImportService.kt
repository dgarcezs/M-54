package br.com.dgsa.priceadmin.service

import br.com.dgsa.priceadmin.client.AssetDto
import br.com.dgsa.priceadmin.client.YahooChartResponse
import br.com.dgsa.priceadmin.domain.AssetPrice
import br.com.dgsa.priceadmin.repository.AssetPriceRepository
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.client.RestClient
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Service
class QuoteImportService(
	private val priceRepository: AssetPriceRepository,
	@Qualifier("assetAdminClient") private val assetAdminClient: RestClient,
	@Qualifier("yahooFinanceClient") private val yahooFinanceClient: RestClient,
) {
	private val log = LoggerFactory.getLogger(javaClass)
	private val marketZone = ZoneId.of("America/Sao_Paulo")

	data class ImportResult(
		val imported: Int,
		val skipped: Int,
		val errors: List<String>,
	)

	@Transactional
	fun importStockQuotes(date: LocalDate? = null): ImportResult {
		val assets = fetchStockAssets()
		var imported = 0
		var skipped = 0
		val errors = mutableListOf<String>()

		assets.forEach { asset ->
			try {
				val quote = fetchQuote(asset.ticker, date)
				if (quote == null) {
					skipped++
					errors += "${asset.ticker}: cotação não encontrada" +
						(if (date != null) " em $date" else "")
					return@forEach
				}
				upsert(asset.id ?: 0, quote.first, quote.second)
				imported++
			} catch (ex: Exception) {
				skipped++
				errors += "${asset.ticker}: ${ex.message}"
			}
		}

		log.info("Quote import finished (date={}): {} imported, {} skipped", date, imported, skipped)
		return ImportResult(imported, skipped, errors)
	}

	private fun fetchStockAssets(): List<AssetDto> {
		val array = assetAdminClient.get()
			.uri("/api/assets?type=STOCK")
			.retrieve()
			.body(Array<AssetDto>::class.java)
		return array?.toList() ?: emptyList()
	}

	private fun fetchQuote(ticker: String, date: LocalDate?): Pair<LocalDate, BigDecimal>? {
		val symbol = "${ticker.uppercase()}.SA"
		val result = if (date == null) {
			fetchLatest(symbol)
		} else {
			fetchHistorical(symbol, date)
		} ?: return null
		return result
	}

	private fun fetchLatest(symbol: String): Pair<LocalDate, BigDecimal>? {
		val response = yahooFinanceClient.get()
			.uri("/v8/finance/chart/{symbol}?interval=1d&range=1d", symbol)
			.retrieve()
			.body(YahooChartResponse::class.java)
		val meta = response?.chart?.result?.firstOrNull()?.meta ?: return null
		val price = meta.regularMarketPrice ?: return null
		val epochSeconds = meta.regularMarketTime ?: return null
		val priceDate = Instant.ofEpochSecond(epochSeconds).atZone(marketZone).toLocalDate()
		return priceDate to BigDecimal.valueOf(price)
	}

	private fun fetchHistorical(symbol: String, date: LocalDate): Pair<LocalDate, BigDecimal>? {
		val start = date.minusDays(7).atStartOfDay(marketZone).toEpochSecond()
		val end = date.plusDays(1).atStartOfDay(marketZone).toEpochSecond()
		val response = yahooFinanceClient.get()
			.uri("/v8/finance/chart/{symbol}?interval=1d&period1={start}&period2={end}", symbol, start, end)
			.retrieve()
			.body(YahooChartResponse::class.java)
		val chartResult = response?.chart?.result?.firstOrNull() ?: return null
		val timestamps = chartResult.timestamp ?: return null
		val closes = chartResult.indicators?.quote?.firstOrNull()?.close ?: return null

		timestamps.indices.forEach { i ->
			val day = Instant.ofEpochSecond(timestamps[i]).atZone(marketZone).toLocalDate()
			val close = closes.getOrNull(i) ?: return@forEach
			if (day == date) return day to BigDecimal.valueOf(close)
		}
		return null
	}

	private fun upsert(assetId: Long, priceDate: LocalDate, unitPrice: BigDecimal) {
		val rounded = unitPrice.setScale(2, RoundingMode.HALF_UP)
		val existing = priceRepository.findByAssetIdAndPriceDate(assetId, priceDate)
		if (existing != null) {
			existing.unitPrice = rounded
			priceRepository.save(existing)
		} else {
			priceRepository.save(
				AssetPrice(assetId = assetId, priceDate = priceDate, unitPrice = rounded)
			)
		}
	}
}
