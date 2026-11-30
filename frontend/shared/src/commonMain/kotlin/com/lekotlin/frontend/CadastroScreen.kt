package com.lekotlin.frontend

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun CadastroScreen(
    aoCadastrar: () -> Unit,
    aoVoltar: () -> Unit
) {
    val viewModel = remember { AuthViewModel() }

    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var confirmarSenha by remember { mutableStateOf("") }
    var mostrarSenha by remember { mutableStateOf(false) }

    val formatoEmail = remember {
        Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
    val emailValido = formatoEmail.matches(email.trim())
    val carregando = viewModel.carregando
    val podeCadastrar = nome.isNotBlank() &&
            emailValido &&
            senha.length >= 8 &&
            senha == confirmarSenha &&
            !carregando

    val cadastrar = {
        viewModel.cadastrar(nome = nome, email = email, senha = senha)
    }

    LaunchedEffect(viewModel.sucesso) {
        if (viewModel.sucesso) aoCadastrar()
    }

    val fundo = Brush.verticalGradient(
        listOf(Color(0xFF0978BB), Color(0xFF086CA9))
    )
    val visibilidadeSenha = if (mostrarSenha) {
        VisualTransformation.None
    } else {
        PasswordVisualTransformation()
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(fundo)) {
        val alturaDisponivel = maxHeight
        val janelaLarga = maxWidth >= 760.dp
        val larguraFormulario = if (janelaLarga) 520.dp else 360.dp

        Box(
            modifier = Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .heightIn(min = alturaDisponivel)
                    .padding(horizontal = 24.dp, vertical = 24.dp)
                    .widthIn(max = larguraFormulario)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Crie sua conta!",
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    style = if (janelaLarga) {
                        MaterialTheme.typography.headlineLarge
                    } else {
                        MaterialTheme.typography.headlineMedium
                    },
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(20.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CampoCadastro(
                        titulo = "Nome completo",
                        valor = nome,
                        aoAlterar = {
                            nome = it
                            viewModel.limparMensagens()
                        },
                        exemplo = "Ex.: Gabriel Souza Reis",
                        habilitado = !carregando
                    )

                    CampoCadastro(
                        titulo = "E-mail",
                        valor = email,
                        aoAlterar = {
                            email = it
                            viewModel.limparMensagens()
                        },
                        exemplo = "Ex.: gabriel@exemplo.com",
                        habilitado = !carregando,
                        tipoTeclado = KeyboardType.Email,
                        mensagemErro = if (email.isNotBlank() && !emailValido) {
                            "Informe um e-mail válido."
                        } else {
                            null
                        }
                    )

                    CampoCadastro(
                        titulo = "Senha",
                        valor = senha,
                        aoAlterar = {
                            senha = it
                            viewModel.limparMensagens()
                        },
                        exemplo = "Pelo menos 8 caracteres",
                        habilitado = !carregando,
                        tipoTeclado = KeyboardType.Password,
                        visualTransformation = visibilidadeSenha,
                        mensagemErro = if (senha.isNotEmpty() && senha.length < 8) {
                            "A senha deve ter pelo menos 8 caracteres."
                        } else {
                            null
                        }
                    )

                    CampoCadastro(
                        titulo = "Confirmar senha",
                        valor = confirmarSenha,
                        aoAlterar = {
                            confirmarSenha = it
                            viewModel.limparMensagens()
                        },
                        exemplo = "Digite a senha novamente",
                        habilitado = !carregando,
                        tipoTeclado = KeyboardType.Password,
                        visualTransformation = visibilidadeSenha,
                        mensagemErro = if (
                            confirmarSenha.isNotEmpty() && senha != confirmarSenha
                        ) {
                            "As senhas não coincidem."
                        } else {
                            null
                        },
                        aoConcluir = {
                            if (podeCadastrar) cadastrar()
                        }
                    )
                }

                TextButton(
                    onClick = { mostrarSenha = !mostrarSenha },
                    enabled = !carregando,
                    modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color.White
                    )
                ) {
                    Text(if (mostrarSenha) "Ocultar senhas" else "Mostrar senhas")
                }

                viewModel.erro?.let { erro ->
                    Text(
                        text = erro,
                        modifier = Modifier.fillMaxWidth()
                            .background(Color(0xFFFFE8E8), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        color = Color(0xFF8C1720)
                    )
                    Spacer(Modifier.height(8.dp))
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Button(
                        onClick = cadastrar,
                        enabled = podeCadastrar,
                        modifier = Modifier.widthIn(min = 140.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LimpEcologicColors.Verde,
                            contentColor = LimpEcologicColors.Texto,
                            disabledContainerColor = Color(0xFFCFE3BB),
                            disabledContentColor = LimpEcologicColors.Texto
                        )
                    ) {
                        Text(
                            text = if (carregando) "Cadastrando..." else "Cadastrar",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = aoVoltar,
                        enabled = !carregando,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF064C80),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Voltar para o login")
                    }
                }
            }
        }
    }
}

@Composable
private fun CampoCadastro(
    titulo: String,
    valor: String,
    aoAlterar: (String) -> Unit,
    exemplo: String,
    habilitado: Boolean,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    mensagemErro: String? = null,
    aoConcluir: (() -> Unit)? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = titulo,
            color = Color.White,
            style = MaterialTheme.typography.labelLarge
        )

        OutlinedTextField(
            value = valor,
            onValueChange = aoAlterar,
            modifier = Modifier.fillMaxWidth().semantics {
                contentDescription = titulo
            },
            placeholder = { Text(exemplo, maxLines = 1) },
            shape = RoundedCornerShape(28.dp),
            enabled = habilitado,
            isError = mensagemErro != null,
            singleLine = true,
            visualTransformation = visualTransformation,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color(0xFFE9EFF4),
                errorContainerColor = Color.White,
                focusedBorderColor = Color(0xFF92DAFF),
                unfocusedBorderColor = Color.Transparent
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = tipoTeclado,
                imeAction = if (aoConcluir == null) ImeAction.Next else ImeAction.Done,
                autoCorrectEnabled = false
            ),
            keyboardActions = if (aoConcluir == null) {
                KeyboardActions.Default
            } else {
                KeyboardActions(onDone = { aoConcluir() })
            }
        )

        if (mensagemErro != null) {
            Text(
                text = mensagemErro,
                color = Color(0xFFFFE4E4),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}