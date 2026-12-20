package br.com.dgsa.webserver.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.client.RestClient
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
@EnableConfigurationProperties(WebServerProperties::class)
class WebServerConfig(
	private val properties: WebServerProperties,
) {

	@Bean
	fun assetAdminClient(): RestClient =
		RestClient.builder()
			.baseUrl(properties.assetAdmin.baseUrl)
			.build()

	@Bean
	fun transactionAdminClient(): RestClient =
		RestClient.builder()
			.baseUrl(properties.transactionAdmin.baseUrl)
			.build()

	@Bean
	fun holdingAdminClient(): RestClient =
		RestClient.builder()
			.baseUrl(properties.holdingAdmin.baseUrl)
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

	@Bean
	fun caAdminClient(): RestClient =
		RestClient.builder()
			.baseUrl(properties.caAdmin.baseUrl)
			.build()

	@Configuration
	class CorsConfig : WebMvcConfigurer {
		override fun addCorsMappings(registry: CorsRegistry) {
			registry.addMapping("/api/**")
				.allowedOrigins("http://localhost:4200")
				.allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
				.allowedHeaders("*")
		}
	}
}

@ConfigurationProperties(prefix = "portfolio.services")
class WebServerProperties {
	var assetAdmin: Service = Service()
	var transactionAdmin: Service = Service()
	var holdingAdmin: Service = Service()
	var priceAdmin: Service = Service()
	var portfolioAdmin: Service = Service()
	var caAdmin: Service = Service()

	class Service {
		var baseUrl: String = ""
	}
}
