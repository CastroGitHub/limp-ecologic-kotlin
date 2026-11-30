package com.lekotlin.frontend

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

private val mesesCadastro = listOf(
    "Janeiro", "Fevereiro", "Março", "Abril",
    "Maio", "Junho", "Julho", "Agosto",
    "Setembro", "Outubro", "Novembro", "Dezembro"
)

private val statusCliente = mapOf(
    "PENDENTE" to "Pendente",
    "AGENDADO" to "Agendado",
    "REALIZADO" to "Realizado"
)

@Composable
fun ClienteScreen(
    aoVoltar: () -> Unit,
    aoNovoCliente: () -> Unit = {},
    aoEditarCliente: (ClienteResponse) -> Unit = {},
    viewModel: ClienteViewModel = remember { ClienteViewModel() }
) {
    var busca by remember { mutableStateOf("") }
    var anoSelecionado by remember { mutableStateOf<String?>(null) }
    var mesSelecionado by remember { mutableStateOf<String?>(null) }
    var statusSelecionado by remember { mutableStateOf<String?>(null) }
    var clienteSelecionado by remember { mutableStateOf<ClienteResponse?>(null) }
    var clienteExcluir by remember { mutableStateOf<ClienteResponse?>(null) }
    val estadoLista = rememberLazyListState()

    LaunchedEffect(viewModel) {
        viewModel.listarClientes()
    }

    val clientes = viewModel.clientes
    val anoAtual = Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .year

    val anosDosClientes = clientes.mapNotNull { cliente ->
        cliente.dataCadastro.substringBefore("-").toIntOrNull()
    }

    val anos = ((anoAtual - 4..anoAtual).toList() + anosDosClientes)
        .distinct()
        .sortedDescending()
        .map { it.toString() }

    val clientesFiltrados = clientes.filter { cliente ->
        val partesData = cliente.dataCadastro.split("-")
        cliente.nome.contains(busca.trim(), ignoreCase = true) &&
                (anoSelecionado == null || partesData.getOrNull(0) == anoSelecionado) &&
                (mesSelecionado == null || partesData.getOrNull(1) == mesSelecionado) &&
                (statusSelecionado == null || cliente.status == statusSelecionado)
    }

    val clienteEmExibicao = clienteSelecionado

    if (clienteEmExibicao != null) {
        InformacoesClienteScreen(
            cliente = clienteEmExibicao,
            aoVoltar = { clienteSelecionado = null },
            aoEditar = {
                clienteSelecionado = null
                aoEditarCliente(clienteEmExibicao)
            },
            aoExcluir = { clienteExcluir = clienteEmExibicao },
            podeAlterar = !viewModel.carregando
        )
    } else {
        Column(Modifier.fillMaxSize().background(LimpEcologicColors.Branco)) {
            FaixaAzulClientes()

            BoxWithConstraints(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                val janelaLarga = maxWidth >= 760.dp

                LazyColumn(
                    state = estadoLista,
                    modifier = Modifier
                        .widthIn(max = 1040.dp)
                        .fillMaxWidth()
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(
                        horizontal = if (janelaLarga) 32.dp else 16.dp,
                        vertical = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Meus clientes",
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FiltroCliente(
                                    rotulo = "Ano",
                                    selecionado = anoSelecionado,
                                    opcoes = anos.map { it to it },
                                    aoSelecionar = { anoSelecionado = it },
                                    modifier = Modifier.weight(1f)
                                )

                                FiltroCliente(
                                    rotulo = "Mês",
                                    selecionado = mesSelecionado,
                                    opcoes = mesesCadastro.mapIndexed { indice, mes ->
                                        (indice + 1).toString().padStart(2, '0') to mes
                                    },
                                    aoSelecionar = { mesSelecionado = it },
                                    modifier = Modifier.weight(1f)
                                )

                                FiltroCliente(
                                    rotulo = "Status",
                                    selecionado = statusSelecionado,
                                    opcoes = statusCliente.toList(),
                                    aoSelecionar = { statusSelecionado = it },
                                    modifier = Modifier.weight(1.2f)
                                )
                            }

                            OutlinedTextField(
                                value = busca,
                                onValueChange = { busca = it },
                                label = { Text("Buscar cliente pelo nome") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                singleLine = true
                            )

                            if (viewModel.carregando) {
                                LinearProgressIndicator(Modifier.fillMaxWidth())
                            }

                            viewModel.erro?.let { erro ->
                                Text(erro, color = MaterialTheme.colorScheme.error)
                                TextButton(
                                    onClick = { viewModel.listarClientes() },
                                    enabled = !viewModel.carregando
                                ) {
                                    Text("Tentar novamente")
                                }
                            }

                            viewModel.mensagem?.let { mensagem ->
                                Text(mensagem, color = LimpEcologicColors.Azul)
                            }

                            if (
                                !viewModel.carregando &&
                                viewModel.erro == null &&
                                clientesFiltrados.isEmpty()
                            ) {
                                Text("Nenhum cliente encontrado.")
                            }
                        }
                    }

                    items(clientesFiltrados, key = { it.id }) { cliente ->
                        OutlinedCard(
                            onClick = { clienteSelecionado = cliente },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !viewModel.carregando,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, LimpEcologicColors.AzulClaro),
                            colors = CardDefaults.outlinedCardColors(
                                containerColor = LimpEcologicColors.Branco
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = cliente.nome,
                                        color = LimpEcologicColors.Azul,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Bairro: ${cliente.bairro}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }

                                Box(
                                    modifier = Modifier.size(24.dp)
                                        .background(LimpEcologicColors.AzulClaro, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("i", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Button(
                                onClick = aoNovoCliente,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LimpEcologicColors.Verde,
                                    contentColor = LimpEcologicColors.Branco
                                )
                            ) {
                                Text("+ Novo cliente")
                            }

                            Button(onClick = aoVoltar) {
                                Text("Voltar")
                            }
                        }
                    }
                }
            }

            FaixaAzulClientes()
        }
    }

    clienteExcluir?.let { cliente ->
        ConfirmacaoExcluirCliente(
            nomeCliente = cliente.nome,
            podeExcluir = !viewModel.carregando,
            aoCancelar = { clienteExcluir = null },
            aoConfirmar = {
                clienteExcluir = null
                clienteSelecionado = null
                viewModel.excluirCliente(cliente.id)
            }
        )
    }
}

@Composable
private fun ConfirmacaoExcluirCliente(
    nomeCliente: String,
    podeExcluir: Boolean,
    aoCancelar: () -> Unit,
    aoConfirmar: () -> Unit
) {
    val pergunta = buildAnnotatedString {
        append("Você deseja excluir o(a) cliente ")
        withStyle(SpanStyle(color = LimpEcologicColors.AzulClaro)) {
            append(nomeCliente)
        }
        append("?")
    }

    Dialog(onDismissRequest = aoCancelar) {
        Surface(
            modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = LimpEcologicColors.Branco,
            contentColor = LimpEcologicColors.Texto,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = pergunta,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.widthIn(max = 224.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = aoCancelar,
                        modifier = Modifier.weight(1f),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LimpEcologicColors.Azul,
                            contentColor = LimpEcologicColors.Branco
                        )
                    ) {
                        Text("Não")
                    }

                    Button(
                        onClick = aoConfirmar,
                        modifier = Modifier.weight(1f),
                        enabled = podeExcluir,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LimpEcologicColors.Verde,
                            contentColor = LimpEcologicColors.Branco
                        )
                    ) {
                        Text("Sim")
                    }
                }
            }
        }
    }
}

@Composable
private fun InformacoesClienteScreen(
    cliente: ClienteResponse,
    aoVoltar: () -> Unit,
    aoEditar: () -> Unit,
    aoExcluir: () -> Unit,
    podeAlterar: Boolean
) {
    val azulClaro = LimpEcologicColors.AzulClaro
    val status = statusCliente[cliente.status] ?: cliente.status
    val ano = cliente.dataCadastro.substringBefore("-")
        .takeIf { it.length == 4 && it.all(Char::isDigit) }
        ?: "—"

    Column(Modifier.fillMaxSize().background(LimpEcologicColors.Branco)) {
        FaixaAzulClientes()

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val janelaLarga = maxWidth >= 640.dp
            val larguraPainel = if (janelaLarga) 700.dp else 460.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.widthIn(max = larguraPainel).fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = LimpEcologicColors.Branco,
                    border = BorderStroke(1.dp, azulClaro)
                ) {
                    Column(
                        modifier = Modifier.padding(if (janelaLarga) 28.dp else 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Informações do cliente",
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        DadoCliente("Nome", cliente.nome)

                        LinhaDadosCliente(
                            ladoALado = janelaLarga,
                            primeiro = "Telefone" to cliente.telefone,
                            segundo = "E-mail" to cliente.email
                        )

                        LinhaDadosCliente(
                            ladoALado = janelaLarga,
                            primeiro = "Cidade" to cliente.cidade,
                            segundo = "Bairro" to cliente.bairro
                        )

                        DadoCliente("Endereço", cliente.endereco)

                        LinhaDadosCliente(
                            ladoALado = true,
                            primeiro = "Status" to status,
                            segundo = "Ano" to ano
                        )

                        DadoCliente("Cliente ativo", if (cliente.ativo) "Sim" else "Não")

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(
                                6.dp,
                                Alignment.CenterHorizontally
                            )
                        ) {
                            Button(
                                onClick = aoVoltar,
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LimpEcologicColors.Azul,
                                    contentColor = LimpEcologicColors.Branco
                                )
                            ) {
                                Text("Voltar")
                            }

                            Button(
                                onClick = aoEditar,
                                enabled = podeAlterar,
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = azulClaro,
                                    contentColor = LimpEcologicColors.Branco
                                )
                            ) {
                                Text("Editar")
                            }

                            Button(
                                onClick = aoExcluir,
                                enabled = podeAlterar,
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LimpEcologicColors.Cinza,
                                    contentColor = LimpEcologicColors.Texto
                                )
                            ) {
                                Text("Excluir")
                            }
                        }
                    }
                }
            }
        }

        FaixaAzulClientes()
    }
}

@Composable
private fun LinhaDadosCliente(
    ladoALado: Boolean,
    primeiro: Pair<String, String>,
    segundo: Pair<String, String>
) {
    if (ladoALado) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DadoCliente(primeiro.first, primeiro.second, Modifier.weight(1f))
            DadoCliente(segundo.first, segundo.second, Modifier.weight(1f))
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            DadoCliente(primeiro.first, primeiro.second)
            DadoCliente(segundo.first, segundo.second)
        }
    }
}

@Composable
private fun DadoCliente(
    rotulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(rotulo, style = MaterialTheme.typography.bodySmall)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = LimpEcologicColors.Branco,
            border = BorderStroke(1.dp, LimpEcologicColors.AzulClaro)
        ) {
            Text(
                text = valor.ifBlank { "—" },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun FaixaAzulClientes() {
    Spacer(
        Modifier
            .fillMaxWidth()
            .height(8.dp)
            .background(LimpEcologicColors.AzulClaro)
    )
}

@Composable
private fun FiltroCliente(
    rotulo: String,
    selecionado: String?,
    opcoes: List<Pair<String, String>>,
    aoSelecionar: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var aberto by remember { mutableStateOf(false) }
    val texto = opcoes.firstOrNull { it.first == selecionado }?.second ?: rotulo

    Box(modifier) {
        OutlinedButton(
            onClick = { aberto = true },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
            border = BorderStroke(1.dp, LimpEcologicColors.AzulClaro)
        ) {
            Text(texto, style = MaterialTheme.typography.labelMedium)
        }

        DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
            DropdownMenuItem(
                text = { Text("Qualquer ${rotulo.lowercase()}") },
                onClick = {
                    aoSelecionar(null)
                    aberto = false
                }
            )

            opcoes.forEach { (valor, nome) ->
                DropdownMenuItem(
                    text = { Text(nome) },
                    onClick = {
                        aoSelecionar(valor)
                        aberto = false
                    }
                )
            }
        }
    }
}