package com.example.zd7_v1_politov.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.zd7_v1_politov.data.AppDatabase
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(tourId: Int, navController: NavController) {
    val db = AppDatabase.getDatabase(LocalContext.current)
    val scope = rememberCoroutineScope()

    val tours by db.tourDao().searchTours("").collectAsState(initial = emptyList())
    val tour = tours.find { it.id == tourId }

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

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        scope.launch { db.tourDao().updateTour(tour.copy(price = tour.price + 1000)) }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Increase Price (+1000)")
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
    }
}