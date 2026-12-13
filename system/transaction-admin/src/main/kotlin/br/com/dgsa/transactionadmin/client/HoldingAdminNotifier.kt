package br.com.dgsa.transactionadmin.client

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class HoldingAdminNotifier(
	@Qualifier("holdingAdminClient") private val holdingAdminClient: RestClient,
) {
	private val log = LoggerFactory.getLogger(javaClass)

	fun notifyRecalculate() {
		try {
			holdingAdminClient.post()
				.uri("/api/holdings/recalculate")
				.retrieve()
				.toBodilessEntity()
		} catch (ex: Exception) {
			log.warn("Failed to notify holding-admin to recalculate: {}", ex.message)
		}
	}
}
