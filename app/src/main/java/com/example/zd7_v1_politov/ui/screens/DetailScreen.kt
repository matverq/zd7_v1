package com.example.zd7_v1_politov.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.zd7_v1_politov.data.AppDatabase
import com.example.zd7_v1_politov.data.Client
import com.example.zd7_v1_politov.data.Order
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(tourId: Int, navController: NavController) {
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val scope = rememberCoroutineScope()
    val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
    val userRole = prefs.getString("user_role", "Client") ?: "Client"

    val tours by db.tourDao().searchTours("").collectAsState(initial = emptyList())
    val clients by db.clientDao().getAllClients().collectAsState(initial = emptyList())
    val tour = tours.find { it.id == tourId }

    var showOrderDialog by remember { mutableStateOf(false) }
    var selectedClient by remember { mutableStateOf<Client?>(null) }

    var showEditPriceDialog by remember { mutableStateOf(false) }
    var newPriceText by remember { mutableStateOf("") }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Tour Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (tour != null) {
            Column(modifier = Modifier.padding(innerPadding).padding(16.dp).fillMaxWidth()) {
                Text("Title: ${tour.title}", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Country: ${tour.countryName}", style = MaterialTheme.typography.titleMedium)
                Text("Price: ${tour.price} RUB", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        selectedClient = clients.firstOrNull()
                        showOrderDialog = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Order Tour")
                }

                if (userRole == "Tour Agent") {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            newPriceText = tour.price.toString()
                            showEditPriceDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Edit Price")
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        onClick = {
                            scope.launch {
                                db.tourDao().deleteTour(tour)
                                navController.popBackStack()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Delete Tour")
                    }
                }
            }

            if (showOrderDialog) {
                AlertDialog(
                    onDismissRequest = { showOrderDialog = false },
                    title = { Text("Select Client for Order") },
                    text = {
                        Column {
                            if (clients.isEmpty()) {
                                Text("No clients in database")
                            } else {
                                clients.forEach { client ->
                                    val finalPrice = tour.price * (100 - client.discount) / 100.0
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedClient = client }
                                            .padding(vertical = 4.dp)
                                    ) {
                                        RadioButton(
                                            selected = selectedClient?.id == client.id,
                                            onClick = { selectedClient = client }
                                        )
                                        Column {
                                            Text("${client.fullName} (Discount: ${client.discount}%)")
                                            Text("Final price: $finalPrice RUB", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(onClick = {
                            val client = selectedClient
                            if (client != null) {
                                scope.launch {
                                    db.orderDao().insertOrder(Order(clientId = client.id, tourId = tour.id))
                                    Toast.makeText(context, "Order created for ${client.fullName}", Toast.LENGTH_SHORT).show()
                                }
                                showOrderDialog = false
                            }
                        }) { Text("Confirm") }
                    },
                    dismissButton = {
                        Button(onClick = { showOrderDialog = false }) { Text("Cancel") }
                    }
                )
            }

            if (showEditPriceDialog) {
                AlertDialog(
                    onDismissRequest = { showEditPriceDialog = false },
                    title = { Text("Edit Tour Price") },
                    text = {
                        OutlinedTextField(
                            value = newPriceText,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() || it == '.' } || input.isEmpty()) {
                                    newPriceText = input
                                }
                            },
                            label = { Text("New Price (RUB)") },
                            singleLine = true
                        )
                    },
                    confirmButton = {
                        Button(onClick = {
                            val priceVal = newPriceText.toDoubleOrNull()
                            if (priceVal != null) {
                                scope.launch {
                                    db.tourDao().updateTour(tour.copy(price = priceVal))
                                }
                                showEditPriceDialog = false
                            }
                        }) { Text("Save") }
                    },
                    dismissButton = {
                        Button(onClick = { showEditPriceDialog = false }) { Text("Cancel") }
                    }
                )
            }
        }
    }
}