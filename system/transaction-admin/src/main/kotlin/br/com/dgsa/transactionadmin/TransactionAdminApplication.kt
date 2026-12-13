package br.com.dgsa.transactionadmin

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class TransactionAdminApplication

fun main(args: Array<String>) {
	runApplication<TransactionAdminApplication>(*args)
}
