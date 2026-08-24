# Pigge (피기) — Android Client

개인 가계부 서비스 Pigge의 네이티브 Android 클라이언트입니다. 백엔드는
[pigge_server](https://github.com/nadanaya/pigge_server) (Spring Boot)이며, 이 앱은
Retrofit으로 해당 API를 호출해 화면을 구성합니다.

## 화면 구성

- **로그인 / 회원가입** — 닉네임, 이름, 생년월일, 이메일 기반 회원가입 흐름
- **홈** — 월별 잔액, 이번 달 수입/지출 합계, 거래 내역 목록 (이전/다음 달 이동)
- **거래 추가/수정** — 입금·출금 메모와 함께 거래 저장
- **AI 소비 분석** — 월별 소비 패턴을 요약하고, 사용자가 직접 질문하면 응답하는 채팅형 리포트

## 아키텍처

- **UI**: Fragment + Navigation Component, ViewBinding
- **네트워크**: Retrofit + OkHttp로 Pigge Server REST API 호출 (`network/AppApi.kt`)
- **로컬 저장**: Room (사용자, 거래 로그, 채팅 메시지, 저축 데이터)
- **AI 연동**: `ai/SpendingAiEngine.kt`, `ai/AiCommentGenerator.kt`에서 소비 패턴을 분류하고
  코멘트를 생성 (`ai/SpendingClassifier.kt`, `ai/SpendingFeatures.kt`)
- **빌드**: API 키(OpenAI, Botpress)는 `local.properties`에서 읽어 `BuildConfig`로 주입하고,
  `local.properties` 자체는 git에서 제외됩니다.

## 기술 스택

Kotlin · Android (minSdk 24, targetSdk/compileSdk 34) · Fragment/Navigation · Room ·
Retrofit/OkHttp · ViewModel/LiveData

## 참고

- 화면 캡처에 나오는 잔액·거래 금액은 로컬 개발/테스트 중 입력한 더미 데이터입니다.
- 서버 기본 접속 주소는 Android 에뮬레이터 기준 `http://10.0.2.2:4000/`으로 설정되어 있습니다
  (`network/RetrofitClient.kt`). 실제 기기에서 테스트하려면 로컬 네트워크 IP로 교체가 필요합니다.
