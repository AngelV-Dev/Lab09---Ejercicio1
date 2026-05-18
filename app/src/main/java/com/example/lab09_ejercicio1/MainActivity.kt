package com.example.lab09_ejercicio1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppNavigation()
        }
    }
}

@Composable
fun AppNavigation(vm: PokeViewModel = viewModel()) {
    // Cambio: quitamos la 'ñ' para evitar warnings de ASCII
    var pestanaActual by remember { mutableStateOf("pokedex") }
    var pokemonSeleccionado by remember { mutableStateOf<PokemonDetail?>(null) }

    val colorFondo = Color(0xFF121212)
    val colorAcento = Color(0xFFE3350D)

    MaterialTheme(colorScheme = darkColorScheme(background = colorFondo, primary = colorAcento)) {
        Scaffold(
            bottomBar = {
                if (pokemonSeleccionado == null) {
                    NavigationBar(containerColor = Color(0xFF1E1E1E)) {
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Home, null) },
                            label = { Text("Pokédex") },
                            selected = pestanaActual == "pokedex",
                            onClick = { pestanaActual = "pokedex" }
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Build, null) },
                            label = { Text("Items") },
                            selected = pestanaActual == "items",
                            onClick = { pestanaActual = "items" }
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Place, null) },
                            label = { Text("Regiones") },
                            selected = pestanaActual == "regiones",
                            onClick = { pestanaActual = "regiones" }
                        )
                    }
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize().background(colorFondo)) {
                if (pokemonSeleccionado != null) {
                    DetallePokemon(pokemonSeleccionado!!) { pokemonSeleccionado = null }
                } else {
                    when (pestanaActual) {
                        "pokedex" -> PantallaPokedex(vm) { pokemonSeleccionado = it }
                        "items" -> PantallaItems(vm)
                        "regiones" -> PantallaRegiones(vm)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPokedex(vm: PokeViewModel, onPokemonClick: (PokemonDetail) -> Unit) {
    val gens = listOf(
        "Kanto" to (0 to 151),
        "Johto" to (151 to 100),
        "Hoenn" to (251 to 135),
        "Sinnoh" to (386 to 107),
        "Unova" to (493 to 156),
        "Kalos" to (649 to 72),
        "Alola" to (721 to 88),
        "Galar" to (809 to 89)
    )

    Column {
        Box(Modifier.fillMaxWidth().background(Color(0xFFE3350D)).padding(16.dp)) {
            Text("Pokédex Lab", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        LazyRow(contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(gens.size) { index ->
                val (nombre, rango) = gens[index]
                FilterChip(
                    // AQUÍ LA SOLUCIÓN: Compara el índice actual con el guardado en el VM
                    selected = vm.generacionSeleccionada == index,
                    onClick = { vm.cargarGeneracion(rango.first, rango.second, index) },
                    label = { Text(nombre) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color.White,
                        selectedLabelColor = Color(0xFFE3350D)
                    )
                )
            }
        }

        if (vm.cargandoPokemon) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = Color(0xFFE3350D)) }
        } else {
            LazyVerticalGrid(columns = GridCells.Fixed(2), contentPadding = PaddingValues(8.dp)) {
                items(vm.pokemonList.size) { index ->
                    val pokemon = vm.pokemonList[index]
                    PokemonCard(pokemon, onPokemonClick)
                }
            }
        }
    }
}

@Composable
fun PokemonCard(p: PokemonDetail, onClick: (PokemonDetail) -> Unit) {
    Card(
        modifier = Modifier.padding(6.dp).fillMaxWidth().clickable { onClick(p) },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2C))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = p.sprites.other.officialArtwork.frontDefault,
                contentDescription = p.name,
                modifier = Modifier.size(100.dp)
            )
            Text(p.name.uppercase(), color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text("#${p.id.toString().padStart(3, '0')}", color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetallePokemon(p: PokemonDetail, onBack: () -> Unit) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212)) // Un fondo oscuro queda genial con el rojo
    ) {
        TopAppBar(
            title = { Text(p.name.uppercase(), color = Color.White, fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFE3350D))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState) // <--- ESTO HACE QUE PUEDAS BAJAR
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Imagen del Pokémon
            AsyncImage(
                model = p.sprites.other.officialArtwork.frontDefault,
                contentDescription = p.name,
                modifier = Modifier
                    .size(250.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2C2C2C))
                    .padding(16.dp)
            )

            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                InfoColumn(label = "PESO", value = "${p.weight / 10.0} kg")
                InfoColumn(label = "ALTURA", value = "${p.height / 10.0} m")
            }

            Spacer(Modifier.height(24.dp))

            // Tipos
            Text("TIPOS", color = Color.Gray, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                p.types.forEach { t ->
                    Surface(
                        color = Color(0xFFE3350D),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = t.type.name.uppercase(),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            Text(
                "ESTADÍSTICAS BASE",
                color = Color.Gray,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(Modifier.height(12.dp))

            p.stats.forEach { s ->
                StatRow(name = s.stat.name, value = s.baseStat)
            }

            Spacer(Modifier.height(32.dp))

            Text(
                "HABILIDADES",
                color = Color.Gray,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            Text(
                text = p.abilities.joinToString { it.ability.name.replaceFirstChar { char -> char.uppercase() } },
                color = Color.White,
                fontSize = 16.sp,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}


@Composable
fun InfoColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color.Gray, fontSize = 12.sp)
        Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun StatRow(name: String, value: Int) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name.uppercase().replace("-", " "),
            color = Color.White,
            modifier = Modifier.weight(1.2f),
            fontSize = 11.sp
        )
        LinearProgressIndicator(
            progress = { value / 255f },
            modifier = Modifier.weight(2f).height(10.dp).clip(CircleShape),
            color = if (value > 90) Color.Green else if (value > 50) Color.Yellow else Color.Red,
            trackColor = Color.DarkGray
        )
        Text(
            text = value.toString(),
            color = Color.White,
            modifier = Modifier.weight(0.4f),
            textAlign = TextAlign.End,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PantallaItems(vm: PokeViewModel) {
    Column {
        Box(Modifier.fillMaxWidth().background(Color(0xFFE3350D)).padding(16.dp)) {
            Text("Mochila", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        if (vm.cargandoItems) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(vm.itemList, key = { it.id }) { item ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2C)), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            // Actualizado para usar las nuevas variables de PokeNetwork
                            AsyncImage(model = item.sprites.defaultSprite, contentDescription = null, modifier = Modifier.size(50.dp))
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(item.name.uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                                Text("Costo: ¥${item.cost}", color = Color.Yellow, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaRegiones(vm: PokeViewModel) {
    Column {
        Box(Modifier.fillMaxWidth().background(Color(0xFFE3350D)).padding(16.dp)) {
            Text("Regiones Pokémon", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(vm.regiones) { region ->
                Card(colors = CardDefaults.cardColors(containerColor = Color(region.color)), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text(region.nombre, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(region.descripcion, color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
        }
    }
}