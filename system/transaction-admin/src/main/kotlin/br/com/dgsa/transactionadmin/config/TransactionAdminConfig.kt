package br.com.dgsa.transactionadmin.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.client.RestClient

@Configuration
@EnableConfigurationProperties(TransactionAdminProperties::class)
class TransactionAdminConfig(
	private val properties: TransactionAdminProperties,
) {

	@Bean
	fun holdingAdminClient(): RestClient =
		RestClient.builder()
			.baseUrl(properties.holdingAdmin.baseUrl)
			.build()
}

@ConfigurationProperties(prefix = "portfolio.services")
class TransactionAdminProperties {
	var holdingAdmin: Service = Service()

	class Service {
		var baseUrl: String = ""
	}
}
