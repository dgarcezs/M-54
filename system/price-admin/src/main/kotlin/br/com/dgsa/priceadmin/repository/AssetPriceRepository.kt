package br.com.dgsa.priceadmin.repository

import br.com.dgsa.priceadmin.domain.AssetPrice
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface AssetPriceRepository : JpaRepository<AssetPrice, Long> {
	fun findByAssetIdOrderByPriceDateDesc(assetId: Long): List<AssetPrice>
	fun findByAssetIdAndPriceDateBetweenOrderByPriceDateAsc(assetId: Long, from: LocalDate, to: LocalDate): List<AssetPrice>
	fun findByPriceDateBetweenOrderByPriceDateAscAssetIdAsc(from: LocalDate, to: LocalDate): List<AssetPrice>
	fun findByAssetIdAndPriceDate(assetId: Long, priceDate: LocalDate): AssetPrice?
	fun findAllByOrderByPriceDateDescAssetIdAsc(): List<AssetPrice>
}
