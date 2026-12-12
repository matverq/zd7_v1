package com.example.zd7_v1_politov.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.zd7_v1_politov.data.AppDatabase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToursScreen(countryName: String, navController: NavController) {
    val db = AppDatabase.getDatabase(LocalContext.current)
    val tours by db.tourDao().getToursByCountry(countryName).collectAsState(initial = emptyList())

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Tours: $countryName") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding).padding(16.dp)) {
            items(tours) { tour ->
                TourCard(tour = tour, onClick = { navController.navigate("detail/${tour.id}") })
            }
        }
    }
}