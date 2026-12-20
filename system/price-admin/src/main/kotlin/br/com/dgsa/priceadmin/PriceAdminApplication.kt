package br.com.dgsa.priceadmin

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class PriceAdminApplication

fun main(args: Array<String>) {
	runApplication<PriceAdminApplication>(*args)
}
