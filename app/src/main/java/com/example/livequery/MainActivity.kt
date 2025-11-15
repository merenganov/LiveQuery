package com.example.livequery

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.livequery.ui.theme.LiveQueryTheme
import com.parse.ParseException
import com.parse.ParseObject
import com.parse.ParseQuery
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val mensajes = mutableStateListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        iniciarPolling()

        setContent {
            LiveQueryTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MensajesScreen(mensajes)
                }
            }
        }
    }

    private fun iniciarPolling() {
        lifecycleScope.launch {
            while (true) {
                try {
                    Log.d("CLOUD_CODE", "Consultando clase Mensajes...")

                    val query = ParseQuery.getQuery<ParseObject>("Mensaje")
                    query.orderByDescending("updatedAt")

                    val resultados = query.find()
                    Log.d("CLOUD_CODE", "Registros obtenidos: ${resultados.size}")

                    mensajes.clear()

                    resultados.forEach { obj ->
                        val objectId = obj.objectId
                        val texto = obj.getString("Texto") ?: "(sin Texto)"

                        val linea = "ID: $objectId | $texto"
                        mensajes.add(linea)
                    }

                } catch (e: ParseException) {
                    Log.e("CLOUD_CODE", "ParseException: ${e.code} - ${e.message}")
                } catch (e: Exception) {
                    Log.e("CLOUD_CODE", "Error: ${e.message}", e)
                }

                delay(2000)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("CLOUD_CODE", "App cerrada")
    }
}

@Composable
fun MensajesScreen(mensajes: List<String>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Mensajes Registrados",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total de Mensajes:",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "${mensajes.size}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        if (mensajes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Text(
                    text = "No hay mensajes aún",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(mensajes) { mensaje ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 8.dp
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = mensaje,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
