package com.kongjjj.mypasswordslocker.ui.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.kongjjj.mypasswordslocker.R
import com.kongjjj.mypasswordslocker.databinding.DialogChangeMasterPasswordBinding
import com.kongjjj.mypasswordslocker.ui.viewmodel.VaultViewModel

class ChangeMasterPasswordDialogFragment : DialogFragment() {

    private var _binding: DialogChangeMasterPasswordBinding? = null
    private val binding get() = _binding!!

    private val viewModel: VaultViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = DialogChangeMasterPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSaveChange.setOnClickListener {
            val oldPass = binding.etOldPassword.text.toString()
            val newPass = binding.etNewPassword.text.toString()
            val confirmPass = binding.etConfirmNewPassword.text.toString()

            if (oldPass.isBlank()) {
                showError(getString(R.string.err_enter_current_pass))
                return@setOnClickListener
            }

            if (newPass.length < 4) {
                showError(getString(R.string.err_new_pass_length))
                return@setOnClickListener
            }

            if (newPass != confirmPass) {
                showError(getString(R.string.err_pass_mismatch))
                return@setOnClickListener
            }

            val success = viewModel.changeMasterPassword(oldPass, newPass)
            if (success) {
                Toast.makeText(requireContext(), getString(R.string.master_pass_updated), Toast.LENGTH_SHORT).show()
                dismiss()
            } else {
                showError(getString(R.string.err_old_pass_incorrect))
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
