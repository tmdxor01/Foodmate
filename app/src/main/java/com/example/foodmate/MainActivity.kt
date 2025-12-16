package com.example.foodmate

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.widget.Button
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.foodmate.ui.screens.FoodRecognitionScreen
import com.example.foodmate.ui.screens.MainScreen
import com.example.foodmate.ui.screens.PetSelectionScreen
import com.example.foodmate.ui.theme.FoodMateTheme
import com.example.foodmate.viewmodel.FoodMateViewModel
import dagger.hilt.android.AndroidEntryPoint

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController

import android.graphics.BitmapFactory
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel



import androidx.activity.result.contract.ActivityResultContracts

import kotlinx.coroutines.*

import okhttp3.*


import android.content.Context
import android.util.Log
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.toString



import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: FoodMateViewModel by viewModels()
    private val REQUEST_CODE_READ_STORAGE = 100
    private lateinit var navController: NavController


    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            val tfliteModel = loadModelFile()
            viewModel.interpreter = Interpreter(tfliteModel)
            viewModel.initialize(this)
        } catch (e: Exception) {
        // 모델 로딩 실패
        }

        setContent {
            FoodMateTheme {
                val navHostController = rememberNavController()
                this.navController = navHostController
                NavHost(navHostController, startDestination = "selection") {
                    composable("selection") {
                        PetSelectionScreen(onSelect = { petType, petName ->
                            viewModel.selectPet(petType, petName)
                            navController.navigate("main")
                        })
                    }
                    composable("main") {
                        val context = LocalContext.current
                        val activity = context as? MainActivity
                        val currentViewModel = viewModel
                        MainScreen(
                            pet = viewModel.pet!!,
                            viewModel = currentViewModel,
                            onFeedClick = {
                                activity?.checkPermissionAndRunTestLogic(
                                    navController = navController,
                                    viewModel = currentViewModel
                                )
                            },
                            onDownloadModel={
                                downloadModelFromServer()
                            }
                        )
                    }
                    composable("foodRecognition") {
                        FoodRecognitionScreen(
                            recognitions = viewModel.recognitions,
                            imageUrl = viewModel.uploadedImage ?: "",
                            onServerSend = {
                                openSendImagePicker()
                                println("서버로 전송 요청")
                            },
                            onConfirm = {
                                viewModel.feedPetAndTriggerAnimation()
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }

    fun checkPermissionAndRunTestLogic(
        navController: NavController,
        viewModel: FoodMateViewModel
    ) {

        // Android 11 (R) 이상
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.data = Uri.parse("package:$packageName")
                startActivity(intent)
            } else {
                // 권한 있음
                openImagePicker()

            }
        }
        // Android 10 (Q) 이하
        else {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // 권한 요청 팝업 띄우기
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                    REQUEST_CODE_READ_STORAGE
                )
            } else {
                // 권한 있음
                openImagePicker()

            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == REQUEST_CODE_READ_STORAGE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // 권한 승인
                openImagePicker()

            } else {
                // 권한 거부
                Toast.makeText(this, "외부 저장소 접근 권한이 필요합니다.", Toast.LENGTH_LONG).show()
            }
        }
    }

    // imagePickerLauncher 정의
    private val imagePickerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val imageUri = result.data?.data
                imageUri?.let { uri ->
                    try {
                        viewModel.uploadedImage = uri.toString()

                        val bmp = BitmapFactory.decodeStream(contentResolver.openInputStream(uri))

                        // ViewModel로 예측 실행
                        bmp?.let { b ->
                            viewModel.runPredictionAndNavigate(
                                bitmap = b,
                                onComplete = {
                                    this.navController.navigate("foodRecognition")
                                }
                            )
                        }

                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }

    // openImagePicker 함수 구현
    fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        imagePickerLauncher.launch(intent)
    }


    // 모델 파일을 assets에서 로드
    private fun loadModelFile(): MappedByteBuffer {
        try {
            val fd = assets.openFd("food_mobilenet_model_10_29.tflite")
            val inputStream = FileInputStream(fd.fileDescriptor)
            val channel = inputStream.channel
            val startOffset = fd.startOffset
            val declaredLength = fd.declaredLength
            return channel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
        } catch (e: Exception) {
            throw RuntimeException("모델 파일 로드 실패", e)
        }
    }


    // 이미지 서버로 전송
    private val sendImagePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val imageUri = result.data?.data
            imageUri?.let {
                try {
                    val inputStream = contentResolver.openInputStream(it)
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    if (bitmap != null) {
                        uploadImageToServer(it)
                    } else {
                        Toast.makeText(this, "이미지 로딩 실패", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "이미지 디코딩 오류", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    private fun openSendImagePicker() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        sendImagePickerLauncher.launch(intent)
    }

    private fun uploadImageToServer(imageUri: Uri) {
        val contentResolver = contentResolver

        try {
            // 서버 URL
            val actualIpAddress = "192.168.0.4" // 실제 pc ip
            val url = "http://${actualIpAddress}:5000/upload_image"

            // 컴퓨터에서 테스트할 때
            // val url = "http://10.0.2.2:5000/upload_image"

            val inputStream = contentResolver.openInputStream(imageUri) ?: return

            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "image", "uploaded_image.jpg",
                    inputStream.use { inputStream ->
                        inputStream.readBytes().toRequestBody("image/jpeg".toMediaTypeOrNull())
                    }
                )
                .build()

            // 요청 준비
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            // 비동기 요청 실행
            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread {
                        Log.e("ImageUploadError", "이미지 업로드 실패: ${e.message}", e)
                        Toast.makeText(applicationContext, "이미지 업로드 실패: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    if (response.isSuccessful) {
                        runOnUiThread {
                            Toast.makeText(applicationContext, "이미지 업로드 성공", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        runOnUiThread {
                            Toast.makeText(applicationContext, "이미지 업로드 실패", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            runOnUiThread {
                Toast.makeText(applicationContext, "이미지 처리 오류", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 서버에서 모델 다운 - 실제 폰에서 실행해야 잘 작동됨
    private fun downloadModelFromServer() {

        val actualIpAddress = "192.168.0.4" // 실제 pc ip
        val modelUrl = "http://${actualIpAddress}:5000/get_model"

        // 컴퓨터에서 테스트할 때
        // val modelUrl = "http://10.0.2.2:5000/get_model"

        // 다운로드 시작
        val request = Request.Builder().url(modelUrl).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(applicationContext, "모델 다운로드 실패: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (response.isSuccessful) {

                        val downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                        val file = File(downloadDir, "downloaded_model.tflite")

                        try {

                            response.body?.byteStream()?.use { inputStream ->
                                FileOutputStream(file).use { outputStream ->
                                    val buffer = ByteArray(8192)  // 버퍼 크기 설정 (8KB)
                                    var bytesRead: Int

                                    // 파일을 스트리밍 방식으로 읽고 씀
                                    while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                                        outputStream.write(buffer, 0, bytesRead)
                                    }
                                }
                            }

                            runOnUiThread {
                                Toast.makeText(applicationContext, "모델 다운로드 완료", Toast.LENGTH_SHORT).show()
                            }

                        } catch (e: IOException) {
                            e.printStackTrace()
                            runOnUiThread {
                                Toast.makeText(applicationContext, "파일 저장 실패: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        runOnUiThread {
                            Toast.makeText(applicationContext, "모델 다운로드 실패: 서버 오류", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        })
    }




}



