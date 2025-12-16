package com.example.foodmate.ui.screens

import android.app.Activity.RESULT_OK
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.foodmate.model.FoodRecognition
import androidx.compose.foundation.clickable
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException



import kotlinx.coroutines.*

import okhttp3.*



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodRecognitionScreen(
    recognitions: List<FoodRecognition>,
    imageUrl: String,
    onServerSend: () -> Unit,
    onConfirm: () -> Unit
) {
    val bottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = false
    )
    val scope = rememberCoroutineScope()
    var sheetData by remember {
        mutableStateOf<FoodRecognition?>(null)
    }

    fun showBottomSheet(food: FoodRecognition) {
        sheetData = food
        scope.launch {
            bottomSheetState.show()
        }
    }

    val hideBottomSheet: () -> Unit = {
        scope.launch {
            bottomSheetState.hide()
            sheetData = null // 닫을 때 데이터 초기화
        }
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FF))
            .padding(40.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 제목
        Text("음식 인식 결과", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        // 인식된 이미지
        if (imageUrl.isNotEmpty()) {
            Image(
                painter = rememberAsyncImagePainter(imageUrl),
                contentDescription = null,
                modifier = Modifier
                    .size(250.dp)
                    .background(Color.White, RoundedCornerShape(12.dp))
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 인식된 음식 Top 3
        Text("인식된 음식 (Top 3)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        recognitions.take(3).forEachIndexed { index, food ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showBottomSheet(food) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("#${index + 1} ${food.name}", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = food.confidence.toFloat(),
                            modifier = Modifier
                                .width(200.dp)
                                .height(6.dp),
                            color = Color(0xFF222222),
                            trackColor = Color(0xFFE0E0E0)
                        )
                    }

                    Text(
                        text = "${(food.confidence * 100).toInt()}%",
                        fontSize = 14.sp
                    )

                    Text("${food.calories} kcal", fontSize = 14.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 안내문구 + 서버전송 버튼
        Text(
            "인식 결과가 정확하지 않나요? 서버로 전송하여 재인식을 요청할 수 있습니다.",
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onServerSend,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(45.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("📤 서버로 전송", color = Color.Black)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onConfirm,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
        ) {
            Text("밥 먹이기", color = Color.White, fontSize = 16.sp)
        }
    }

    // 음식 성분 바텀 시트
    if (sheetData != null) {
        val food = sheetData!!

        ModalBottomSheet(
            onDismissRequest = hideBottomSheet,
            sheetState = bottomSheetState,
        ) {
            Column(modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "음식 영양 성분",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = "(기준: 100g)",
                        fontSize = 14.sp,  // 폰트 크기 작게 설정
                        fontWeight = FontWeight.Normal
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF0FF)),
                    shape = MaterialTheme.shapes.medium,
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                            Text("이름: ${food.name}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF444444))
                            Text("칼로리: ${food.calories} kcal", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF444444))
                            Text("나트륨: ${food.sodium} mg", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF444444))
                            Text("탄수화물: ${food.carbs} g", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF444444))
                            Text("단백질: ${food.protein} g", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF444444))
                            Text("지방: ${food.fat} g", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF444444))
                            Text("당류: ${food.sugar} g", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF444444))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                // 닫기 버튼
                Button(
                    onClick = hideBottomSheet,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black
                    )
                ) {
                    Text("닫기", fontSize = 16.sp, color = Color.White)
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

}
