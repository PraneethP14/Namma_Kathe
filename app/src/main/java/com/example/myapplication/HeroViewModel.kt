package com.example.myapplication

import android.app.Application
import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HeroViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = HeroRepository(application)
    private val sharedPrefs = application.getSharedPreferences("namma_kathey_prefs", Context.MODE_PRIVATE)
    
    private val _heroes = MutableStateFlow<List<Hero>>(emptyList())
    val heroes: StateFlow<List<Hero>> = _heroes.asStateFlow()

    private val _currentLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val _badges = MutableStateFlow<Set<String>>(emptySet())
    val badges: StateFlow<Set<String>> = _badges.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Pre-computed districts for performance
    val districts = _heroes.map { list ->
        list.groupBy { it.districtEn }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true
            val loadedHeroes = withContext(Dispatchers.IO) {
                repository.getHeroes()
            }
            _heroes.value = loadedHeroes
            _badges.value = sharedPrefs.getStringSet("badges", emptySet()) ?: emptySet()
            _isLoading.value = false
        }
    }

    fun toggleLanguage() {
        _currentLanguage.value = if (_currentLanguage.value == AppLanguage.ENGLISH) AppLanguage.KANNADA else AppLanguage.ENGLISH
    }

    fun addBadge(heroId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val newBadges = _badges.value + heroId
            _badges.value = newBadges
            sharedPrefs.edit().putStringSet("badges", newBadges).apply()
        }
    }
    
    fun getHeroesForDistrict(districtEn: String): List<Hero> {
        return _heroes.value.filter { it.districtEn == districtEn }
    }
}
