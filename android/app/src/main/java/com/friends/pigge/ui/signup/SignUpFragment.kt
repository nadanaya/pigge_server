package com.friends.pigge.ui.signup

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.friends.pigge.R
import com.friends.pigge.databinding.FragmentSignUpBinding

class SignUpFragment : Fragment() {

    private var _binding: FragmentSignUpBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSignUpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSignUp.setOnClickListener {
            // 1. EditText에서 모든 입력값 가져오기
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            val passwordConfirm = binding.etPasswordConfirm.text.toString()
            val nickname = binding.etNickname.text.toString().trim()
            val name = binding.etName.text.toString().trim()
            val birth = binding.etBirth.text.toString().trim()

            // 2. 필수 정보가 모두 입력되었는지 확인
            if (email.isBlank() || password.isBlank() || nickname.isBlank()) {
                Toast.makeText(requireContext(), "이메일, 비밀번호, 닉네임은 필수 항목입니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener // 여기서 함수 종료
            }

            // 3. 두 비밀번호가 일치하는지 확인
            if (password != passwordConfirm) {
                Toast.makeText(requireContext(), "비밀번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener // 여기서 함수 종료
            }

            // --- 모든 조건을 통과했을 경우 ---

            // 4. "user_credentials" 공간에 이메일을 키로, 비밀번호를 값으로 저장
            val credsPrefs = requireActivity().getSharedPreferences("user_credentials", Context.MODE_PRIVATE)
            with(credsPrefs.edit()) {
                // (주의: 실제 앱에서는 이 password를 암호화해서 저장해야 합니다!)
                putString(email, password)
                apply()
            }

            // 5. "user_profiles" 공간에 각 프로필 정보를 '별도의 키'로 저장
            val profilePrefs = requireActivity().getSharedPreferences("user_profiles", Context.MODE_PRIVATE)
            with(profilePrefs.edit()) {
                // 이메일을 접두사로 사용하여 각 사용자의 정보를 고유하게 만듭니다.
                // 예: "user1@test.com_nickname", "user2@test.com_nickname"
                putString("${email}_nickname", nickname)
                putString("${email}_name", name)
                putString("${email}_birth", birth)
                apply()
            }

            // 6. 회원가입 성공을 알리고 로그인 화면으로 돌아가기
            Toast.makeText(requireContext(), "회원가입 성공! 로그인 해주세요.", Toast.LENGTH_SHORT).show()
            findNavController().navigate(R.id.action_signUpFragment_to_loginFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}










