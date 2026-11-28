package com.kongjjj.mypasswordslocker.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.kongjjj.mypasswordslocker.R
import com.kongjjj.mypasswordslocker.databinding.FragmentLoginBinding
import com.kongjjj.mypasswordslocker.ui.viewmodel.VaultViewModel
import com.kongjjj.mypasswordslocker.utils.PasswordGenerator

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: VaultViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.checkStatus()

        val isSetUp = viewModel.isVaultSetUp.value
        val isUnlocked = viewModel.isUnlocked.value

        if (isUnlocked) {
            navigateToVault()
            return
        }

        if (!isSetUp) {
            // First time setup mode
            binding.cardSetup.visibility = View.VISIBLE
            binding.cardLogin.visibility = View.GONE
        } else {
            // Normal login mode
            binding.cardSetup.visibility = View.GONE
            binding.cardLogin.visibility = View.VISIBLE
            binding.etLoginPassword.setText("")
            binding.tvLoginError.visibility = View.GONE

            if (viewModel.isBiometricEnabled.value) {
                binding.btnBiometricLogin.visibility = View.VISIBLE
                binding.btnBiometricLogin.setOnClickListener {
                    showBiometricPrompt()
                }
                showBiometricPrompt()
            } else {
                binding.btnBiometricLogin.visibility = View.GONE
            }
        }

        // Real-time password strength update for setup
        binding.etSetupPassword.doAfterTextChanged { text ->
            val pass = text?.toString() ?: ""
            val strength = PasswordGenerator.calculateStrength(pass)
            binding.pbStrength.progress = strength.scorePercent
            binding.tvStrengthLabel.text = strength.label
        }

        // Setup Master Password click
        binding.btnSetupVault.setOnClickListener {
            val password = binding.etSetupPassword.text.toString()
            val confirm = binding.etSetupConfirmPassword.text.toString()

            if (password.length < 4) {
                binding.tilSetupPassword.error = "主密碼長度至少需 4 個字元"
                return@setOnClickListener
            }

            if (password != confirm) {
                binding.tilSetupConfirmPassword.error = "兩次輸入的主密碼不一致！"
                return@setOnClickListener
            }

            val success = viewModel.setupMasterPassword(password)
            if (success) {
                Toast.makeText(requireContext(), "保管庫建立成功！(已執行 BCrypt 雜湊)", Toast.LENGTH_SHORT).show()
                navigateToVault()
            }
        }

        // Login Master Password click (BCrypt verification)
        binding.btnLogin.setOnClickListener {
            val password = binding.etLoginPassword.text.toString()
            if (password.isBlank()) {
                binding.tilLoginPassword.error = "請輸入主密碼"
                return@setOnClickListener
            }

            val success = viewModel.login(password)
            if (success) {
                binding.tvLoginError.visibility = View.GONE
                navigateToVault()
            } else {
                binding.tvLoginError.visibility = View.VISIBLE
                binding.tvLoginError.text = "BCrypt 雜湊比對失敗：主密碼不正確！"
            }
        }
    }

    private fun showBiometricPrompt() {
        val executor = ContextCompat.getMainExecutor(requireContext())
        val biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    viewModel.unlockWithBiometric()
                    Toast.makeText(requireContext(), "生物認證成功解鎖", Toast.LENGTH_SHORT).show()
                    navigateToVault()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("生物認證解鎖")
            .setSubtitle("感應指紋或面容解鎖密碼庫")
            .setNegativeButtonText("輸入主密碼")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    private fun navigateToVault() {
        findNavController().navigate(R.id.action_loginFragment_to_vaultFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
