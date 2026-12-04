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
        savedInstanceState: Bundle?,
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
            binding.tvStrengthLabel.text = strength.getLocalizedLabel(requireContext())
        }

        // Setup Master Password click
        binding.btnSetupVault.setOnClickListener {
            val password = binding.etSetupPassword.text.toString()
            val confirm = binding.etSetupConfirmPassword.text.toString()

            if (password.length < 4) {
                binding.tilSetupPassword.error = getString(R.string.err_new_pass_length)
                return@setOnClickListener
            }

            if (password != confirm) {
                binding.tilSetupConfirmPassword.error = getString(R.string.err_pass_mismatch)
                return@setOnClickListener
            }

            val success = viewModel.setupMasterPassword(password)
            if (success) {
                Toast.makeText(requireContext(), getString(R.string.vault_setup_success), Toast.LENGTH_SHORT).show()
                navigateToVault()
            }
        }

        // Login Master Password click (BCrypt verification)
        binding.btnLogin.setOnClickListener {
            val password = binding.etLoginPassword.text.toString()
            if (password.isBlank()) {
                binding.tilLoginPassword.error = getString(R.string.err_enter_current_pass)
                return@setOnClickListener
            }

            val success = viewModel.login(password)
            if (success) {
                binding.tvLoginError.visibility = View.GONE
                navigateToVault()
            } else {
                binding.tvLoginError.visibility = View.VISIBLE
                binding.tvLoginError.text = getString(R.string.bcrypt_login_failed)
            }
        }
    }

    private fun showBiometricPrompt() {
        val executor = ContextCompat.getMainExecutor(requireContext())
        val biometricPrompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    viewModel.unlockWithBiometric()
                    Toast.makeText(requireContext(), getString(R.string.biometric_success_unlock), Toast.LENGTH_SHORT).show()
                    navigateToVault()
                }
            },
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.biometric_unlock))
            .setSubtitle(getString(R.string.biometric_subtitle))
            .setNegativeButtonText(getString(R.string.master_password))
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
