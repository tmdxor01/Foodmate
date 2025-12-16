package com.example.foodmate.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.foodmate.model.FoodRecognition
import com.example.foodmate.model.Pet
import com.example.foodmate.model.PetType

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.tensorflow.lite.Interpreter
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.Executors

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.lifecycle.viewModelScope

import android.util.Log
import org.json.JSONObject

import org.json.JSONArray
import java.io.InputStream
import java.io.InputStreamReader
import kotlinx.coroutines.delay
import kotlinx.coroutines.CoroutineScope


private const val MAX_CALORIE_THRESHOLD = 350f
private const val MAX_SODIUM_THRESHOLD = 300f
private const val MAX_CARBS_THRESHOLD = 40f
private const val MAX_SUGAR_THRESHOLD = 20f

class FoodMateViewModel : ViewModel() {

    var pet by mutableStateOf<Pet?>(null)
        private set
    var recognitions by mutableStateOf(listOf<FoodRecognition>())
        private set
    var uploadedImage: String? = null
    lateinit var interpreter: Interpreter
    private lateinit var classNames: Map<Int, String>
    private lateinit var foodInfoList: List<FoodInfo>
    data class FoodInfo(val name: String, val calories: Int, val sodium: Int, val carbs: Double, val protein: Double, val fat: Double, val sugar: Double, val experiencePoints: Int)


    var currentUiExp by mutableStateOf(0f)
    var currentUiFullness by mutableStateOf(0f)

    var isPetAnimating by mutableStateOf(false)

    var petFeedbackMessage by mutableStateOf<String?>(null)
        private set

    fun selectPet(type: PetType, petName: String) {
        pet = Pet(type, name = type.koreanName, level = 1, fullness = 0f, exp = 0f, iconResId = type.iconResId, Myname = petName)
    }


    // 음식 인식 후 포만감 및 경험치 변화, 애니메이션 적용
    fun feedPetAndTriggerAnimation() {

        val recognition = recognitions.firstOrNull()

        if (recognition != null) {
            generateFeedbackMessage(recognition)
            val foodCalories = recognition.calories

            val expGained = 500f

            pet?.let { currentPet ->

                pet = currentPet.copy(
                    fullness = currentPet.fullness + foodCalories.toFloat(),
                    level = ((currentPet.exp + expGained) / 1000).toInt() + 1,
                    exp = currentPet.exp + expGained,
                )

                isPetAnimating = true

                viewModelScope.launch {
                    delay(500) // 화면 전환 시간
                    currentUiFullness = pet!!.fullness
                    currentUiExp = pet!!.exp

                    delay(1500)
                    isPetAnimating = false // 펫 움직임 멈춤

                    delay(3500)
                    petFeedbackMessage = null // 말풍선 멈춤

                }
            }
        } else {
            // 인식이 없을 경우의 기본 메시지 처리
            petFeedbackMessage = "음식 인식이 제대로 안 되었어요. 다시 시도해 주세요!"
        }
    }

    // 펫 피드백
    private fun generateFeedbackMessage(recognition: FoodRecognition) {

        val highComponents = mutableListOf<String>()

        // 칼로리 체크
        if (recognition.calories >= MAX_CALORIE_THRESHOLD) {
            highComponents.add("칼로리(${recognition.calories}kcal)")
        }
        // 나트륨 체크
        if (recognition.sodium >= MAX_SODIUM_THRESHOLD) {
            highComponents.add("나트륨(${recognition.sodium}mg)")
        }
        // 탄수화물 체크
        if (recognition.carbs >= MAX_CARBS_THRESHOLD) {
            highComponents.add("탄수화물(${recognition.carbs}g)")
        }
        // 당류 체크
        if (recognition.sugar >= MAX_SUGAR_THRESHOLD) {
            highComponents.add("당류(${recognition.sugar}mg)")
        }

        // 피드백 메시지 결정
        petFeedbackMessage = if (highComponents.isNotEmpty()) {
            val componentList = highComponents.joinToString(", ")
            "주인님! 이 음식은 $componentList 성분이 너무 많아요. 조금만 드세요!"
        } else {
            "냠냠! 맛있고 영양가 있는 음식이네요! \n다음에도 잘 부탁드려요!"
        }
    }

    fun initialize(context: Context) {
        classNames = loadClassNames(context)
        foodInfoList  = getFoodInfoFromJson(context)
    }


    // 음식 정보 불러오기
    fun getFoodInfoFromJson(context: Context): List<FoodInfo> {
        try {
            val foodInfoList = mutableListOf<FoodInfo>()

            val inputStream = context.assets.open("food_data.json")
            val jsonString = InputStreamReader(inputStream).readText()
            val jsonArray = JSONArray(jsonString)

            for (i in 0 until jsonArray.length()) {
                val foodObject = jsonArray.getJSONObject(i)
                val foodName = foodObject.getString("food_name")
                val calories = foodObject.getInt("calories")
                val sodium = foodObject.getInt("sodium")
                val carbs = foodObject.getDouble("carbs")
                val protein = foodObject.getDouble("protein")
                val fat = foodObject.getDouble("fat")
                val sugar = foodObject.getDouble("sugar")

                val experiencePoints = 100 // 경헝치 계산 코드

                foodInfoList.add(FoodInfo(foodName, calories, sodium, carbs, protein, fat, sugar, experiencePoints))
            }

            return foodInfoList

        } catch (e: Exception) {
            throw RuntimeException("음식 정보 파일 로드 실패", e)
        }
    }

    fun estimateFoodInfo(foodName: String, foodInfoList: List<FoodInfo>, confidence: Float): FoodRecognition {
        val food = foodInfoList.find { it.name.equals(foodName, ignoreCase = true) }

        val result = food?.let {
            FoodRecognition(
                name = it.name,
                confidence = confidence,
                calories = it.calories,
                sodium = it.sodium,
                carbs = it.carbs,
                protein = it.protein,
                fat = it.fat,
                sugar = it.sugar,
                experience = it.experiencePoints
            )
        } ?: FoodRecognition(
                name = foodName,
                confidence = confidence,
                calories = 0,  // 기본값
                sodium = 0,     // 기본값
                carbs = 0.0,    // 기본값
                protein = 0.0,   // 기본값
                fat = 0.0,       // 기본값
                sugar = 0.0,     // 기본값
                experience = 0  // 기본값
        )
        return result
    }


    fun runPredictionAndNavigate(bitmap: Bitmap, onComplete: () -> Unit) = viewModelScope.launch(Dispatchers.IO) {
        try {

            // 전처리
            val inputBuffer = preprocessImage(bitmap)

            // 출력 버퍼 준비
            val outputSize = interpreter.getOutputTensor(0).shape()[1]
            val outputArray = Array(1) { FloatArray(outputSize) }

            // 모델 실행
            interpreter.run(inputBuffer, outputArray)

            // 결과 처리 및 상태 업데이트
            val top3 = getTop3Predictions(outputArray[0])
            recognitions = top3.map {
                val index = it.first
                val confidence = it.second
                estimateFoodInfo(classNames.getOrElse(index) { "Unknown" }, foodInfoList, confidence)
            }

            // 네비게이션 콜백 실행
            withContext(Dispatchers.Main) {
                onComplete()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("MainActivity", "TFLite 모델 로딩 실패", e)
        }
    }


    private fun preprocessImage(bitmap: Bitmap): ByteBuffer {
        val inputShape = interpreter.getInputTensor(0).shape()
        val inputSize = inputShape[1]

        val resized = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)

        val byteBuffer = ByteBuffer.allocateDirect(4 * 1 * inputSize * inputSize * 3)
        byteBuffer.order(ByteOrder.nativeOrder())

        val intValues = IntArray(inputSize * inputSize)
        resized.getPixels(intValues, 0, inputSize, 0, 0, inputSize, inputSize)

        for (pixelValue in intValues) {
            byteBuffer.putFloat(Color.red(pixelValue) / 255.0f)
            byteBuffer.putFloat(Color.green(pixelValue) / 255.0f)
            byteBuffer.putFloat(Color.blue(pixelValue) / 255.0f)
        }
        return byteBuffer
    }


    private fun getTop3Predictions(pred: FloatArray): List<Pair<Int, Float>> {
        val sorted = pred.indices.sortedByDescending { pred[it] }
        return sorted.take(3).map { it to pred[it] }
    }

    fun loadClassNames(context: Context, fileName: String = "class_names.json"): Map<Int, String> {
        val jsonStr = context.assets.open(fileName).bufferedReader().use { it.readText() }
        val obj = JSONObject(jsonStr)
        val map = mutableMapOf<Int, String>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            map[key.toInt()] = obj.getString(key)
        }
        return map
    }

    override fun onCleared() {
        super.onCleared()
        interpreter.close()
    }
}

