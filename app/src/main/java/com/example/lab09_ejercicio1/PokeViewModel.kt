package com.example.lab09_ejercicio1

import android.util.Log
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class PokeViewModel : ViewModel() {
    var pokemonList = mutableStateListOf<PokemonDetail>()
    var itemList = mutableStateListOf<ItemDetail>()

    var regiones = listOf(
        RegionLocal("Kanto", "Donde todo empezó. 151 Pokémon.", 0xFF2E7D32),
        RegionLocal("Johto", "Tradición y el Monte Silver.", 0xFF1565C0),
        RegionLocal("Hoenn", "Tierra de agua y volcanes.", 0xFFC62828),
        RegionLocal("Sinnoh", "Mitos y leyendas del origen.", 0xFF3F51B5),
        RegionLocal("Unova", "Paisajes modernos e industriales.", 0xFF607D8B),
        RegionLocal("Kalos", "Elegancia y Megaevolución.", 0xFFE91E63),
        RegionLocal("Alola", "Paraíso tropical y Formas Alola.", 0xFFFF9800),
        RegionLocal("Galar", "Inspirada en Reino Unido y Dynamax.", 0xFF673AB7)
    )

    var cargandoPokemon by mutableStateOf(false)
    var cargandoItems by mutableStateOf(false)

    var generacionSeleccionada by mutableStateOf(0)
        private set

    init {
        cargarGeneracion(0, 151, 0)
        cargarItems()
    }

    fun cargarGeneracion(offset: Int, limit: Int, indice: Int) {
        generacionSeleccionada = indice // Ahora 'indice' sí existe aquí

        viewModelScope.launch {
            cargandoPokemon = true
            try {
                val listResponse = RetrofitClient.api.getPokemonList(offset, limit)
                val nuevosPokemon = mutableListOf<PokemonDetail>()

                listResponse.results.forEach { resource ->
                    val detail = RetrofitClient.api.getPokemonDetail(resource.name)
                    nuevosPokemon.add(detail)
                }

                pokemonList.clear()
                pokemonList.addAll(nuevosPokemon)
            } catch (e: Exception) {
                Log.e("API_ERROR", "Error", e)
            } finally {
                cargandoPokemon = false
            }
        }
    }

    private fun cargarItems() {
        viewModelScope.launch {
            cargandoItems = true
            try {
                val listResponse = RetrofitClient.api.getItemList(30)
                listResponse.results.forEach { resource ->
                    val detail = RetrofitClient.api.getItemDetail(resource.name)
                    itemList.add(detail)
                }
            } catch (e: Exception) {
                Log.e("API_ERROR", "Error cargando Items", e)
            } finally {
                cargandoItems = false
            }
        }
    }
}