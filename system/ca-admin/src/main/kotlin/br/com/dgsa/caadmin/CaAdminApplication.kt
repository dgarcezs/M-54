package br.com.dgsa.caadmin

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class CaAdminApplication

fun main(args: Array<String>) {
	runApplication<CaAdminApplication>(*args)
}
