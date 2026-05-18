package com.example.lab09_ejercicio1

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// --- MODELOS DE DATOS ---
data class PokeListResponse(val results: List<NamedApiResource>)
data class NamedApiResource(val name: String, val url: String)

data class PokemonDetail(
    val id: Int,
    val name: String,
    val weight: Int,
    val height: Int,
    val sprites: Sprites,
    val types: List<TypeSlot>
)
data class Sprites(val other: OtherSprites)
data class OtherSprites(val official_artwork: OfficialArtwork) {
    // SerializedName evita errores si la API usa guiones
    @com.google.gson.annotations.SerializedName("official-artwork")
    val artwork: OfficialArtwork get() = official_artwork
}
data class OfficialArtwork(val front_default: String?)
data class TypeSlot(val type: NamedApiResource)

data class ItemDetail(
    val id: Int,
    val name: String,
    val cost: Int,
    val sprites: ItemSprites
)
data class ItemSprites(val default: String?)

data class RegionLocal(
    val nombre: String,
    val descripcion: String,
    val color: Long
)

// --- INTERFAZ DE API ---
interface PokeApi {
    @GET("pokemon")
    suspend fun getPokemonList(@Query("offset") offset: Int, @Query("limit") limit: Int): PokeListResponse

    @GET("pokemon/{name}")
    suspend fun getPokemonDetail(@Path("name") name: String): PokemonDetail

    @GET("item")
    suspend fun getItemList(@Query("limit") limit: Int): PokeListResponse

    @GET("item/{name}")
    suspend fun getItemDetail(@Path("name") name: String): ItemDetail
}

// --- CLIENTE RETROFIT ---
object RetrofitClient {
    val api: PokeApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://pokeapi.co/api/v2/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PokeApi::class.java)
    }
}