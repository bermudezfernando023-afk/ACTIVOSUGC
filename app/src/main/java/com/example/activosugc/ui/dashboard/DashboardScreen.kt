package com.example.activosugc.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.activosugc.model.Activo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    assets: List<Activo>,
    onViewListClick: () -> Unit,
    onViewUsersClick: () -> Unit,
    onScanClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val totalAssets = assets.size
    val operativos = assets.count { it.estado == "Operativo" }
    val enReparacion = assets.count { it.estado == "En reparación" }
    val dadosDeBaja = assets.count { it.estado == "Dado de baja" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel Principal UGC") },
                actions = {
                    IconButton(onClick = onLogoutClick) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar Sesión")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Resumen de Inventario",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.height(280.dp)
            ) {
                item { StatCard("Total Activos", totalAssets.toString(), MaterialTheme.colorScheme.primary) }
                item { StatCard("Operativos", operativos.toString(), MaterialTheme.colorScheme.primary) }
                item { StatCard("En Reparación", enReparacion.toString(), MaterialTheme.colorScheme.tertiary) }
                item { StatCard("Dados de Baja", dadosDeBaja.toString(), MaterialTheme.colorScheme.error) }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onViewListClick,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Default.Inventory, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Ver Lista de Activos")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onViewUsersClick,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Icon(Icons.Default.Group, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Gestionar Usuarios")
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onScanClick,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Escanear Código QR")
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth().height(120.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = color)
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
