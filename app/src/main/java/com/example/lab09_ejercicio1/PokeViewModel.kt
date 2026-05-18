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
        RegionLocal("Kanto", "La región original. Hogar del Profesor Oak y los primeros 151 Pokémon.", 0xFF2E7D32),
        RegionLocal("Johto", "Región vecina de Kanto. Famosa por la Torre Campana.", 0xFF1565C0),
        RegionLocal("Hoenn", "Una región con abundante agua y climas extremos.", 0xFFC62828)
    )

    var cargandoPokemon by mutableStateOf(false)
    var cargandoItems by mutableStateOf(false)

    // Cargamos Gen 1 por defecto al iniciar
    init {
        cargarGeneracion(0, 151)
        cargarItems()
    }

    fun cargarGeneracion(offset: Int, limit: Int) {
        viewModelScope.launch {
            cargandoPokemon = true
            try {
                val listResponse = RetrofitClient.api.getPokemonList(offset, limit)
                val nuevosPokemon = mutableListOf<PokemonDetail>() // Lista temporal

                listResponse.results.forEach { resource ->
                    val detail = RetrofitClient.api.getPokemonDetail(resource.name)
                    nuevosPokemon.add(detail)
                }

                pokemonList.clear()
                pokemonList.addAll(nuevosPokemon) // Actualización atómica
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
                val listResponse = RetrofitClient.api.getItemList(30) // Traemos 30 items
                listResponse.results.forEach { resource ->
                    val detail = RetrofitClient.api.getItemDetail(resource.name)
                    itemList.add(detail)
                }
            } catch (e: Exception) { Log.e("API_ERROR", "Error cargando Items", e) }
            finally { cargandoItems = false }
        }
    }
}