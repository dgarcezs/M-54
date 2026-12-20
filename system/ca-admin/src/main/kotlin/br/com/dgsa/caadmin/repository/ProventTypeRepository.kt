package br.com.dgsa.caadmin.repository

import br.com.dgsa.caadmin.domain.ProventType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ProventTypeRepository : JpaRepository<ProventType, Long> {
	fun findByCodeIgnoreCase(code: String): ProventType?
}
