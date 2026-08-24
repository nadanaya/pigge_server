package com.friends.pigge

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.friends.pigge.databinding.ActivityIntroBinding
import android.util.Log
class IntroActivity : AppCompatActivity() {

    // private val로 선언하여 불변성을 보장하고, by lazy를 사용해 처음 접근 시 초기화되도록 변경
    // 이렇게 하면 코드가 더 간결해지고, null 상태에 대한 걱정을 줄일 수 있습니다.
    private val binding by lazy { ActivityIntroBinding.inflate(layoutInflater) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // setContentView를 binding.root로 바로 설정
        setContentView(binding.root)

        Log.d("API_KEY_TEST", "KEY = ${BuildConfig.OPENAI_API_KEY}")
        // =================================================================

        // "시작하기" 버튼 클릭 시 MainActivity를 시작하고 현재 액티비티는 종료
        binding.btnStart.setOnClickListener {
            // Intent를 사용하여 다음에 시작할 액티비티를 지정
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            // finish()를 호출하여, 뒤로 가기 버튼을 눌러도 IntroActivity로 돌아오지 않도록 함
            finish()
        }
    }
}
