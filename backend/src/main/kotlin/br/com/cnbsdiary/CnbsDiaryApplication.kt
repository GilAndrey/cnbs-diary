package br.com.cnbsdiary

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class CnbsDiaryApplication

fun main(args: Array<String>) {
    runApplication<CnbsDiaryApplication>(*args)
}
