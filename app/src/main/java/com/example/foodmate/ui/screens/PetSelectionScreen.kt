package com.example.foodmate.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.foodmate.model.PetType
import com.example.foodmate.ui.theme.FoodMateColors
import com.example.foodmate.ui.theme.FoodMateTypography
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.shadow
import com.example.foodmate.R
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource



import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import android.widget.Button
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.*

@Composable
fun PetSelectionScreen(onSelect: (PetType, String) -> Unit) {

    var showNameDialog by remember { mutableStateOf(false) }

    var selectedPetType by remember { mutableStateOf<PetType?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FF))
            .padding(start = 30.dp, top = 200.dp, end = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,

    ) {
        // 제목
        Text(
            text = "펫을 선택하세요",
            style = FoodMateTypography.H1,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // 설명 텍스트
        Text(
            text = "매일 같이 식사할 친구를 골라주세요!",
            style = FoodMateTypography.Body,
            color = FoodMateColors.Gray,
            modifier = Modifier.padding(bottom = 50.dp)
        )

        // 펫 선택 그리드
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(25.dp),
            verticalArrangement = Arrangement.spacedBy(25.dp),
            contentPadding = PaddingValues(8.dp)
        ) {
            items(PetType.values()) { pet ->
                PetSelectionCard(pet = pet, onClick = {
                    selectedPetType = pet
                    showNameDialog = true
                })
            }
        }
    }
    if (showNameDialog && selectedPetType != null) {
        PetNamingDialog(
            petType = selectedPetType!!,
            onDismiss = {
                showNameDialog = false
                selectedPetType = null
            },
            onNameConfirmed = { name ->
                onSelect(selectedPetType!!, name)
                showNameDialog = false
                selectedPetType = null
            }
        )
    }
}



@Composable
fun PetSelectionCard(pet: PetType, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(20.dp)
            )
            .size(150.dp)
            .background(FoodMateColors.White, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(8.dp)
        ) {
            // 펫 이미지
            val iconResId = pet.iconResId
            Image(
                painter = painterResource(id = iconResId),


                modifier = Modifier
                    .size(100.dp)
                    .padding(top = 10.dp, bottom = 10.dp),

                contentDescription = "${pet.name} icon"
            )

            // 펫 이름
            Text(
                text = pet.koreanName,
                color = FoodMateColors.Black,
                fontSize = 20.sp
            )
        }
    }
}

@Composable
fun PetNamingDialog(
    petType: PetType,
    onDismiss: () -> Unit,
    onNameConfirmed: (String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            var petName by remember { mutableStateOf("") }

            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = petType.iconResId),
                    contentDescription = "${petType.koreanName} 아이콘",
                    modifier = Modifier.size(80.dp).padding(bottom = 16.dp)
                )

                Text(
                    text = "${petType.koreanName}의 이름을 지어주세요.",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // 이름 입력 TextField
                OutlinedTextField(
                    value = petName,
                    onValueChange = { petName = it },
                    label = { Text("펫 이름") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 완료 버튼
                Button(
                    onClick = {
                        if (petName.isNotBlank()) {
                            onNameConfirmed(petName.trim())
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = petName.isNotBlank()
                ) {
                    Text("선택 완료")
                }
            }
        }
    }
}