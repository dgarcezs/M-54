package br.com.dgsa.priceadmin.client

data class YahooChartResponse(
	val chart: Chart? = null,
)

data class Chart(
	val result: List<ChartResult>? = null,
)

data class ChartResult(
	val meta: Meta? = null,
	val timestamp: List<Long>? = null,
	val indicators: Indicators? = null,
)

data class Meta(
	val regularMarketPrice: Double? = null,
	val regularMarketTime: Long? = null,
	val currency: String? = null,
)

data class Indicators(
	val quote: List<Quote>? = null,
)

data class Quote(
	val close: List<Double?>? = null,
)
