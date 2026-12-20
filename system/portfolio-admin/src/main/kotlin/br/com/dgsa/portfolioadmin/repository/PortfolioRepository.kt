package br.com.dgsa.portfolioadmin.repository

import br.com.dgsa.portfolioadmin.domain.Portfolio
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface PortfolioRepository : JpaRepository<Portfolio, Long>
