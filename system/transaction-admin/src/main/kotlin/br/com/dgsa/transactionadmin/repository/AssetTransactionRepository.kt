package br.com.dgsa.transactionadmin.repository

import br.com.dgsa.transactionadmin.domain.AssetTransaction
import br.com.dgsa.transactionadmin.domain.TransactionType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface AssetTransactionRepository : JpaRepository<AssetTransaction, Long> {
	fun findByAssetIdOrderByTradeDateDesc(assetId: Long): List<AssetTransaction>
	fun findByAssetIdAndTypeOrderByTradeDateDesc(assetId: Long, type: TransactionType): List<AssetTransaction>
	fun findByPortfolioIdOrderByTradeDateDesc(portfolioId: Long): List<AssetTransaction>
	fun findByPortfolioIdAndAssetIdOrderByTradeDateDesc(portfolioId: Long, assetId: Long): List<AssetTransaction>
	fun findByPortfolioIdAndTypeOrderByTradeDateDesc(portfolioId: Long, type: TransactionType): List<AssetTransaction>
	fun findByPortfolioIdAndAssetIdAndTypeOrderByTradeDateDesc(portfolioId: Long, assetId: Long, type: TransactionType): List<AssetTransaction>
	fun findAllByOrderByTradeDateDesc(): List<AssetTransaction>
}
