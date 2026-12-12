package com.example.zd7_v1_politov.ui.screens

import android.content.Context
import android.widget.ImageView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.example.zd7_v1_politov.data.*
import com.squareup.picasso.Picasso
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
    val userRole = prefs.getString("user_role", "Client") ?: "Client"

    var countries by remember { mutableStateOf<List<Country>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    val allTours by db.tourDao().searchTours(searchQuery).collectAsState(initial = emptyList())

    LaunchedEffect(Unit) {
        try {
            val existingTours = db.tourDao().searchTours("").first()
            if (existingTours.isEmpty()) {
            }
        } catch (e: Exception) { e.printStackTrace() }

        try {
            val loadedCountries = RetrofitClient.api.getCountries().take(6)
            if (loadedCountries.isNotEmpty()) {
                countries = loadedCountries
            } else {
                countries = getFallbackCountries()
            }
        } catch (e: Exception) {
            countries = getFallbackCountries()
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { TopAppBar(title = { Text("Travel Agency") }) },
        bottomBar = {
            BottomAppBar {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    if (userRole == "Tour Agent") {
                        Button(onClick = { navController.navigate("clients") }) {
                            Text("Clients")
                        }
                    } else {
                        Text("Logged as: $userRole", modifier = Modifier.padding(16.dp))
                    }

                    IconButton(onClick = { onThemeChange(!isDarkTheme) }) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme"
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search tour") },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                singleLine = true
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (countries.isNotEmpty()) {
                val carouselState = rememberCarouselState { countries.size }
                HorizontalMultiBrowseCarousel(
                    state = carouselState,
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    preferredItemWidth = 200.dp
                ) { index ->
                    val country = countries[index]
                    val countryName = country.name?.common ?: "Country"
                    val flagUrl = country.flags?.png ?: ""

                    Card(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        onClick = { navController.navigate("tours/$countryName") }
                    ) {
                        Column {
                            AndroidView(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                factory = { ctx ->
                                    ImageView(ctx).apply {
                                        scaleType = ImageView.ScaleType.CENTER_CROP
                                        if (flagUrl.isNotEmpty()) {
                                            Picasso.get().load(flagUrl).into(this)
                                        }
                                    }
                                }
                            )
                            Text(
                                text = countryName,
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }

            Text("Available Tours:", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(16.dp))
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(allTours) { tour ->
                    TourCard(tour = tour, onClick = { navController.navigate("detail/${tour.id}") })
                }
            }
        }
    }
}

fun getFallbackCountries(): List<Country> {
    return listOf(
        Country(CountryName("Russia"), CountryFlags("https://flagcdn.com/w320/ru.png")),
        Country(CountryName("Turkey"), CountryFlags("https://flagcdn.com/w320/tr.png")),
        Country(CountryName("Egypt"), CountryFlags("https://flagcdn.com/w320/eg.png")),
        Country(CountryName("Italy"), CountryFlags("https://flagcdn.com/w320/it.png")),
        Country(CountryName("Spain"), CountryFlags("https://flagcdn.com/w320/es.png")),
        Country(CountryName("Greece"), CountryFlags("https://flagcdn.com/w320/gr.png"))
    )
}

@Composable
fun TourCard(tour: Tour, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(tour.title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Country: ${tour.countryName}", style = MaterialTheme.typography.bodyMedium)
            Text("Price: ${tour.price} RUB", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}