package br.com.dgsa.assetadmin.repository

import br.com.dgsa.assetadmin.domain.Asset
import br.com.dgsa.assetadmin.domain.AssetType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface AssetRepository : JpaRepository<Asset, Long> {
	fun findByTickerIgnoreCase(ticker: String): Asset?
	fun findByType(type: AssetType): List<Asset>
}
