package br.com.dgsa.assetadmin.repository

import br.com.dgsa.assetadmin.domain.AssetType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface AssetTypeRepository : JpaRepository<AssetType, Long> {
	fun findByCodeIgnoreCase(code: String): AssetType?
}
