package com.kongjjj.mypasswordslocker.ui.dialog

import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.kongjjj.mypasswordslocker.R
import com.kongjjj.mypasswordslocker.data.BackupManager
import com.kongjjj.mypasswordslocker.databinding.DialogSettingsBinding
import com.kongjjj.mypasswordslocker.ui.viewmodel.VaultViewModel
import com.kongjjj.mypasswordslocker.utils.LanguageManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsDialogFragment : DialogFragment() {

    private var _binding: DialogSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: VaultViewModel by activityViewModels()

    private var pendingExportPassword = ""
    private var pendingImportUri: Uri? = null

    private val exportLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { exportUri ->
            lifecycleScope.launch {
                try {
                    val outputStream = requireContext().contentResolver.openOutputStream(exportUri)
                    if (outputStream != null) {
                        val backupManager = BackupManager(requireContext())
                        val success = backupManager.exportBackup(outputStream, pendingExportPassword)
                        if (success) {
                            Toast.makeText(requireContext(), getString(R.string.export_success), Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(requireContext(), getString(R.string.export_failed), Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(requireContext(), getString(R.string.export_failed), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private val importLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { importUri ->
            pendingImportUri = importUri
            promptImportPasswordDialog(importUri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogSettingsBinding.inflate(inflater, container, false)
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

        // Setup Current Language Display & Selection
        val currentLang = LanguageManager.getSelectedLanguage(requireContext())
        val isZh = currentLang.contains("zh", ignoreCase = true)
        binding.tvCurrentLanguage.text = if (isZh) "繁體中文" else "English"

        binding.layoutLanguageItem.setOnClickListener {
            val options = arrayOf("English", "繁體中文")
            val currentIdx = if (isZh) 1 else 0

            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.language)
                .setSingleChoiceItems(options, currentIdx) { dialog, which ->
                    val selectedTag = if (which == 1) LanguageManager.LANG_TRADITIONAL_CHINESE else LanguageManager.LANG_ENGLISH
                    if ((which == 1) != isZh) {
                        LanguageManager.setLanguage(requireContext(), selectedTag)
                        dismiss()
                        requireActivity().recreate()
                    } else {
                        dialog.dismiss()
                    }
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }

        // Setup Biometric Switch State
        val biometricManager = BiometricManager.from(requireContext())
        val canAuth = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
        )

        binding.switchBiometric.isChecked = viewModel.isBiometricEnabled.value

        binding.switchBiometric.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked && canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
                binding.switchBiometric.isChecked = false
                Toast.makeText(requireContext(), getString(R.string.biometric_not_supported), Toast.LENGTH_SHORT).show()
                return@setOnCheckedChangeListener
            }
            viewModel.setBiometricEnabled(isChecked)
            val msg = if (isChecked) getString(R.string.biometric_enabled) else getString(R.string.biometric_disabled)
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
        }

        // Change Master Password Click
        binding.layoutChangePasswordItem.setOnClickListener {
            val dialog = ChangeMasterPasswordDialogFragment()
            dialog.show(childFragmentManager, "ChangePassDialog")
        }

        // Manage Categories Click
        binding.layoutManageCategoriesItem.setOnClickListener {
            val dialog = ManageCategoriesDialogFragment()
            dialog.show(childFragmentManager, "ManageCatDialog")
        }

        // Export Backup Click
        binding.layoutExportBackup.setOnClickListener {
            promptExportPasswordDialog()
        }

        // Import Backup Click
        binding.layoutImportBackup.setOnClickListener {
            importLauncher.launch("*/*")
        }

        binding.btnCloseSettings.setOnClickListener {
            dismiss()
        }
    }

    private fun promptExportPasswordDialog() {
        val input = EditText(requireContext()).apply {
            hint = getString(R.string.export_pass_hint)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 10)
            addView(input)
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.export_backup_title)
            .setMessage(R.string.export_backup_prompt)
            .setView(container)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.confirm_export) { _, _ ->
                val pass = input.text.toString()
                pendingExportPassword = if (pass.isNotBlank()) pass else "MyPasswordLockerDefaultBackup"
                val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                val fileName = "PasswordVault_Backup_$dateStr.json"
                exportLauncher.launch(fileName)
            }
            .show()
    }

    private fun promptImportPasswordDialog(importUri: Uri) {
        val input = EditText(requireContext()).apply {
            hint = getString(R.string.import_pass_hint)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 10)
            addView(input)
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.import_backup_title)
            .setMessage(R.string.import_backup_prompt)
            .setView(container)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.confirm_import) { _, _ ->
                val pass = input.text.toString()
                val importPass = if (pass.isNotBlank()) pass else "MyPasswordLockerDefaultBackup"

                lifecycleScope.launch {
                    try {
                        val inputStream = requireContext().contentResolver.openInputStream(importUri)
                        if (inputStream != null) {
                            val backupManager = BackupManager(requireContext())
                            val result = backupManager.importBackup(inputStream, importPass)
                            if (result.success) {
                                Toast.makeText(
                                    requireContext(),
                                    getString(R.string.import_success_format, result.categoriesImported, result.entriesImported),
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                Toast.makeText(requireContext(), result.errorMessage, Toast.LENGTH_LONG).show()
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(requireContext(), getString(R.string.import_failed_format, e.message ?: ""), Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
