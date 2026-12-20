package br.com.dgsa.priceadmin.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.client.RestClient

@Configuration
@EnableConfigurationProperties(PriceAdminProperties::class)
class PriceAdminConfig(
	private val properties: PriceAdminProperties,
) {

	@Bean
	fun assetAdminClient(): RestClient =
		RestClient.builder()
			.baseUrl(properties.assetAdmin.baseUrl)
			.build()

	@Bean
	fun yahooFinanceClient(): RestClient =
		RestClient.builder()
			.baseUrl("https://query1.finance.yahoo.com")
			.defaultHeader("User-Agent", "Mozilla/5.0")
			.build()
}

@ConfigurationProperties(prefix = "portfolio.services")
class PriceAdminProperties {
	var assetAdmin: Service = Service()

	class Service {
		var baseUrl: String = ""
	}
}
