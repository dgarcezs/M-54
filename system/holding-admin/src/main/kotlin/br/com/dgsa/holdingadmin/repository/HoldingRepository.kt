package br.com.dgsa.holdingadmin.repository

import br.com.dgsa.holdingadmin.domain.Holding
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface HoldingRepository : JpaRepository<Holding, Long> {
	fun findByPortfolioIdOrderByAssetIdAscHoldingDateDesc(portfolioId: Long): List<Holding>
	fun findByPortfolioIdAndAssetIdOrderByHoldingDateDesc(portfolioId: Long, assetId: Long): List<Holding>
	fun findByPortfolioIdAndAssetIdAndHoldingDate(portfolioId: Long, assetId: Long, holdingDate: LocalDate): Holding?
	fun findAllByOrderByPortfolioIdAscAssetIdAscHoldingDateDesc(): List<Holding>
}
