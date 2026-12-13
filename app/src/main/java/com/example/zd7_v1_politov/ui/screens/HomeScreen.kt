@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMotionApi::class)

package com.example.zd7_v1_politov.ui.screens

import android.content.Context
import android.widget.ImageView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.constraintlayout.compose.ExperimentalMotionApi
import androidx.constraintlayout.compose.MotionLayout
import androidx.constraintlayout.compose.MotionScene
import androidx.navigation.NavController
import com.example.zd7_v1_politov.data.*
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch
import kotlin.math.abs

private const val COUNTRY_CAROUSEL_SCENE = """
{
  ConstraintSets: {
    start: {
      card: {
        width: 200, height: 180,
        start: ['parent', 'start', 0],
        top: ['parent', 'top', 0],
        rotationY: -15,
        alpha: 0.75
      }
    },
    end: {
      card: {
        width: 200, height: 180,
        start: ['parent', 'start', 0],
        top: ['parent', 'top', 0],
        rotationY: 0,
        alpha: 1.0
      }
    }
  },
  Transitions: {
    default: { from: 'start', to: 'end' }
  }
}
"""

@Composable
fun HomeScreen(
    navController: NavController,
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val scope = rememberCoroutineScope()
    val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
    val userRole = prefs.getString("user_role", "Client") ?: "Client"

    var countries by remember { mutableStateOf<List<Country>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    var showAddTourDialog by remember { mutableStateOf(false) }
    var newTourTitle by remember { mutableStateOf("") }
    var newTourCountry by remember { mutableStateOf("") }
    var newTourPrice by remember { mutableStateOf("") }

    val allTours by db.tourDao().searchTours(searchQuery).collectAsState(initial = emptyList())

    LaunchedEffect(Unit) {
        try {
            val loaded = RetrofitClient.api.getCountries().take(6)
            countries = loaded.ifEmpty { getFallbackCountries() }
        } catch (e: Exception) {
            countries = getFallbackCountries()
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { TopAppBar(title = { Text("Travel Agency") }) },
        floatingActionButton = {
            if (userRole == "Tour Agent") {
                FloatingActionButton(onClick = {
                    newTourTitle = ""
                    newTourCountry = ""
                    newTourPrice = ""
                    showAddTourDialog = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Tour")
                }
            }
        },
        bottomBar = {
            BottomAppBar {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (userRole == "Tour Agent") {
                        Button(onClick = { navController.navigate("clients") }) {
                            Text("Clients")
                        }
                        OutlinedButton(onClick = { navController.navigate("orders") }) {
                            Text("Orders")
                        }
                    } else {
                        Text("Client Mode", modifier = Modifier.padding(16.dp))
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
                Box(modifier = Modifier.fillMaxWidth().height(190.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (countries.isNotEmpty()) {
                CountryMotionCarousel(
                    countries = countries,
                    onCountryClick = { countryName -> navController.navigate("tours/$countryName") }
                )
            }

            Text(
                text = "Available Tours:",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(16.dp)
            )

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(allTours) { tour ->
                    TourCard(tour = tour, onClick = { navController.navigate("detail/${tour.id}") })
                }
            }
        }

        if (showAddTourDialog) {
            AlertDialog(
                onDismissRequest = { showAddTourDialog = false },
                title = { Text("New Tour") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = newTourTitle,
                            onValueChange = { newTourTitle = it },
                            label = { Text("Tour Title") },
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newTourCountry,
                            onValueChange = { newTourCountry = it },
                            label = { Text("Country") },
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newTourPrice,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() || it == '.' } || input.isEmpty()) {
                                    newTourPrice = input
                                }
                            },
                            label = { Text("Price (RUB)") },
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val priceVal = newTourPrice.toDoubleOrNull()
                        if (newTourTitle.isNotBlank() && newTourCountry.isNotBlank() && priceVal != null) {
                            scope.launch {
                                db.tourDao().insertTour(
                                    Tour(
                                        countryName = newTourCountry.trim(),
                                        title = newTourTitle.trim(),
                                        price = priceVal
                                    )
                                )
                            }
                            showAddTourDialog = false
                        }
                    }) { Text("Add") }
                },
                dismissButton = {
                    Button(onClick = { showAddTourDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}

@Composable
private fun CountryMotionCarousel(
    countries: List<Country>,
    onCountryClick: (String) -> Unit
) {
    val listState = rememberLazyListState()

    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = Modifier.fillMaxWidth().height(190.dp)
    ) {
        itemsIndexed(countries) { index, country ->
            val countryName = country.name?.common ?: "Country"
            val flagUrl = country.flags?.png ?: ""

            val progress by remember {
                derivedStateOf {
                    val info = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
                    if (info == null) 0f else {
                        val center = listState.layoutInfo.viewportEndOffset / 2f
                        val itemCenter = info.offset + info.size / 2f
                        val dist = abs(center - itemCenter)
                        (1f - (dist / center)).coerceIn(0f, 1f)
                    }
                }
            }

            MotionLayout(
                motionScene = MotionScene(content = COUNTRY_CAROUSEL_SCENE),
                progress = progress,
                modifier = Modifier
                    .width(200.dp)
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onCountryClick(countryName) }
            ) {
                Card(
                    modifier = Modifier
                        .layoutId("card")
                        .fillMaxSize(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column {
                        AndroidView(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            factory = { ctx ->
                                ImageView(ctx).apply {
                                    scaleType = ImageView.ScaleType.CENTER_CROP
                                    if (flagUrl.isNotEmpty()) {
                                        Picasso.get()
                                            .load(flagUrl)
                                            .placeholder(android.R.drawable.ic_menu_gallery)
                                            .into(this)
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
    }
}

fun getFallbackCountries(): List<Country> {
    val host = "https://flagcdn.com" + "/w320/"
    return listOf(
        Country(CountryName("Russia"), CountryFlags(host + "ru.png")),
        Country(CountryName("Turkey"), CountryFlags(host + "tr.png")),
        Country(CountryName("Egypt"), CountryFlags(host + "eg.png")),
        Country(CountryName("Italy"), CountryFlags(host + "it.png")),
        Country(CountryName("Spain"), CountryFlags(host + "es.png")),
        Country(CountryName("Greece"), CountryFlags(host + "gr.png"))
    )
}

@Composable
fun TourCard(tour: Tour, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(tour.title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Country: ${tour.countryName}", style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "Price: ${tour.price} RUB",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}