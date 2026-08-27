package com.friends.pigge.ui.profile

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.friends.pigge.R
import com.friends.pigge.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val profileViewModel: ProfileViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. "session"에서 현재 로그인한 사용자의 이메일을 가져옵니다.
        val sessionPrefs = requireActivity().getSharedPreferences("session", Context.MODE_PRIVATE)
        val currentUserEmail = sessionPrefs.getString("currentUserEmail", null)

        // 만약 이메일 정보가 없다면(비정상적인 상황), 아무것도 하지 않고 함수를 종료합니다.
        if (currentUserEmail == null) {
            Toast.makeText(requireContext(), "로그인 정보가 없습니다. 다시 로그인해주세요.", Toast.LENGTH_SHORT).show()
            // 로그인 화면으로 다시 보냅니다.
            findNavController().navigate(R.id.action_profileFragment_to_auth_graph)
            return
        }

        // 상점에서 장착한 스킨/뱃지/테두리를 아바타에 실제로 반영한다.
        profileViewModel.setCurrentUser(currentUserEmail)
        profileViewModel.equippedLook.observe(viewLifecycleOwner) { look ->
            binding.tvEmoji.text = look.skin?.emoji ?: "🐷"
            binding.tvEmoji.setBackgroundResource(
                if (look.frame != null) R.drawable.bg_circle_avatar_gold_frame else R.drawable.bg_circle_mint
            )
            if (look.badge != null) {
                binding.tvBadge.text = look.badge.emoji
                binding.tvBadge.visibility = View.VISIBLE
            } else {
                binding.tvBadge.visibility = View.GONE
            }
        }

        // 2. "user_profiles"에서 현재 사용자의 실제 프로필 정보를 가져옵니다.
        val profilePrefs = requireActivity().getSharedPreferences("user_profiles", Context.MODE_PRIVATE)

        // 3. EditText에 실제 프로필 정보를 채워줍니다.
        // 키(Key)는 SignUpFragment에서 저장했던 방식과 동일해야 합니다. ("이메일_키이름")
        binding.etNickname.setText(profilePrefs.getString("${currentUserEmail}_nickname", ""))
        binding.etName.setText(profilePrefs.getString("${currentUserEmail}_name", ""))
        binding.etBirth.setText(profilePrefs.getString("${currentUserEmail}_birth", ""))

        // =================================================================
        // "프로필 저장" 버튼 기능 수정
        // =================================================================
        binding.btnSave.setOnClickListener {
            // EditText에 새로 입력된 최신 정보를 가져옵니다.
            val newNickname = binding.etNickname.text.toString().trim()
            val newName = binding.etName.text.toString().trim()
            val newBirth = binding.etBirth.text.toString().trim()

            if (newNickname.isNotBlank()) {
                // "user_profiles"에 새로운 정보로 덮어씁니다.
                with(profilePrefs.edit()) {
                    putString("${currentUserEmail}_nickname", newNickname)
                    putString("${currentUserEmail}_name", newName)
                    putString("${currentUserEmail}_birth", newBirth)
                    apply() // 비동기로 저장
                }
                Toast.makeText(requireContext(), "프로필이 저장되었습니다.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "닉네임은 비워둘 수 없습니다.", Toast.LENGTH_SHORT).show()
            }
        }

        // =================================================================
        // "로그아웃" 버튼 기능 수정
        // =================================================================
        binding.btnLogout.setOnClickListener {
            // 1. "session" 정보를 삭제하여 로그아웃 처리합니다.
            sessionPrefs.edit().clear().apply()

            // 2. '인증 그래프'(로그인/회원가입)로 이동합니다.
            findNavController().navigate(R.id.action_profileFragment_to_auth_graph)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}




