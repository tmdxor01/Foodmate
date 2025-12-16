package com.example.foodmate.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Brush

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.foodmate.R

object FoodMateColors {
    val Background = Color(0xFFFFFFFF)
    val Primary = Color(0xFF6C63FF)
    val Secondary = Color(0xFFF3F4F6)
    val Success = Color(0xFF10B981)
    val Danger = Color(0xFFEF4444)

    val Purple100 = Color(0xFFE9D8FD) // 연한 보라색
    val Pink100 = Color(0xFFFBCFE8) // 연한 분홍색
    val White = Color(0xFFFFFFFF) // 흰색
    val Gray = Color(0xFF4B5563) // 중간 회색
    val Black = Color(0xFF000000)

}

val NotoSansKR = FontFamily(
    Font(R.font.notosans_kr_regular), // regular 스타일
    Font(R.font.notosans_kr_semibold, FontWeight.Bold) // bold 스타일
)

object FoodMateTypography {
    val H1 = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, fontFamily = NotoSansKR)
    val H2 = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Medium, fontFamily = NotoSansKR)
    val Body = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontFamily = NotoSansKR)
    val Button = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium, fontFamily = NotoSansKR)
}

@Composable
fun FoodMateTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = FoodMateColors.Primary,
            background = FoodMateColors.Background
        ),
        typography = Typography(
            headlineLarge = FoodMateTypography.H1,
            headlineMedium = FoodMateTypography.H2,
            bodyLarge = FoodMateTypography.Body,
        ),
        content = content
    )
}
