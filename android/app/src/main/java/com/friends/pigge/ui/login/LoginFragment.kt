package com.friends.pigge.ui.login

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.friends.pigge.R
import com.friends.pigge.databinding.FragmentLoginBinding

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 로그인 버튼 클릭 시
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (email.isNotBlank() && password.isNotBlank()) {
                val credsPrefs = requireActivity().getSharedPreferences("user_credentials", Context.MODE_PRIVATE)
                val savedPassword = credsPrefs.getString(email, null)

                if (savedPassword != null && savedPassword == password) {
                    // --- 로그인 성공! ---
                    val sessionPrefs = requireActivity().getSharedPreferences("session", Context.MODE_PRIVATE)
                    with(sessionPrefs.edit()) {
                        putString("currentUserEmail", email)
                        apply() // 안전하게 저장
                    }
                    Toast.makeText(requireContext(), "로그인 성공!", Toast.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.action_loginFragment_to_homeFragment)

                } else {
                    // --- 로그인 실패! ---
                    Toast.makeText(requireContext(), "이메일 또는 비밀번호가 올바르지 않습니다.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "이메일과 비밀번호를 모두 입력하세요.", Toast.LENGTH_SHORT).show()
            }
        }

        // '회원가입' 텍스트 클릭 시
        binding.btnGoToSignUp.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_signUpFragment)
        }

        // =================================================================
        // 이 부분이 추가되었습니다! (비밀번호 찾기 기능)
        // =================================================================
        // '비밀번호 찾기' 텍스트 클릭 시
        // fragment_login.xml에 해당 ID를 가진 뷰가 있어야 합니다.
        binding.tvForgotPassword.setOnClickListener {
            // nav_graph.xml에 정의한 action을 사용하여 비밀번호 찾기 화면으로 이동
            findNavController().navigate(R.id.action_loginFragment_to_forgotPasswordFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

