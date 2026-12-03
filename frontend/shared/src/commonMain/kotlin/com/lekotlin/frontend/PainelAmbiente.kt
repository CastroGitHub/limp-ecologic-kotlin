package com.lekotlin.frontend

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable

@Serializable
private data class LeituraAmbienteResponse(
    val temperatura: Double,
    val umidade: Double,
    val recebidaEm: String
)

@Composable
fun PainelAmbiente(modifier: Modifier = Modifier) {
    val token = SessaoUsuario.token
    var leitura by remember(token) { mutableStateOf<LeituraAmbienteResponse?>(null) }
    var carregando by remember(token) { mutableStateOf(true) }
    var erro by remember(token) { mutableStateOf<String?>(null) }

    LaunchedEffect(token) {
        if (token.isNullOrBlank()) {
            erro = "Entre na sua conta para consultar as leituras."
            carregando = false
            return@LaunchedEffect
        }

        while (true) {
            try {
                val resposta = ClienteHttp.client.get(
                    "${ApiClient.BASE_URL}/api/ambiente/ultima-leitura"
                )

                leitura = if (resposta.status == HttpStatusCode.NoContent) {
                    null
                } else {
                    resposta.body<LeituraAmbienteResponse>()
                }
                erro = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: ResponseException) {
                if (
                    e.response.status == HttpStatusCode.Unauthorized ||
                    e.response.status == HttpStatusCode.Forbidden
                ) {
                    leitura = null
                    erro = "Entre novamente para consultar as leituras."
                    carregando = false
                    return@LaunchedEffect
                }

                erro = "Não foi possível atualizar a leitura."
            } catch (e: Exception) {
                erro = "Não foi possível atualizar a leitura."
            }

            carregando = false
            delay(5_000)
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = LimpEcologicColors.Branco,
        contentColor = LimpEcologicColors.Texto,
        border = BorderStroke(1.dp, LimpEcologicColors.AzulClaro)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Ambiente de secagem",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            val medicao = leitura
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IndicadorAmbiente(
                    rotulo = "Temperatura",
                    valor = medicao?.let {
                        "${it.temperatura.toString().replace('.', ',')} °C"
                    } ?: "—",
                    modifier = Modifier.weight(1f)
                )

                IndicadorAmbiente(
                    rotulo = "Umidade",
                    valor = medicao?.let {
                        "${it.umidade.toString().replace('.', ',')} %"
                    } ?: "—",
                    modifier = Modifier.weight(1f)
                )
            }

            val mensagem = when {
                carregando -> "Consultando a última leitura…"
                erro != null && medicao != null ->
                    "Falha na atualização. Exibindo a última leitura disponível."
                erro != null -> erro
                medicao == null -> "Aguardando a primeira leitura"
                else -> null
            }

            mensagem?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (erro == null) {
                        LimpEcologicColors.Texto
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
        }
    }
}

@Composable
private fun IndicadorAmbiente(
    rotulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = LimpEcologicColors.Cinza,
        contentColor = LimpEcologicColors.Texto
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(rotulo, style = MaterialTheme.typography.bodySmall)
            Text(
                text = valor,
                color = LimpEcologicColors.Azul,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}