package com.example.foodmate.ui.screens

import android.widget.Button
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.foodmate.R
import com.example.foodmate.model.Pet
import com.example.foodmate.ui.theme.FoodMateColors

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.clip
import com.example.foodmate.viewmodel.FoodMateViewModel
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.ui.unit.Dp
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateValue
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.style.TextAlign

@Composable
fun MainScreen(pet: Pet, viewModel: FoodMateViewModel, onFeedClick: () -> Unit, onDownloadModel: () -> Unit,) {


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FF))
            .padding(top = 80.dp, start = 40.dp, end = 40.dp, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 상단 카드 (펫 이미지, 이름, 레벨)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .shadow(elevation = 4.dp, shape = RoundedCornerShape(20.dp))
                .background(Color.White, shape = RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                val infiniteTransition = rememberInfiniteTransition(label = "PetAnimationTransition")

                val animatedOffsetY by infiniteTransition.animateValue(
                    initialValue = 0.dp,          // 시작 위치 (0dp)
                    targetValue = -50.dp,         // 목표 위치 (-50dp)
                    typeConverter = Dp.VectorConverter,
                    animationSpec = infiniteRepeatable(
                        animation = tween(
                            durationMillis = 150,
                            easing = FastOutSlowInEasing
                        ),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "PetAnimatedOffset"
                )

                val animatedRotationZ by infiniteTransition.animateFloat(
                    initialValue = -5f,       // 시작 각도: 왼쪽으로 5도 기울임
                    targetValue = 5f,         // 목표 각도: 오른쪽으로 5도 기울임
                    animationSpec = infiniteRepeatable(
                        animation = tween(
                            durationMillis = 100, // 좌우로 빠르게 흔들림 (0.1초)
                            easing = FastOutSlowInEasing
                        ),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "PetAnimatedRotation"
                )


                val finalOffsetY = if (viewModel.isPetAnimating) animatedOffsetY else 0.dp
                val finalRotationZ = if (viewModel.isPetAnimating) animatedRotationZ else 0f

                Icon(
                    painter = painterResource(id = pet.iconResId),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(250.dp).padding(top = 10.dp, bottom = 30.dp).rotate(finalRotationZ).offset(y = finalOffsetY)
                )
                Text("${pet.name}", fontSize = 16.sp, color = Color.Gray)
                Text("Level ${pet.level}", fontSize = 16.sp, color = Color.Gray)
                Text(pet.Myname, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            viewModel.petFeedbackMessage?.let { message ->
                Card(
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .widthIn(min = 150.dp, max = 280.dp)
                        .heightIn(min = 50.dp)
                        .offset(y = (-15).dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F7FA)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Text(
                        text = message,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        textAlign = TextAlign.Center,
                        color = Color.Black,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 포만감 / 경험치 카드
        Card(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {

            Column(
                modifier = Modifier.padding(top = 16.dp, start = 24.dp, end = 24.dp, bottom = 20.dp)
            ) {



                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🍖 포만감", fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Text(
                        "${pet.fullness.toInt()} / 500",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))


                val fullnessPercentage = viewModel.currentUiFullness / 500f
                val animatedFullnessProgress by animateFloatAsState(
                    targetValue = fullnessPercentage,
                    animationSpec = tween(durationMillis = 1500),
                    label = "FullnessProgressAnimation"
                )

                LinearProgressIndicator(
                    progress = animatedFullnessProgress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = Color.Black,
                    trackColor = Color.LightGray
                )

                Spacer(modifier = Modifier.height(8.dp))


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⭐ 경험치", fontSize = 16.sp, modifier = Modifier.weight(1f))

                    Text(
                        "${viewModel.currentUiExp.toInt()%1000} / 1000",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                val currentExpInLevel = viewModel.currentUiExp %1000f
                val expPercentage = currentExpInLevel / 1000f
                val animatedProgress by animateFloatAsState(
                    targetValue = expPercentage,
                    animationSpec = tween(durationMillis = 1500),
                    label = "ExpProgressAnimation"
                )

                LinearProgressIndicator(
                    progress = animatedProgress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = Color(0xFFFFD700),
                    trackColor = Color.LightGray
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // 버튼
        Button(
            onClick = onFeedClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A3DA))
        ) {
            Text("📷 음식 인식", color = Color.White, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onDownloadModel,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
        ) {
            Text("🔄 모델 업데이트", color = Color.White, fontSize = 16.sp)
        }
    }
}
