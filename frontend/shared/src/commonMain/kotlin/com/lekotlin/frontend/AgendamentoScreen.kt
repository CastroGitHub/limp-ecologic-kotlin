package com.lekotlin.frontend

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

private val mesesAgenda = listOf(
    "Janeiro", "Fevereiro", "Março", "Abril",
    "Maio", "Junho", "Julho", "Agosto",
    "Setembro", "Outubro", "Novembro", "Dezembro"
)

private val diasSemanaAgenda = listOf("D", "S", "T", "Q", "Q", "S", "S")

@Composable
fun AgendamentoScreen(
    aoVoltar: () -> Unit,
    aoNovoAgendamento: () -> Unit = {},
    aoEditarAgendamento: (AgendamentoResponse) -> Unit = {},
    viewModel: AgendamentoViewModel = remember { AgendamentoViewModel() }
) {
    val hoje = remember {
        Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date
    }

    var ano by rememberSaveable { mutableStateOf(hoje.year) }
    var mes by rememberSaveable { mutableStateOf(hoje.monthNumber) }
    var dataSelecionada by rememberSaveable { mutableStateOf<String?>(null) }
    var dataDaOperacao by rememberSaveable { mutableStateOf<String?>(null) }
    var ocultarConfirmacao by rememberSaveable { mutableStateOf(false) }
    var eventoParaExcluir by remember { mutableStateOf<AgendamentoResponse?>(null) }

    val statusAntesDeConcluir = remember(viewModel) { mutableMapOf<Long, String>() }
    val diaAberto = dataSelecionada?.let { LocalDate.parse(it) }
    val mensagemSucesso = viewModel.mensagem

    LaunchedEffect(viewModel) {
        viewModel.listarAgendamentos()
    }

    LaunchedEffect(mensagemSucesso) {
        if (mensagemSucesso != null) {
            delay(3_000L)
            ocultarConfirmacao = true
        }
    }

    fun prepararOperacao() {
        viewModel.limparMensagens()
        dataDaOperacao = dataSelecionada
        ocultarConfirmacao = false
    }

    Column(Modifier.fillMaxSize().background(LimpEcologicColors.Branco)) {
        FaixaAgenda()

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (diaAberto == null) {
                    Text(
                        text = "Calendário LimpApp!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    SeletorMesAgenda(
                        ano = ano,
                        mes = mes,
                        aoSelecionarMes = {
                            ocultarConfirmacao = true
                            mes = it
                        },
                        aoAnterior = {
                            ocultarConfirmacao = true
                            if (mes == 1) {
                                mes = 12
                                ano--
                            } else {
                                mes--
                            }
                        },
                        aoProximo = {
                            ocultarConfirmacao = true
                            if (mes == 12) {
                                mes = 1
                                ano++
                            } else {
                                mes++
                            }
                        }
                    )

                    CalendarioMensalAgenda(
                        ano = ano,
                        mes = mes,
                        hoje = hoje,
                        aoSelecionarDia = { dia ->
                            ocultarConfirmacao = true
                            dataSelecionada = dia.toString()
                        }
                    )
                } else {
                    val titulo = buildAnnotatedString {
                        append("Agendamentos do dia ")
                        withStyle(SpanStyle(color = LimpEcologicColors.Azul)) {
                            append(diaAberto.dayOfMonth.toString().padStart(2, '0'))
                        }
                        append(":")
                    }

                    Text(
                        text = titulo,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "${mesesAgenda[diaAberto.monthNumber - 1]} de ${diaAberto.year}",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    val eventosDoDia = viewModel.agendamentos
                        .filter { it.data == dataSelecionada }
                        .sortedBy { it.hora }

                    if (eventosDoDia.isEmpty() && !viewModel.carregando && viewModel.erro == null) {
                        Text("Nenhum agendamento para este dia.")
                    }

                    eventosDoDia.forEach { evento ->
                        CardEventoDoDia(
                            evento = evento,
                            podeAlterar = !viewModel.carregando,
                            aoConcluir = {
                                prepararOperacao()
                                statusAntesDeConcluir[evento.id] = evento.status
                                viewModel.atualizarAgendamento(
                                    evento.id,
                                    evento.comStatus("REALIZADO")
                                )
                            },
                            aoDesfazer = {
                                prepararOperacao()
                                val statusAnterior = statusAntesDeConcluir[evento.id] ?: "AGENDADO"
                                viewModel.atualizarAgendamento(
                                    evento.id,
                                    evento.comStatus(statusAnterior)
                                )
                            },
                            aoEditar = {
                                prepararOperacao()
                                aoEditarAgendamento(evento)
                            },
                            aoExcluir = { eventoParaExcluir = evento }
                        )
                    }
                }

                if (viewModel.carregando) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }

                viewModel.erro?.let { erro ->
                    Text(erro, color = MaterialTheme.colorScheme.error)

                    TextButton(
                        onClick = { viewModel.listarAgendamentos() },
                        enabled = !viewModel.carregando
                    ) {
                        Text("Tentar novamente")
                    }
                }

                if (
                    mensagemSucesso != null &&
                    !ocultarConfirmacao &&
                    dataDaOperacao == dataSelecionada
                ) {
                    Text(mensagemSucesso, color = LimpEcologicColors.Azul)
                }

                if (diaAberto == null) {
                    Button(
                        onClick = {
                            prepararOperacao()
                            aoNovoAgendamento()
                        },
                        enabled = !viewModel.carregando,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LimpEcologicColors.Verde,
                            contentColor = LimpEcologicColors.Branco
                        )
                    ) {
                        Text("+ Criar evento")
                    }
                }

                Button(
                    onClick = {
                        ocultarConfirmacao = true
                        if (diaAberto == null) {
                            if (!viewModel.carregando) {
                                viewModel.limparMensagens()
                            }
                            aoVoltar()
                        } else {
                            dataSelecionada = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimpEcologicColors.Azul,
                        contentColor = LimpEcologicColors.Branco
                    )
                ) {
                    Text("Voltar")
                }
            }
        }

        FaixaAgenda()
    }

    eventoParaExcluir?.let { evento ->
        AlertDialog(
            onDismissRequest = { eventoParaExcluir = null },
            title = { Text("Excluir agendamento") },
            text = { Text("Você deseja excluir o agendamento de ${evento.nomeCliente}?") },
            dismissButton = {
                TextButton(onClick = { eventoParaExcluir = null }) {
                    Text("Não")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        eventoParaExcluir = null
                        prepararOperacao()
                        viewModel.excluirAgendamento(evento.id)
                    },
                    enabled = !viewModel.carregando
                ) {
                    Text("Sim")
                }
            }
        )
    }
}

private fun AgendamentoResponse.comStatus(novoStatus: String): AgendamentoRequest {
    return AgendamentoRequest(
        nomeCliente = nomeCliente,
        endereco = endereco,
        data = data,
        hora = hora,
        status = novoStatus,
        descricao = descricao,
        valor = valor
    )
}

@Composable
private fun SeletorMesAgenda(
    ano: Int,
    mes: Int,
    aoSelecionarMes: (Int) -> Unit,
    aoAnterior: () -> Unit,
    aoProximo: () -> Unit
) {
    var menuAberto by remember { mutableStateOf(false) }
    val borda = BorderStroke(1.dp, LimpEcologicColors.AzulClaro)

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = aoAnterior,
            contentPadding = PaddingValues(horizontal = 12.dp),
            border = borda
        ) {
            Text("‹", style = MaterialTheme.typography.titleMedium)
        }

        Box {
            OutlinedButton(
                onClick = { menuAberto = true },
                contentPadding = PaddingValues(horizontal = 12.dp),
                border = borda
            ) {
                Text("${mesesAgenda[mes - 1]} de $ano ▾")
            }

            DropdownMenu(
                expanded = menuAberto,
                onDismissRequest = { menuAberto = false }
            ) {
                mesesAgenda.forEachIndexed { indice, nome ->
                    DropdownMenuItem(
                        text = { Text(nome) },
                        onClick = {
                            aoSelecionarMes(indice + 1)
                            menuAberto = false
                        }
                    )
                }
            }
        }

        OutlinedButton(
            onClick = aoProximo,
            contentPadding = PaddingValues(horizontal = 12.dp),
            border = borda
        ) {
            Text("›", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun CalendarioMensalAgenda(
    ano: Int,
    mes: Int,
    hoje: LocalDate,
    aoSelecionarDia: (LocalDate) -> Unit
) {
    val primeiroDia = LocalDate(ano, mes, 1)
    val primeiroDiaMesSeguinte = if (mes == 12) {
        LocalDate(ano + 1, 1, 1)
    } else {
        LocalDate(ano, mes + 1, 1)
    }

    val quantidadeDias = (
            primeiroDiaMesSeguinte.toEpochDays() - primeiroDia.toEpochDays()
            ).toInt()
    val espacosIniciais = (primeiroDia.dayOfWeek.ordinal + 1) % 7
    val quantidadeSemanas = (espacosIniciais + quantidadeDias + 6) / 7

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = LimpEcologicColors.Branco,
        border = BorderStroke(1.dp, LimpEcologicColors.AzulClaro)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(Modifier.fillMaxWidth()) {
                diasSemanaAgenda.forEach { diaSemana ->
                    Text(
                        text = diaSemana,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            repeat(quantidadeSemanas) { semana ->
                Row(Modifier.fillMaxWidth()) {
                    repeat(7) { coluna ->
                        val dia = semana * 7 + coluna - espacosIniciais + 1

                        Box(
                            modifier = Modifier.weight(1f).padding(3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val formatoDia = Modifier
                                .widthIn(max = 44.dp)
                                .fillMaxWidth()
                                .aspectRatio(1f)

                            if (dia in 1..quantidadeDias) {
                                val data = LocalDate(ano, mes, dia)
                                val cor = if (data == hoje) {
                                    LimpEcologicColors.Verde
                                } else {
                                    LimpEcologicColors.AzulClaro
                                }

                                Surface(
                                    onClick = { aoSelecionarDia(data) },
                                    modifier = formatoDia,
                                    shape = CircleShape,
                                    color = cor,
                                    contentColor = LimpEcologicColors.Branco
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = dia.toString(),
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            } else {
                                Spacer(formatoDia.background(LimpEcologicColors.Cinza, CircleShape))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardEventoDoDia(
    evento: AgendamentoResponse,
    podeAlterar: Boolean,
    aoConcluir: () -> Unit,
    aoDesfazer: () -> Unit,
    aoEditar: () -> Unit,
    aoExcluir: () -> Unit
) {
    val concluido = evento.status == "REALIZADO"
    val corFundo = if (concluido) LimpEcologicColors.Azul else LimpEcologicColors.Branco
    val corTexto = if (concluido) LimpEcologicColors.Branco else LimpEcologicColors.Texto
    val corNome = if (concluido) LimpEcologicColors.Branco else LimpEcologicColors.Azul

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, LimpEcologicColors.AzulClaro),
        colors = CardDefaults.outlinedCardColors(
            containerColor = corFundo,
            contentColor = corTexto
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = evento.nomeCliente,
                    color = corNome,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = evento.hora.take(5),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = evento.descricao,
                    style = MaterialTheme.typography.bodyMedium
                )

                if (concluido) {
                    Text("Concluído", style = MaterialTheme.typography.labelMedium)
                }
            }

            Column(
                modifier = Modifier.width(88.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (concluido) {
                    BotaoAcaoEvento(
                        texto = "Desfazer",
                        corFundo = LimpEcologicColors.Branco,
                        corTexto = LimpEcologicColors.Azul,
                        habilitado = podeAlterar,
                        aoClicar = aoDesfazer
                    )
                } else {
                    BotaoAcaoEvento(
                        texto = "Concluir",
                        corFundo = LimpEcologicColors.Verde,
                        corTexto = LimpEcologicColors.Texto,
                        habilitado = podeAlterar,
                        aoClicar = aoConcluir
                    )

                    BotaoAcaoEvento(
                        texto = "Editar",
                        corFundo = LimpEcologicColors.AzulClaro,
                        corTexto = LimpEcologicColors.Branco,
                        habilitado = podeAlterar,
                        aoClicar = aoEditar
                    )
                }

                BotaoAcaoEvento(
                    texto = "Excluir",
                    corFundo = LimpEcologicColors.Cinza,
                    corTexto = LimpEcologicColors.Texto,
                    habilitado = podeAlterar,
                    aoClicar = aoExcluir
                )
            }
        }
    }
}

@Composable
private fun BotaoAcaoEvento(
    texto: String,
    corFundo: Color,
    corTexto: Color,
    habilitado: Boolean,
    aoClicar: () -> Unit
) {
    Button(
        onClick = aoClicar,
        modifier = Modifier.fillMaxWidth(),
        enabled = habilitado,
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = corFundo,
            contentColor = corTexto
        )
    ) {
        Text(texto, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun FaixaAgenda() {
    Spacer(
        Modifier
            .fillMaxWidth()
            .height(8.dp)
            .background(LimpEcologicColors.AzulClaro)
    )
}