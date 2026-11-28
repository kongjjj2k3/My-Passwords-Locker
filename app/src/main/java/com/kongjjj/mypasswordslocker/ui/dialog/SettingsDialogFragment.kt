package com.kongjjj.mypasswordslocker.ui.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.kongjjj.mypasswordslocker.data.BackupManager
import com.kongjjj.mypasswordslocker.databinding.DialogSettingsBinding
import com.kongjjj.mypasswordslocker.ui.viewmodel.VaultViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsDialogFragment : DialogFragment() {

    private var _binding: DialogSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: VaultViewModel by activityViewModels()

    private val exportLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { exportUri ->
            lifecycleScope.launch {
                try {
                    val outputStream = requireContext().contentResolver.openOutputStream(exportUri)
                    if (outputStream != null) {
                        val backupManager = BackupManager(requireContext())
                        val success = backupManager.exportBackup(outputStream)
                        if (success) {
                            Toast.makeText(requireContext(), "加密資料庫備份檔匯出成功！", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(requireContext(), "匯出失敗，請重試！", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(requireContext(), "匯出出錯: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private val importLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { importUri ->
            lifecycleScope.launch {
                try {
                    val inputStream = requireContext().contentResolver.openInputStream(importUri)
                    if (inputStream != null) {
                        val backupManager = BackupManager(requireContext())
                        val result = backupManager.importBackup(inputStream)
                        Toast.makeText(
                            requireContext(),
                            "成功還原匯入 ${result.categoriesImported} 個新分類與 ${result.entriesImported} 筆加密記錄！",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(requireContext(), "匯入失敗: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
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

        // Setup Biometric Switch State
        val biometricManager = BiometricManager.from(requireContext())
        val canAuth = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
        )

        binding.switchBiometric.isChecked = viewModel.isBiometricEnabled.value

        binding.switchBiometric.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked && canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
                binding.switchBiometric.isChecked = false
                Toast.makeText(requireContext(), "裝置不支援生物辨識或未註冊指紋/面容", Toast.LENGTH_SHORT).show()
                return@setOnCheckedChangeListener
            }
            viewModel.setBiometricEnabled(isChecked)
            val msg = if (isChecked) "已開啟生物認證解鎖" else "已關閉生物認證解鎖"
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
            val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "PasswordVault_Backup_$dateStr.json"
            exportLauncher.launch(fileName)
        }

        // Import Backup Click
        binding.layoutImportBackup.setOnClickListener {
            importLauncher.launch("*/*")
        }

        binding.btnCloseSettings.setOnClickListener {
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
