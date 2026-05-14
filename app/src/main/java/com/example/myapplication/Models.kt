package com.example.myapplication

import kotlinx.serialization.Serializable

@Serializable
data class Hero(
    val id: String,
    val nameEn: String,
    val nameKn: String,
    val districtEn: String,
    val districtKn: String,
    val stories: List<StoryPage>,
    val quiz: List<QuizQuestion>,
    val statueLocation: String
)

@Serializable
data class StoryPage(
    val textEn: String,
    val textKn: String,
    val image: String
)

@Serializable
data class QuizQuestion(
    val questionEn: String,
    val questionKn: String,
    val optionsEn: List<String>,
    val optionsKn: List<String>,
    val correctAnswerIndex: Int
)

enum class AppLanguage {
    ENGLISH, KANNADA
}
