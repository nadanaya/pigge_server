package com.friends.pigge.ui.menu

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.friends.pigge.databinding.FragmentMenuBinding
// 'R' import는 이제 필요 없을 수 있으나, 다른 리소스를 사용한다면 유지합니다.

class MenuFragment : Fragment() {

    private var _binding: FragmentMenuBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // '뒤로가기' 버튼 기능은 필요하다면 유지할 수 있습니다.
        // 하지만 일반적으로 하단 탭 메뉴의 화면은 뒤로가기 버튼이 없습니다.
        // 이 버튼이 홈 화면으로 돌아가는 역할을 한다면, 아래 코드로 대체할 수 있습니다.
        // binding.btnBack.setOnClickListener {
        //     findNavController().navigate(R.id.homeFragment)
        // }


    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
