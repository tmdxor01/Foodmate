package com.example.foodmate.model


import com.example.foodmate.R
import androidx.annotation.DrawableRes
import kotlin.times


data class Pet(
    val type: PetType,
    val name: String,
    val level: Int,
    val fullness: Float,
    val exp: Float,
    @DrawableRes val iconResId: Int,
    val Myname: String,
)

enum class PetType(val koreanName: String, @DrawableRes val iconResId: Int) {
    CAT("고양이", iconResId = R.drawable.free_icon_cat),
    DOG("강아지", iconResId = R.drawable.free_icon_dog),
    RABBIT("토끼", iconResId = R.drawable.free_icon_rabbit),
    CHICKEN("닭", iconResId = R.drawable.free_icon_chicken);

}

