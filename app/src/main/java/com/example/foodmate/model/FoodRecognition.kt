package com.example.foodmate.model

data class FoodRecognition(
    val name: String,
    val confidence: Float,
    val calories: Int, // 칼로리
    val sodium: Int, // 나트륨
    val carbs: Double, // 탄수화물
    val protein: Double, // 단백질
    val fat: Double, // 지방
    val sugar: Double, // 당류 mg
    val experience: Int
)
