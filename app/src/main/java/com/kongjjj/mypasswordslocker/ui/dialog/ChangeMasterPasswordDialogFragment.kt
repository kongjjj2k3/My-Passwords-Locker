package com.kongjjj.mypasswordslocker.ui.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.kongjjj.mypasswordslocker.databinding.DialogChangeMasterPasswordBinding
import com.kongjjj.mypasswordslocker.security.SecurityManager

class ChangeMasterPasswordDialogFragment : DialogFragment() {

    private var _binding: DialogChangeMasterPasswordBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogChangeMasterPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val securityManager = SecurityManager(requireContext())

        binding.btnSaveChange.setOnClickListener {
            val oldPass = binding.etOldPassword.text.toString()
            val newPass = binding.etNewPassword.text.toString()
            val confirmPass = binding.etConfirmNewPassword.text.toString()

            if (oldPass.isBlank()) {
                showError("請輸入當前主密碼")
                return@setOnClickListener
            }

            if (newPass.length < 4) {
                showError("新主密碼長度至少需 4 個字元")
                return@setOnClickListener
            }

            if (newPass != confirmPass) {
                showError("兩次輸入的新主密碼不一致！")
                return@setOnClickListener
            }

            val success = securityManager.changeMasterPassword(oldPass, newPass)
            if (success) {
                Toast.makeText(requireContext(), "主密碼修復更新成功！(已重新加鹽雜湊)", Toast.LENGTH_SHORT).show()
                dismiss()
            } else {
                showError("當前主密碼驗證失敗！")
            }
        }

        binding.btnCancelChange.setOnClickListener {
            dismiss()
        }
    }

    private fun showError(msg: String) {
        binding.tvChangeError.text = msg
        binding.tvChangeError.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
