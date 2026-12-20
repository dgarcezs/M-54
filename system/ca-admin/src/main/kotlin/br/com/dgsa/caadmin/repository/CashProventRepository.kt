package br.com.dgsa.caadmin.repository

import br.com.dgsa.caadmin.domain.CashProvent
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface CashProventRepository : JpaRepository<CashProvent, Long> {
	fun findByPortfolioIdOrderByPaymentDateDesc(portfolioId: Long): List<CashProvent>
	fun findByPortfolioIdAndAssetIdOrderByPaymentDateDesc(portfolioId: Long, assetId: Long): List<CashProvent>
	fun findByPortfolioIdAndTypeOrderByPaymentDateDesc(portfolioId: Long, type: String): List<CashProvent>
	fun findByPortfolioIdAndAssetIdAndTypeOrderByPaymentDateDesc(portfolioId: Long, assetId: Long, type: String): List<CashProvent>
	fun findByPortfolioIdAndPaymentDateBetweenOrderByPaymentDateDesc(portfolioId: Long, from: LocalDate, to: LocalDate): List<CashProvent>
	fun findAllByOrderByPaymentDateDesc(): List<CashProvent>
}
