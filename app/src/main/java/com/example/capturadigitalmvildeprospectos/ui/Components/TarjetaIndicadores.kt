package com.example.capturadigitalmvildeprospectos.ui.Components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.capturadigitalmvildeprospectos.ui.IndicadoresUiState
import com.example.capturadigitalmvildeprospectos.ui.IndicadoresViewModel

@Composable
fun TarjetaIndicadores(
    viewModel: IndicadoresViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Indicadores Económicos (API Pública)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            when (val current = state) {
                is IndicadoresUiState.Cargando -> {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                is IndicadoresUiState.Exito -> {
                    Text(
                        text = "UF hoy: $${current.datos.uf.valor} CLP",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Dólar observado: $${current.datos.dolar.valor} CLP",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                is IndicadoresUiState.Error -> {
                    Text(
                        text = current.mensaje,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}