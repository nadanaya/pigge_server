// 1. 패키지 선언을 올바르게 유지합니다.
package com.friends.pigge

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.friends.pigge.data.db.AppDatabase
import com.friends.pigge.data.TransactionLog
import com.friends.pigge.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// 2. 주석을 모두 제거하고, 올바른 클래스 구조로 수정합니다.
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupJetpackNavigation()
        insertTestTransactionData()
    }

    private fun setupJetpackNavigation() {
        val host =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = host.navController
        binding.bottomNav.setupWithNavController(navController)
    }

    /**
     * 앱이 처음 실행될 때 데이터베이스에 테스트용 거래 기록을 한 건 저장합니다.
     */
    private fun insertTestTransactionData() {
        lifecycleScope.launch(Dispatchers.IO) {
            val dao = AppDatabase.getInstance(applicationContext).transactionDao()

            if (dao.getLogsCount() == 0) {
                val testLog = TransactionLog(
                    // id는 autoGenerate이므로 0으로 두거나 생략합니다.
                    userEmail = "test@example.com",
                    type = "입금",
                    amount = 100000,
                    category = "초기자본",
                    memo = "첫 입금 테스트",
                    date = "2024-05-22"
                )
                dao.insert(testLog)
            }
        }
    }
}


