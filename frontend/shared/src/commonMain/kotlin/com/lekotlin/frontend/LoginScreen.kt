package com.lekotlin.frontend

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.foundation.Image
import com.lekotlin.frontend.resources.Res
import com.lekotlin.frontend.resources.logo_limp_ecologic
import org.jetbrains.compose.resources.painterResource
@Composable
fun LoginScreen(
    aoEntrar: () -> Unit,
    aoCadastrar: () -> Unit
) {
    val viewModel = remember { AuthViewModel() }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var mostrarSenha by remember { mutableStateOf(false) }

    val carregando = viewModel.carregando
    val podeEntrar = email.isNotBlank() && senha.isNotBlank() && !carregando

    LaunchedEffect(viewModel.sucesso) {
        if (viewModel.sucesso) aoEntrar()
    }

    val fundo = Brush.verticalGradient(
        listOf(Color(0xFF0978BB), Color(0xFF086CA9))
    )
    val formatoCampo = RoundedCornerShape(28.dp)
    val coresCampo = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        disabledContainerColor = Color(0xFFE9EFF4),
        focusedBorderColor = Color(0xFF92DAFF),
        unfocusedBorderColor = Color.Transparent
    )

    BoxWithConstraints(Modifier.fillMaxSize().background(fundo)) {
        val janelaLarga = maxWidth >= 760.dp
        val alturaDisponivel = maxHeight
        val larguraFormulario = if (janelaLarga) 440.dp else 360.dp

        Box(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .heightIn(min = alturaDisponivel)
                    .padding(horizontal = 24.dp, vertical = 24.dp)
                    .widthIn(max = larguraFormulario)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(if (janelaLarga) 88.dp else 76.dp)
                        .background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(Res.drawable.logo_limp_ecologic),
                        contentDescription = "Limp Ecologic",
                        modifier = Modifier.fillMaxSize().padding(10.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Faça seu login!",
                    color = Color.White,
                    style = if (janelaLarga) {
                        MaterialTheme.typography.headlineLarge
                    } else {
                        MaterialTheme.typography.headlineMedium
                    },
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        viewModel.limparMensagens()
                    },
                    placeholder = {
                        Text("Digite seu e-mail", maxLines = 1)
                    },
                    modifier = Modifier.fillMaxWidth().semantics {
                        contentDescription = "E-mail"
                    },
                    shape = formatoCampo,
                    colors = coresCampo,
                    singleLine = true,
                    enabled = !carregando,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                        autoCorrectEnabled = false
                    )
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = senha,
                    onValueChange = {
                        senha = it
                        viewModel.limparMensagens()
                    },
                    placeholder = {
                        Text("Digite sua senha", maxLines = 1)
                    },
                    modifier = Modifier.fillMaxWidth().semantics {
                        contentDescription = "Senha"
                    },
                    shape = formatoCampo,
                    colors = coresCampo,
                    singleLine = true,
                    enabled = !carregando,
                    visualTransformation = if (mostrarSenha) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                        autoCorrectEnabled = false
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (podeEntrar) viewModel.login(email, senha)
                        }
                    )
                )

                TextButton(
                    onClick = { mostrarSenha = !mostrarSenha },
                    enabled = !carregando,
                    modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color.White
                    )
                ) {
                    Text(if (mostrarSenha) "Ocultar senha" else "Mostrar senha")
                }

                viewModel.erro?.let { erro ->
                    Text(
                        text = erro,
                        modifier = Modifier.fillMaxWidth()
                            .background(Color(0xFFFFE8E8), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        color = Color(0xFF8C1720),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(12.dp))
                }

                Button(
                    onClick = { viewModel.login(email, senha) },
                    enabled = podeEntrar,
                    modifier = Modifier.widthIn(min = 124.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimpEcologicColors.Verde,
                        contentColor = LimpEcologicColors.Texto,
                        disabledContainerColor = Color(0xFFCFE3BB),
                        disabledContentColor = LimpEcologicColors.Texto
                    )
                ) {
                    Text(
                        text = if (carregando) "Entrando..." else "Entrar",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(28.dp))

                Text(
                    text = "Caso necessite, você pode:",
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = aoCadastrar,
                    enabled = !carregando,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF064C80),
                        contentColor = Color.White
                    )
                ) {
                    Text("Criar uma conta")
                }
            }
        }
    }
}