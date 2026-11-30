package com.lekotlin.frontend

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate

private val opcoesStatusFormularioAgenda = linkedMapOf(
    "PENDENTE" to "Pendente",
    "AGENDADO" to "Agendado",
    "REALIZADO" to "Realizado"
)

private val formatoHorarioAgenda = Regex("""([01][0-9]|2[0-3]):[0-5][0-9]""")
private val mascaraDataAgenda = MascaraNumericaAgenda('/', 2, 4)
private val mascaraHoraAgenda = MascaraNumericaAgenda(':', 2)

@Composable
fun FormularioAgendamentoScreen(
    agendamento: AgendamentoResponse? = null,
    aoVoltar: () -> Unit,
    aoSalvar: () -> Unit,
    viewModel: AgendamentoViewModel = remember { AgendamentoViewModel() }
) {
    var nomeCliente by remember(agendamento) {
        mutableStateOf(agendamento?.nomeCliente.orEmpty())
    }
    var endereco by remember(agendamento) {
        mutableStateOf(agendamento?.endereco.orEmpty())
    }
    var data by remember(agendamento) {
        mutableStateOf(
            agendamento?.data?.split('-')?.reversed()?.joinToString("").orEmpty()
        )
    }

    val horarioOriginal = agendamento?.hora.orEmpty()
    val horaOriginalEmDigitos = horarioOriginal.take(5).filter { it in '0'..'9' }

    var hora by remember(agendamento) {
        mutableStateOf(horaOriginalEmDigitos)
    }
    var status by remember(agendamento) {
        mutableStateOf(agendamento?.status ?: "PENDENTE")
    }
    var descricao by remember(agendamento) {
        mutableStateOf(agendamento?.descricao.orEmpty())
    }
    var valor by remember(agendamento) {
        mutableStateOf(agendamento?.valor?.toString()?.replace('.', ',').orEmpty())
    }
    var erroFormulario by remember(agendamento) {
        mutableStateOf<String?>(null)
    }
    var solicitouSalvar by remember(agendamento) {
        mutableStateOf(false)
    }

    LaunchedEffect(solicitouSalvar, viewModel.mensagem, viewModel.carregando) {
        if (solicitouSalvar && !viewModel.carregando && viewModel.mensagem != null) {
            aoSalvar()
        }
    }

    val editando = agendamento != null
    val habilitado = !viewModel.carregando
    val azulClaro = LimpEcologicColors.AzulClaro

    Column(Modifier.fillMaxSize().background(LimpEcologicColors.Branco)) {
        Spacer(Modifier.fillMaxWidth().height(8.dp).background(azulClaro))

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val janelaLarga = maxWidth >= 640.dp
            val larguraPainel = if (janelaLarga) 640.dp else 460.dp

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
                            text = if (editando) "Editar agendamento" else "Criando um novo evento",
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        CampoFormularioAgenda(
                            rotulo = "Nome do cliente",
                            valor = nomeCliente,
                            aoAlterar = { nomeCliente = it },
                            exemplo = "Ex: Dona Maria",
                            habilitado = habilitado
                        )

                        CamposDataHoraAgenda(
                            ladoALado = janelaLarga,
                            data = data,
                            hora = hora,
                            aoAlterarData = { data = it },
                            aoAlterarHora = { hora = it },
                            habilitado = habilitado
                        )

                        CampoFormularioAgenda(
                            rotulo = "Descrição",
                            valor = descricao,
                            aoAlterar = { descricao = it },
                            exemplo = "Ex: Higienização de sofá",
                            habilitado = habilitado,
                            linhas = 3
                        )

                        CampoFormularioAgenda(
                            rotulo = "Endereço",
                            valor = endereco,
                            aoAlterar = { endereco = it },
                            exemplo = "Ex: Rua das Flores, 568",
                            habilitado = habilitado
                        )

                        CampoFormularioAgenda(
                            rotulo = "Valor (R$)",
                            valor = valor,
                            aoAlterar = { valor = it },
                            exemplo = "Ex: 150,00",
                            habilitado = habilitado,
                            teclado = KeyboardType.Decimal
                        )

                        SeletorStatusFormularioAgenda(
                            status = status,
                            aoAlterar = { status = it },
                            habilitado = habilitado
                        )

                        (erroFormulario ?: viewModel.erro)?.let { erro ->
                            Text(erro, color = MaterialTheme.colorScheme.error)
                        }

                        if (viewModel.carregando) {
                            LinearProgressIndicator(Modifier.fillMaxWidth())
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(
                                12.dp,
                                Alignment.CenterHorizontally
                            )
                        ) {
                            Button(
                                onClick = aoVoltar,
                                enabled = habilitado,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LimpEcologicColors.Azul,
                                    contentColor = LimpEcologicColors.Branco
                                )
                            ) {
                                Text("Voltar")
                            }

                            Button(
                                onClick = {
                                    val nomeLimpo = nomeCliente.trim()
                                    val enderecoLimpo = endereco.trim()
                                    val descricaoLimpa = descricao.trim()
                                    val dataConvertida = converterDataAgenda(data)
                                    val horaFormatada = "${hora.take(2)}:${hora.drop(2)}"
                                    val valorConvertido = valor.trim()
                                        .replace(',', '.')
                                        .toDoubleOrNull()

                                    val erro = when {
                                        nomeLimpo.isEmpty() -> "Informe o nome do cliente."
                                        nomeLimpo.length > 100 ->
                                            "O nome deve ter até 100 caracteres."
                                        dataConvertida == null ->
                                            "Informe uma data válida no formato DD/MM/AAAA."
                                        !formatoHorarioAgenda.matches(horaFormatada) ->
                                            "Informe um horário válido no formato HH:mm."
                                        descricaoLimpa.isEmpty() -> "Informe a descrição."
                                        descricaoLimpa.length > 500 ->
                                            "A descrição deve ter até 500 caracteres."
                                        enderecoLimpo.isEmpty() -> "Informe o endereço."
                                        enderecoLimpo.length > 200 ->
                                            "O endereço deve ter até 200 caracteres."
                                        valorConvertido == null ||
                                                !valorConvertido.isFinite() ||
                                                valorConvertido < 0 ->
                                            "Informe um valor igual ou maior que zero."
                                        status !in opcoesStatusFormularioAgenda ->
                                            "Selecione um status válido."
                                        else -> null
                                    }

                                    viewModel.limparMensagens()
                                    erroFormulario = erro

                                    if (erro == null && dataConvertida != null && valorConvertido != null) {
                                        val dados = AgendamentoRequest(
                                            nomeCliente = nomeLimpo,
                                            endereco = enderecoLimpo,
                                            data = dataConvertida.toString(),
                                            hora = if (hora == horaOriginalEmDigitos) {
                                                horarioOriginal
                                            } else {
                                                horaFormatada
                                            },
                                            status = status,
                                            descricao = descricaoLimpa,
                                            valor = valorConvertido
                                        )

                                        solicitouSalvar = true

                                        if (agendamento == null) {
                                            viewModel.cadastrarAgendamento(dados)
                                        } else {
                                            viewModel.atualizarAgendamento(agendamento.id, dados)
                                        }
                                    }
                                },
                                enabled = habilitado,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LimpEcologicColors.Verde,
                                    contentColor = LimpEcologicColors.Branco
                                )
                            ) {
                                Text(if (editando) "Finalizar" else "Criar")
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.fillMaxWidth().height(8.dp).background(azulClaro))
    }
}

private fun converterDataAgenda(digitos: String): LocalDate? {
    if (digitos.length != 8) return null

    val dia = digitos.take(2)
    val mes = digitos.substring(2, 4)
    val ano = digitos.takeLast(4)

    if (ano == "0000") return null

    return runCatching { LocalDate.parse("$ano-$mes-$dia") }.getOrNull()
}

@Composable
private fun CamposDataHoraAgenda(
    ladoALado: Boolean,
    data: String,
    hora: String,
    aoAlterarData: (String) -> Unit,
    aoAlterarHora: (String) -> Unit,
    habilitado: Boolean
) {
    val campoData: @Composable (Modifier) -> Unit = { modifier ->
        CampoFormularioAgenda(
            rotulo = "Data",
            valor = data,
            aoAlterar = { entrada ->
                aoAlterarData(entrada.filter { it in '0'..'9' }.take(8))
            },
            exemplo = "DD/MM/AAAA",
            habilitado = habilitado,
            modifier = modifier,
            teclado = KeyboardType.Number,
            transformacao = mascaraDataAgenda
        )
    }

    val campoHora: @Composable (Modifier) -> Unit = { modifier ->
        CampoFormularioAgenda(
            rotulo = "Horário",
            valor = hora,
            aoAlterar = { entrada ->
                aoAlterarHora(entrada.filter { it in '0'..'9' }.take(4))
            },
            exemplo = "HH:mm",
            habilitado = habilitado,
            modifier = modifier,
            teclado = KeyboardType.Number,
            transformacao = mascaraHoraAgenda
        )
    }

    if (ladoALado) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            campoData(Modifier.weight(1f))
            campoHora(Modifier.weight(1f))
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            campoData(Modifier)
            campoHora(Modifier)
        }
    }
}

@Composable
private fun CampoFormularioAgenda(
    rotulo: String,
    valor: String,
    aoAlterar: (String) -> Unit,
    exemplo: String,
    habilitado: Boolean,
    modifier: Modifier = Modifier,
    linhas: Int = 1,
    teclado: KeyboardType = KeyboardType.Text,
    transformacao: VisualTransformation = VisualTransformation.None
) {
    OutlinedTextField(
        value = valor,
        onValueChange = aoAlterar,
        modifier = modifier.fillMaxWidth(),
        label = { Text(rotulo) },
        placeholder = { Text(exemplo) },
        enabled = habilitado,
        singleLine = linhas == 1,
        minLines = linhas,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        visualTransformation = transformacao,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LimpEcologicColors.AzulClaro,
            unfocusedBorderColor = LimpEcologicColors.AzulClaro
        )
    )
}

private class MascaraNumericaAgenda(
    private val separador: Char,
    private vararg val posicoes: Int
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val tamanho = text.length
        val separadoresVisiveis = posicoes.filter { it < tamanho }

        val formatado = buildString {
            text.text.forEachIndexed { indice, caractere ->
                if (indice in separadoresVisiveis) append(separador)
                append(caractere)
            }
        }

        val mapeamento = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return offset + separadoresVisiveis.count { it < offset }
            }

            override fun transformedToOriginal(offset: Int): Int {
                return formatado.take(offset).count { it != separador }
            }
        }

        return TransformedText(AnnotatedString(formatado), mapeamento)
    }
}

@Composable
private fun SeletorStatusFormularioAgenda(
    status: String,
    aoAlterar: (String) -> Unit,
    habilitado: Boolean
) {
    var aberto by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Status", style = MaterialTheme.typography.bodySmall)

        Box {
            OutlinedButton(
                onClick = { aberto = true },
                enabled = habilitado,
                border = BorderStroke(1.dp, LimpEcologicColors.AzulClaro)
            ) {
                Text("${opcoesStatusFormularioAgenda[status] ?: status} ▾")
            }

            DropdownMenu(
                expanded = aberto && habilitado,
                onDismissRequest = { aberto = false }
            ) {
                opcoesStatusFormularioAgenda.forEach { (codigo, rotulo) ->
                    DropdownMenuItem(
                        text = { Text(rotulo) },
                        onClick = {
                            aoAlterar(codigo)
                            aberto = false
                        }
                    )
                }
            }
        }
    }
}