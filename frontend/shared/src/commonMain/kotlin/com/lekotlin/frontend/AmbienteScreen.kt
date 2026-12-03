package com.lekotlin.frontend

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AmbienteScreen(aoVoltar: () -> Unit) {
    val azulClaro = LimpEcologicColors.AzulClaro

    Column(Modifier.fillMaxSize().background(LimpEcologicColors.Branco)) {
        Spacer(Modifier.fillMaxWidth().height(8.dp).background(azulClaro))

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "Monitoramento",
                style = MaterialTheme.typography.headlineSmall,
                color = LimpEcologicColors.Azul
            )

            PainelAmbiente(modifier = Modifier.widthIn(max = 480.dp))

            Button(
                onClick = aoVoltar,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LimpEcologicColors.Azul,
                    contentColor = LimpEcologicColors.Branco
                )
            ) {
                Text("Voltar")
            }
        }

        Spacer(Modifier.fillMaxWidth().height(8.dp).background(azulClaro))
    }
}