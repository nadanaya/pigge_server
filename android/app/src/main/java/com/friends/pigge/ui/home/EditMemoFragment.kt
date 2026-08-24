package com.friends.pigge.ui.home

import android.os.Bundle
import android.view.View
import android.widget.Toast

import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.friends.pigge.R
import com.friends.pigge.databinding.FragmentEditMemoBinding

// 'EditMemoFragment'의 올바른 내용으로 수정한 최종본
class EditMemoFragment : Fragment(R.layout.fragment_edit_memo) {

    private var _binding: FragmentEditMemoBinding? = null
    private val binding get() = _binding!!
    private val homeViewModel: HomeViewModel by activityViewModels()
    private val args: EditMemoFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentEditMemoBinding.bind(view)

        // 이전 화면에서 전달받은 메모를 EditText에 기본값으로 설정
        binding.etMemo.setText(args.memo)

        binding.btnSave.setOnClickListener {
            val newMemo = binding.etMemo.text.toString()

            // TODO: ViewModel에 메모 수정 API를 호출하는 함수를 만들어야 합니다.
            // homeViewModel.updateMemoOnServer(args.transactionId, newMemo)
            Toast.makeText(requireContext(), "메모 수정 기능은 준비 중입니다.", Toast.LENGTH_SHORT).show()

            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

