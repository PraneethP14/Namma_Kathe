package com.example.myapplication

import android.content.Context
import android.util.Log
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString

class HeroRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    fun getHeroes(): List<Hero> {
        return try {
            val jsonString = context.assets.open("heroes.json").bufferedReader().use { it.readText() }
            json.decodeFromString<List<Hero>>(jsonString)
        } catch (e: Exception) {
            Log.e("HeroRepository", "Error loading heroes.json", e)
            emptyList()
        }
    }
}
