package br.com.dgsa.holdingadmin.repository

import br.com.dgsa.holdingadmin.domain.Holding
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface HoldingRepository : JpaRepository<Holding, Long> {
	fun findByAssetId(assetId: Long): Holding?
}
