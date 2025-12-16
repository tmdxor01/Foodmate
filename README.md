# Foodmate
## 졸업프로젝트
## 온디바이스 AI 음식 인식 모델 + 펫 성장 앱
FoodMate는 온디바이스 음식 인식 모델을 테스트하고 학습 성능을 검증하기 위해 개발된 앱입니다.
사용자가 업로드한 음식을 모델이 인식하면 칼로리, 나트륨, 탄수화물 등의 영양 정보를 기반으로 가상의 펫을 먹여 성장시키는 기능을 제공합니다.

## 개발 환경
- Android Studio
- Kotlin

## 주요 코드
- app/src/main/java/com/example/foodmate
### MainActivity.kt
- 앱 실행 시 첫 화면을 설정하고 네비게이션을 관리
- assets에서 TFLite 모델을 로드
- 이미지 선택
- 권한 처리
- UI 화면 전환: PetSelectionScreen → MainScreen → FoodRecognitionScreen
### 펫 선택 화면
- 첫번째 화면으로 4개 펫의 선택지가 주어짐
- 펫 작명 기능
- ui/screens/PetSelectionScreen.kt
### 메인 화면
- 두번째 화면으로 선택한 펫의 이미지와 펫의 현재 포만감, 경험치를 제공한다.
- 펫 애니메이션 기능
- 펫 피드백 기능
- 포만감, 경험치 바 애니메이션 기능
- 레벨업 기능
- 모델 업데이트 기능(서버 통신)
- ui/screens/PetSelectionScreen.kt
### 음식 인식 결과 화면
- 세번째 화면으로 음식 인식 Top3 결과를 보여줌
- 음식 성분 정보 기능
- 이미지 업로드 기능(서버 통신)
- ui/screens/FoodRecognitionScreen.kt
### FoodMateViewModel.kt
- 앱 내 펫 상태와 음식 인식 데이터를 관리하고, TFLite 모델로 음식 예측 및 피드백을 제공하는 핵심 로직 뷰모델
- 이미지 전처리 및 모델 실행
- 음식 인식 처리 및 음식 정보 매핑
- 펫 상태 관리
- 펫 피드백 생성
- viewmodel/FoodMateViewModel.kt

## 실행 화면
<p align="center">
  <img src="https://github.com/user-attachments/assets/ceff802a-8746-406c-b4d2-3585f1d0b67c" width="200" style="margin:5px;" />
  <img src="https://github.com/user-attachments/assets/024dd29e-fad3-4a3f-a22f-3d78289fe937" width="200" style="margin:5px;" />
  <img src="https://github.com/user-attachments/assets/95bc07f0-761e-4b77-9f0a-4f03badbfa65" width="200" style="margin:5px;" />
  <img src="https://github.com/user-attachments/assets/f259351d-cdcd-4cae-acce-29cae4525339" width="200" style="margin:5px;" />
</p>

<p align="center">
  <img src="https://github.com/user-attachments/assets/28473d06-067b-49b3-897e-385795fd4c63" width="200" style="margin:5px;" />
  <img src="https://github.com/user-attachments/assets/19292159-e0c7-4b30-9c3f-f618705caa7d" width="200" style="margin:5px;" />
  <img src="https://github.com/user-attachments/assets/92df0e01-be15-4ace-b316-6c19543d7cb8" width="200" style="margin:5px;" />
  <img src="https://github.com/user-attachments/assets/78934415-24e3-4e8b-ad8c-876c0cf4fa5d" width="200" style="margin:5px;" />
</p>
