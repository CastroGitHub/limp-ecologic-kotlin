package com.lekotlin.backend.controller

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.time.Instant
import java.util.concurrent.atomic.AtomicReference

@RestController
@RequestMapping("/api/ambiente")
class AmbienteController {

    private val ultimaLeitura = AtomicReference<LeituraAmbiente?>()

    @PostMapping("/leituras")
    fun registrar(
        @RequestBody dados: NovaLeituraAmbiente
    ): ResponseEntity<LeituraAmbiente> {
        val temperatura = dados.temperatura
        val umidade = dados.umidade

        if (temperatura == null || !temperatura.isFinite()) {
            throw ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Informe uma temperatura válida."
            )
        }

        if (umidade == null || !umidade.isFinite() || umidade !in 0.0..100.0) {
            throw ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Informe uma umidade entre 0 e 100."
            )
        }

        val leitura = LeituraAmbiente(
            temperatura = temperatura,
            umidade = umidade,
            recebidaEm = Instant.now().toString()
        )

        ultimaLeitura.set(leitura)
        return ResponseEntity.status(HttpStatus.CREATED).body(leitura)
    }

    @GetMapping("/ultima-leitura")
    fun consultarUltima(): ResponseEntity<LeituraAmbiente> {
        val leitura = ultimaLeitura.get()
            ?: return ResponseEntity.noContent().build()

        return ResponseEntity.ok(leitura)
    }
}

data class NovaLeituraAmbiente(
    val temperatura: Double? = null,
    val umidade: Double? = null
)

data class LeituraAmbiente(
    val temperatura: Double,
    val umidade: Double,
    val recebidaEm: String
)