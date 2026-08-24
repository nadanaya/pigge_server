// 패키지 이름이 실제 파일 위치와 일치하는지 확인합니다.
package com.friends.pigge.ui.login

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
// 불필요한 compose 관련 import 문을 삭제했습니다.
import com.friends.pigge.databinding.FragmentForgotPasswordBinding

class ForgotPasswordFragment : Fragment() {

    private var _binding: FragmentForgotPasswordBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForgotPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnFindPassword.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()

            if (email.isNotBlank()) {
                val credsPrefs = requireActivity().getSharedPreferences("user_credentials", Context.MODE_PRIVATE)
                val savedPassword = credsPrefs.getString(email, null)

                if (savedPassword != null) {
                    // 실제 앱에서는 이메일을 보내야 하지만, 여기서는 Toast로 비밀번호를 보여줍니다.
                    // (보안상 매우 좋지 않은 방식이며, 테스트용입니다!)
                    Toast.makeText(requireContext(), "비밀번호: $savedPassword", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(requireContext(), "해당 이메일로 가입된 정보가 없습니다.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "이메일을 입력해주세요.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
