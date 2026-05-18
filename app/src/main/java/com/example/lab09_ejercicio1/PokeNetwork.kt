package com.example.lab09_ejercicio1

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PokeApi {
    @GET("pokemon")
    suspend fun getPokemonList(
        @Query("offset") offset: Int,
        @Query("limit") limit: Int
    ): PokeListResponse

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


data class PokeListResponse(val results: List<NamedApiResource>)
data class NamedApiResource(val name: String, val url: String)

data class PokemonDetail(
    val id: Int,
    val name: String,
    val weight: Int,
    val height: Int,
    val sprites: Sprites,
    val types: List<TypeEntry>,
    val stats: List<StatEntry>,
    val abilities: List<AbilityEntry>
)

data class TypeEntry(
    val slot: Int,
    val type: NamedApiResource
)

data class StatEntry(
    @SerializedName("base_stat")
    val baseStat: Int,
    val stat: NamedApiResource
)

data class AbilityEntry(
    val ability: NamedApiResource,
    @SerializedName("is_hidden")
    val isHidden: Boolean
)

data class Sprites(val other: OtherSprites)

data class OtherSprites(
    @SerializedName("official-artwork")
    val officialArtwork: OfficialArtwork
)

data class OfficialArtwork(
    @SerializedName("front_default")
    val frontDefault: String?
)

data class ItemDetail(
    val id: Int,
    val name: String,
    val cost: Int,
    val sprites: ItemSprites
)

data class ItemSprites(
    @SerializedName("default")
    val defaultSprite: String?
)

data class RegionLocal(
    val nombre: String,
    val descripcion: String,
    val color: Long
)