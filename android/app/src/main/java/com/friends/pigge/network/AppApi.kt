package com.friends.pigge.network

// import androidx.room.Query // Room의 Query는 Retrofit과 관련 없으므로 삭제합니다.
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query // Retrofit의 Query를 import 해야 합니다.
import com.friends.pigge.network.MonthlySummaryResponse // import 추가

data class BalanceResponse(
    val balance: Long
)
// API 명세가 완벽하게 정리된 최종본
interface AppApi {

    /**
     * 새로운 거래 내역을 서버에 저장하는 API
     * @POST /api/transactions
     */
    @POST("api/transactions")
    fun saveTransaction(@Body body: TransactionRequest): Call<Void>

    @POST("api/transactions/with-ai") // ❗️새로운 서버 API 경로
    fun saveTransactionWithAi(@Body body: TransactionRequest): Call<MonthlySummaryResponse>


    @GET("api/transactions/balance/{userEmail}")
    fun getTotalBalance(@Path("userEmail") userEmail: String): Call<BalanceResponse>

    /**
     * 특정 사용자의 '모든' 거래 내역을 서버에서 조회하는 API
     * @GET /api/transactions/{userEmail}
     */
    @GET("api/transactions/{userEmail}")
    fun getTransactions(@Path("userEmail") userEmail: String): Call<List<Transaction>>

    /**
     * 특정 사용자의 '월별' 거래 내역을 서버에서 조회하는 API
     * 예: /api/transactions/month?userEmail=test@test.com&year=2025&month=12
     * @GET /api/transactions/month
     */
    // 1. 월별 조회 API의 올바른 경로로 수정합니다.

    @GET("api/transactions/month")
    fun getMonthlyTransactions(
        @Query("userEmail") userEmail: String,
        @Query("year") year: Int,
        @Query("month") month: Int
    ): Call<List<Transaction>>

    @GET("api/transactions/month/summary")
    fun getMonthlySummary(
        @Query("userEmail") userEmail: String,
        @Query("year") year: Int,
        @Query("month") month: Int
    ): Call<MonthlySummaryResponse>

    /**
     * AI와 자유롭게 대화하는 채팅 API (Ollama 기반 실제 LLM 응답)
     */
    @POST("api/ai/chat")
    fun chat(@Body body: ChatRequest): Call<ChatResponse>

    // ===== 앱 후기 =====

    @POST("api/reviews")
    fun postReview(@Body body: ReviewRequest): Call<Review>

    @GET("api/reviews")
    fun getReviews(): Call<List<Review>>

    // ===== 커뮤니티 =====

    @POST("api/community/posts")
    fun postCommunityPost(@Body body: CommunityPostRequest): Call<CommunityPost>

    @GET("api/community/posts")
    fun getCommunityPosts(): Call<List<CommunityPost>>

    @POST("api/community/posts/{postId}/comments")
    fun postComment(@Path("postId") postId: Int, @Body body: CommunityCommentRequest): Call<CommunityComment>

    @GET("api/community/posts/{postId}/comments")
    fun getComments(@Path("postId") postId: Int): Call<List<CommunityComment>>

}


