package com.lekotlin.frontend

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun FormularioClienteScreen(
    cliente: ClienteResponse? = null,
    aoVoltar: () -> Unit,
    aoSalvar: () -> Unit,
    viewModel: ClienteViewModel = remember { ClienteViewModel() }
) {
    var nome by remember(cliente) { mutableStateOf(cliente?.nome.orEmpty()) }
    var telefone by remember(cliente) { mutableStateOf(cliente?.telefone.orEmpty()) }
    var email by remember(cliente) { mutableStateOf(cliente?.email.orEmpty()) }
    var cidade by remember(cliente) { mutableStateOf(cliente?.cidade.orEmpty()) }
    var bairro by remember(cliente) { mutableStateOf(cliente?.bairro.orEmpty()) }
    var endereco by remember(cliente) { mutableStateOf(cliente?.endereco.orEmpty()) }
    var status by remember(cliente) { mutableStateOf(cliente?.status ?: "PENDENTE") }
    var ativo by remember(cliente) { mutableStateOf(cliente?.ativo ?: true) }
    var erroFormulario by remember(cliente) { mutableStateOf<String?>(null) }

    val editando = cliente != null
    val podeEditar = !viewModel.carregando
    val formatoPainel = RoundedCornerShape(10.dp)
    val formatoBotao = RoundedCornerShape(24.dp)

    LaunchedEffect(viewModel.mensagem) {
        if (viewModel.mensagem != null) {
            aoSalvar()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LimpEcologicColors.Branco)
    ) {
        FaixaAzulCliente()

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val duasColunas = maxWidth >= 640.dp
            val larguraPainel = if (duasColunas) 700.dp else 460.dp
            val margemInterna = if (duasColunas) 28.dp else 20.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = larguraPainel)
                        .fillMaxWidth()
                        .border(1.dp, LimpEcologicColors.AzulClaro, formatoPainel)
                        .padding(margemInterna),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = if (editando) {
                            "Editando um cliente"
                        } else {
                            "Criando um novo cliente"
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = LimpEcologicColors.Texto,
                        textAlign = TextAlign.Center
                    )

                    CampoFormularioCliente(
                        rotulo = "Nome",
                        valor = nome,
                        aoAlterar = { nome = it },
                        exemplo = "Ex: Dona Maria",
                        habilitado = podeEditar
                    )

                    CamposFormularioCliente(
                        duasColunas = duasColunas,
                        primeiro = {
                            CampoFormularioCliente(
                                rotulo = "Telefone",
                                valor = telefone,
                                aoAlterar = { telefone = it },
                                exemplo = "Ex: 11912345678",
                                tipoTeclado = KeyboardType.Phone,
                                habilitado = podeEditar
                            )
                        },
                        segundo = {
                            CampoFormularioCliente(
                                rotulo = "E-mail",
                                valor = email,
                                aoAlterar = { email = it },
                                exemplo = "Ex: maria@email.com",
                                tipoTeclado = KeyboardType.Email,
                                habilitado = podeEditar
                            )
                        }
                    )

                    CamposFormularioCliente(
                        duasColunas = duasColunas,
                        primeiro = {
                            CampoFormularioCliente(
                                rotulo = "Cidade",
                                valor = cidade,
                                aoAlterar = { cidade = it },
                                exemplo = "Ex: São Paulo",
                                habilitado = podeEditar
                            )
                        },
                        segundo = {
                            CampoFormularioCliente(
                                rotulo = "Bairro",
                                valor = bairro,
                                aoAlterar = { bairro = it },
                                exemplo = "Ex: Barueri",
                                habilitado = podeEditar
                            )
                        }
                    )

                    CampoFormularioCliente(
                        rotulo = "Endereço",
                        valor = endereco,
                        aoAlterar = { endereco = it },
                        exemplo = "Ex: Rua das Flores, 568, bloco 2",
                        linhas = 2,
                        habilitado = podeEditar
                    )

                    CamposFormularioCliente(
                        duasColunas = duasColunas,
                        primeiro = {
                            SeletorStatusCliente(
                                status = status,
                                aoAlterar = { status = it },
                                habilitado = podeEditar
                            )
                        },
                        segundo = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = ativo,
                                    onCheckedChange = { ativo = it },
                                    enabled = podeEditar
                                )
                                Text("Cliente ativo")
                            }
                        }
                    )

                    (erroFormulario ?: viewModel.erro)?.let { erro ->
                        Text(
                            text = erro,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (viewModel.carregando) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )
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
                            enabled = podeEditar,
                            shape = formatoBotao,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LimpEcologicColors.Azul,
                                contentColor = LimpEcologicColors.Branco
                            )
                        ) {
                            Text("Voltar")
                        }

                        Button(
                            onClick = {
                                val dados = ClienteRequest(
                                    nome = nome.trim(),
                                    telefone = telefone.trim(),
                                    email = email.trim(),
                                    cidade = cidade.trim(),
                                    bairro = bairro.trim(),
                                    endereco = endereco.trim(),
                                    status = status,
                                    ativo = ativo
                                )

                                viewModel.limparMensagens()
                                val erroValidacao = validarFormularioCliente(dados)
                                erroFormulario = erroValidacao

                                if (erroValidacao == null) {
                                    if (cliente == null) {
                                        viewModel.cadastrarCliente(dados)
                                    } else {
                                        viewModel.atualizarCliente(cliente.id, dados)
                                    }
                                }
                            },
                            enabled = podeEditar,
                            shape = formatoBotao,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LimpEcologicColors.Verde,
                                contentColor = if (editando) LimpEcologicColors.Texto else LimpEcologicColors.Branco
                            )
                        ) {
                            Text(if (editando) "Finalizar" else "Criar")
                        }
                    }
                }
            }
        }

        FaixaAzulCliente()
    }
}

@Composable
private fun FaixaAzulCliente() {
    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .background(LimpEcologicColors.AzulClaro)
    )
}

@Composable
private fun CampoFormularioCliente(
    rotulo: String,
    valor: String,
    aoAlterar: (String) -> Unit,
    exemplo: String,
    habilitado: Boolean,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    linhas: Int = 1
) {
    OutlinedTextField(
        value = valor,
        onValueChange = aoAlterar,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(rotulo) },
        placeholder = { Text(exemplo) },
        enabled = habilitado,
        singleLine = linhas == 1,
        minLines = linhas,
        keyboardOptions = KeyboardOptions(keyboardType = tipoTeclado),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LimpEcologicColors.AzulClaro,
            unfocusedBorderColor = LimpEcologicColors.AzulClaro,
            focusedLabelColor = LimpEcologicColors.Azul
        )
    )
}

@Composable
private fun CamposFormularioCliente(
    duasColunas: Boolean,
    primeiro: @Composable () -> Unit,
    segundo: @Composable () -> Unit
) {
    if (duasColunas) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f)) { primeiro() }
            Box(Modifier.weight(1f)) { segundo() }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            primeiro()
            segundo()
        }
    }
}

@Composable
private fun SeletorStatusCliente(
    status: String,
    aoAlterar: (String) -> Unit,
    habilitado: Boolean
) {
    var menuAberto by remember { mutableStateOf(false) }
    val opcoes = listOf(
        "PENDENTE" to "Pendente",
        "AGENDADO" to "Agendado",
        "REALIZADO" to "Realizado"
    )
    val statusExibido = opcoes.firstOrNull { it.first == status }?.second ?: status

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Status",
            style = MaterialTheme.typography.bodySmall
        )

        Box {
            OutlinedButton(
                onClick = { menuAberto = true },
                enabled = habilitado,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    LimpEcologicColors.AzulClaro
                )
            ) {
                Text("$statusExibido ▾")
            }

            DropdownMenu(
                expanded = menuAberto && habilitado,
                onDismissRequest = { menuAberto = false }
            ) {
                opcoes.forEach { (valor, rotulo) ->
                    DropdownMenuItem(
                        text = { Text(rotulo) },
                        onClick = {
                            aoAlterar(valor)
                            menuAberto = false
                        }
                    )
                }
            }
        }
    }
}

private fun validarFormularioCliente(dados: ClienteRequest): String? {
    return when {
        dados.nome.isBlank() -> "Informe o nome."
        dados.nome.length > 100 -> "O nome deve ter até 100 caracteres."
        dados.telefone.length !in 8..20 -> "O telefone deve ter de 8 a 20 caracteres."
        dados.email.length > 100 -> "O e-mail deve ter até 100 caracteres."
        !dados.email.matches(Regex("""[^\s@]+@[^\s@]+\.[^\s@]+""")) ->
            "Informe um e-mail válido."
        dados.cidade.isBlank() -> "Informe a cidade."
        dados.cidade.length > 100 -> "A cidade deve ter até 100 caracteres."
        dados.bairro.isBlank() -> "Informe o bairro."
        dados.bairro.length > 100 -> "O bairro deve ter até 100 caracteres."
        dados.endereco.isBlank() -> "Informe o endereço."
        dados.endereco.length > 200 -> "O endereço deve ter até 200 caracteres."
        else -> null
    }
}