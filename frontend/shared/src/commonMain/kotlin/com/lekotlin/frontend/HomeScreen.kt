package com.lekotlin.frontend

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

private enum class IconeHome { Agenda, Clientes, Ambiente, EmBreve }

@Composable
fun HomeScreen(
    aoClientes: () -> Unit,
    aoAgendamentos: () -> Unit,
    aoSair: () -> Unit,
    aoAmbiente: () -> Unit
) {
    val nome = SessaoUsuario.nome?.takeIf { it.isNotBlank() } ?: "usuário"
    val azul = LimpEcologicColors.AzulClaro

    Column(Modifier.fillMaxSize().background(LimpEcologicColors.Branco)) {
        Spacer(Modifier.fillMaxWidth().height(8.dp).background(azul))

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            if (maxWidth >= 760.dp) {
                HomeLayoutAmplo(nome, aoClientes, aoAgendamentos, aoSair, aoAmbiente)
                return@BoxWithConstraints
            }

            val alturaDisponivel = maxHeight

            Column(
                modifier = Modifier.align(Alignment.TopCenter)
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = alturaDisponivel)
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
                    Text(
                        text = buildAnnotatedString {
                            append("Seja bem vindo(a), ")
                            withStyle(SpanStyle(color = azul)) {
                                append("[${nome.uppercase()}]")
                            }
                            append("!")
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "O que você deseja ver agora?",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Column(
                    modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Row(Modifier.fillMaxWidth()) {
                        AtalhoHome("Agenda", IconeHome.Agenda, Modifier.weight(1f), aoAgendamentos)
                        AtalhoHome("Clientes", IconeHome.Clientes, Modifier.weight(1f), aoClientes)
                    }
                    Row(Modifier.fillMaxWidth()) {
                        AtalhoHome(
                            "Ambiente de secagem",
                            IconeHome.Ambiente,
                            Modifier.weight(1f),
                            aoAmbiente
                        )
                        AtalhoHome("Em breve", IconeHome.EmBreve, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth()) {
                        repeat(2) {
                            AtalhoHome("Em breve", IconeHome.EmBreve, Modifier.weight(1f))
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = aoSair,
                    colors = ButtonDefaults.buttonColors(containerColor = LimpEcologicColors.Azul)
                ) {
                    Text("Sair", Modifier.padding(horizontal = 12.dp))
                }
            }
        }

        Spacer(Modifier.fillMaxWidth().height(8.dp).background(azul))
    }
}

@Composable
private fun AtalhoHome(
    titulo: String,
    icone: IconeHome,
    modifier: Modifier,
    aoClicar: (() -> Unit)? = null,
    ativo: Boolean = aoClicar != null
) {
    val azul = LimpEcologicColors.AzulClaro
    val forma = RoundedCornerShape(9.dp)
    val corIcone = if (ativo) Color.White else LimpEcologicColors.Texto
    val acao = if (aoClicar == null) Modifier else
        Modifier.clickable(role = Role.Button, onClick = aoClicar)

    Box(modifier, contentAlignment = Alignment.Center) {
        Column(
            modifier = acao.padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(52.dp)
                    .background(if (ativo) azul else Color(0xFFD0D0D0), forma),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(28.dp)) {
                    val u = size.width / 24f
                    val traco = 1.5f * u

                    fun linha(x1: Int, y1: Int, x2: Int, y2: Int) {
                        drawLine(corIcone, Offset(x1 * u, y1 * u), Offset(x2 * u, y2 * u), traco)
                    }

                    when (icone) {
                        IconeHome.Agenda -> {
                            drawRect(corIcone, Offset(3 * u, 5 * u), Size(18 * u, 16 * u), style = Stroke(traco))
                            linha(3, 10, 21, 10)
                            linha(8, 2, 8, 8)
                            linha(16, 2, 16, 8)
                            for (x in 7..17 step 5) {
                                for (y in 13..17 step 4) {
                                    drawCircle(corIcone, u, Offset(x * u, y * u))
                                }
                            }
                        }
                        IconeHome.Clientes -> {
                            drawCircle(corIcone, 3.5f * u, Offset(12 * u, 7 * u), style = Stroke(traco))
                            drawOval(corIcone, Offset(5 * u, 13 * u), Size(14 * u, 8 * u), style = Stroke(traco))
                        }
                        IconeHome.Ambiente -> {
                            linha(12, 4, 12, 16)
                            drawCircle(corIcone, 3.5f * u, Offset(12 * u, 18 * u))
                            linha(15, 6, 18, 6)
                            linha(15, 10, 18, 10)
                        }
                        IconeHome.EmBreve -> {
                            drawCircle(corIcone, 7 * u, Offset(14 * u, 14 * u), style = Stroke(traco))
                            linha(14, 3, 14, 7)
                            linha(11, 3, 17, 3)
                            linha(14, 10, 14, 14)
                            linha(14, 14, 17, 14)
                            linha(2, 12, 6, 12)
                            linha(1, 16, 6, 16)
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                titulo,
                color = if (ativo) azul else LimpEcologicColors.Texto,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HomeLayoutAmplo(
    nome: String,
    aoClientes: () -> Unit,
    aoAgendamentos: () -> Unit,
    aoSair: () -> Unit,
    aoAmbiente: () -> Unit
) {
    val azul = LimpEcologicColors.AzulClaro

    Box(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.widthIn(max = 1180.dp)
                .fillMaxWidth()
                .padding(horizontal = 40.dp, vertical = 42.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = buildAnnotatedString {
                            append("Seja bem-vindo(a), ")
                            withStyle(SpanStyle(color = azul)) { append(nome) }
                            append("!")
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "O que você quer ver agora?",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                OutlinedButton(
                    onClick = aoSair,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = LimpEcologicColors.Azul
                    )
                ) {
                    Text("Sair")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                CartaoAtalhoHome("Agenda", "▦", Modifier.weight(1f), aoAgendamentos)
                CartaoAtalhoHome("Clientes", "♙", Modifier.weight(1f), aoClientes)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    onClick = aoAmbiente,
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = azul.copy(alpha = 0.08f))
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 92.dp).padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AtalhoHome("Ambiente de secagem", IconeHome.Ambiente, Modifier, ativo = true)
                    }
                }

                repeat(3) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = LimpEcologicColors.Cinza)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 92.dp).padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AtalhoHome("Em breve", IconeHome.EmBreve, Modifier)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartaoAtalhoHome(
    titulo: String,
    simbolo: String,
    modifier: Modifier,
    aoClicar: () -> Unit
) {
    val azul = LimpEcologicColors.AzulClaro

    Card(
        onClick = aoClicar,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = azul.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 144.dp).padding(22.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp).background(azul, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(simbolo, color = Color.White, style = MaterialTheme.typography.headlineSmall)
            }
            Text(
                text = titulo,
                modifier = Modifier.weight(1f),
                color = LimpEcologicColors.Azul,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text("›", color = LimpEcologicColors.Azul, style = MaterialTheme.typography.headlineMedium)
        }
    }
}