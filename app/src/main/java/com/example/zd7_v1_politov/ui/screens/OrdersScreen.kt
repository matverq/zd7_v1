package com.example.zd7_v1_politov.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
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
import com.example.zd7_v1_politov.data.Tour
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(navController: NavController) {
    val db = AppDatabase.getDatabase(LocalContext.current)
    val scope = rememberCoroutineScope()

    val orders by db.orderDao().getAllOrders().collectAsState(initial = emptyList())
    val clients by db.clientDao().getAllClients().collectAsState(initial = emptyList())
    val tours by db.tourDao().searchTours("").collectAsState(initial = emptyList())

    var groupByClient by remember { mutableStateOf(false) }

    val clientsMap = clients.associateBy { it.id }
    val toursMap = tours.associateBy { it.id }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Client Orders") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(16.dp).fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Group by client", style = MaterialTheme.typography.titleMedium)
                Switch(checked = groupByClient, onCheckedChange = { groupByClient = it })
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (groupByClient) {
                    val grouped = orders.groupBy { it.clientId }
                    grouped.forEach { (clientId, clientOrders) ->
                        val client = clientsMap[clientId]
                        item {
                            Text(
                                text = "Client: ${client?.fullName ?: "Unknown"} (${clientOrders.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                        items(clientOrders) { order ->
                            OrderCard(
                                order = order,
                                client = client,
                                tour = toursMap[order.tourId],
                                onDelete = { scope.launch { db.orderDao().deleteOrder(order) } }
                            )
                        }
                    }
                } else {
                    items(orders) { order ->
                        OrderCard(
                            order = order,
                            client = clientsMap[order.clientId],
                            tour = toursMap[order.tourId],
                            onDelete = { scope.launch { db.orderDao().deleteOrder(order) } }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderCard(
    order: Order,
    client: Client?,
    tour: Tour?,
    onDelete: () -> Unit
) {
    val discount = client?.discount ?: 0
    val basePrice = tour?.price ?: 0.0
    val finalPrice = basePrice * (100 - discount) / 100.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Order #${order.orderNumber}", style = MaterialTheme.typography.titleMedium)
                Text("Client: ${client?.fullName ?: "Unknown"} (Discount: $discount%)", style = MaterialTheme.typography.bodyMedium)
                Text("Tour: ${tour?.title ?: "Deleted"} (${tour?.countryName ?: ""})", style = MaterialTheme.typography.bodyMedium)
                Text("Total: $finalPrice RUB", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete Order")
            }
        }
    }
}