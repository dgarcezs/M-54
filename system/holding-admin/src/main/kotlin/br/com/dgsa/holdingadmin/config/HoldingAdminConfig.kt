package br.com.dgsa.holdingadmin.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.client.RestClient

@Configuration
@EnableConfigurationProperties(HoldingAdminProperties::class)
class HoldingAdminConfig(
	private val properties: HoldingAdminProperties,
) {

	@Bean
	fun transactionAdminClient(): RestClient =
		RestClient.builder()
			.baseUrl(properties.transactionAdmin.baseUrl)
			.build()

	@Bean
	fun priceAdminClient(): RestClient =
		RestClient.builder()
			.baseUrl(properties.priceAdmin.baseUrl)
			.build()

	@Bean
	fun portfolioAdminClient(): RestClient =
		RestClient.builder()
			.baseUrl(properties.portfolioAdmin.baseUrl)
			.build()
}

@ConfigurationProperties(prefix = "portfolio.services")
class HoldingAdminProperties {
	var transactionAdmin: Service = Service()
	var priceAdmin: Service = Service()
	var portfolioAdmin: Service = Service()

	class Service {
		var baseUrl: String = ""
	}
}
