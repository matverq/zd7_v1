package com.example.zd7_v1_politov.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.zd7_v1_politov.data.AppDatabase
import com.example.zd7_v1_politov.data.Client
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientScreen(navController: NavController) {
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val scope = rememberCoroutineScope()

    val clients by db.clientDao().getAllClients().collectAsState(initial = emptyList())

    var showDialog by remember { mutableStateOf(false) }
    var editingClient by remember { mutableStateOf<Client?>(null) }
    var clientName by remember { mutableStateOf("") }
    var clientDiscount by remember { mutableStateOf("") }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Company Clients") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingClient = null
                clientName = ""
                clientDiscount = ""
                showDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add Client")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(clients) { client ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(client.fullName, style = MaterialTheme.typography.titleMedium)
                            Text("Discount: ${client.discount}%", style = MaterialTheme.typography.bodyMedium)
                        }
                        IconButton(onClick = {
                            editingClient = client
                            clientName = client.fullName
                            clientDiscount = client.discount.toString()
                            showDialog = true
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = {
                            scope.launch { db.clientDao().deleteClient(client) }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text(if (editingClient == null) "New Client" else "Edit Client") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = clientName,
                            onValueChange = { clientName = it },
                            label = { Text("Full Name") },
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = clientDiscount,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() } || input.isEmpty()) {
                                    clientDiscount = input
                                }
                            },
                            label = { Text("Discount (%)") },
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (clientName.isNotBlank() && clientDiscount.isNotBlank()) {
                            val disc = clientDiscount.toIntOrNull() ?: 0
                            scope.launch {
                                val current = editingClient
                                if (current == null) {
                                    db.clientDao().insertClient(Client(fullName = clientName.trim(), discount = disc))
                                } else {
                                    db.clientDao().updateClient(current.copy(fullName = clientName.trim(), discount = disc))
                                }
                            }
                            showDialog = false
                        }
                    }) { Text("Save") }
                },
                dismissButton = {
                    Button(onClick = { showDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}