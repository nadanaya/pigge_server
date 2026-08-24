// app/src/main/java/com/friends/pigge/network/AnalysisLog.kt

package com.friends.pigge.network
import com.google.gson.annotations.SerializedName

/**
 * 서버에서 받아오는 분석 로그 데이터의 구조를 정의하는 데이터 클래스입니다.
 */
data class AnalysisLog(
    @SerializedName("id")
    val id: Long,

    @SerializedName("message")
    val message: String
)
