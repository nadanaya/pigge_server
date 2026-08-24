// app/src/main/java/com/friends/pigge/network/AnalyzeResponse.kt

package com.friends.pigge.network

import com.google.gson.annotations.SerializedName

/**
 * 서버의 '/analyze' 엔드포인트에서 받는 응답을 위한 데이터 클래스입니다.
 *
 * @property text 서버가 생성한 분석 텍스트
 */
data class AnalyzeResponse(
    @SerializedName("text")
    val text: String
)
