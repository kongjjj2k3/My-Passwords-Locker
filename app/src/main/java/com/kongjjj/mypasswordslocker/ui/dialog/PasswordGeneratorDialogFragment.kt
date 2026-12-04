package com.kongjjj.mypasswordslocker.ui.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.kongjjj.mypasswordslocker.R
import com.kongjjj.mypasswordslocker.databinding.DialogPasswordGeneratorBinding
import com.kongjjj.mypasswordslocker.utils.ClipboardHelper
import com.kongjjj.mypasswordslocker.utils.PasswordGenerator

class PasswordGeneratorDialogFragment : DialogFragment() {

    private var _binding: DialogPasswordGeneratorBinding? = null
    private val binding get() = _binding!!

    var onUsePasswordListener: ((String) -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogPasswordGeneratorBinding.inflate(inflater, container, false)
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

        generateAndDisplay()

        binding.sliderLength.addOnChangeListener { _, value, _ ->
            binding.tvLengthValue.text = value.toInt().toString()
            generateAndDisplay()
        }

        binding.cbUpper.setOnCheckedChangeListener { _, _ -> generateAndDisplay() }
        binding.cbLower.setOnCheckedChangeListener { _, _ -> generateAndDisplay() }
        binding.cbDigits.setOnCheckedChangeListener { _, _ -> generateAndDisplay() }
        binding.cbSymbols.setOnCheckedChangeListener { _, _ -> generateAndDisplay() }

        binding.btnRegenerate.setOnClickListener {
            generateAndDisplay()
        }

        binding.btnCopyGenPassword.setOnClickListener {
            val pass = binding.tvGeneratedPassword.text.toString()
            ClipboardHelper.copyToClipboard(requireContext(), getString(R.string.password), pass)
        }

        binding.btnUseGenerated.setOnClickListener {
            val pass = binding.tvGeneratedPassword.text.toString()
            onUsePasswordListener?.invoke(pass)
            dismiss()
        }

        binding.btnCancelGen.setOnClickListener {
            dismiss()
        }
    }

    private fun generateAndDisplay() {
        val length = binding.sliderLength.value.toInt()
        val upper = binding.cbUpper.isChecked
        val lower = binding.cbLower.isChecked
        val digits = binding.cbDigits.isChecked
        val symbols = binding.cbSymbols.isChecked

        val generated = PasswordGenerator.generate(
            length = length,
            includeUpper = upper,
            includeLower = lower,
            includeDigits = digits,
            includeSymbols = symbols
        )

        binding.tvGeneratedPassword.text = generated

        val strength = PasswordGenerator.calculateStrength(generated)
        binding.pbGenStrength.progress = strength.scorePercent
        binding.tvGenStrengthLabel.text = getString(
            R.string.strength_format,
            getString(R.string.password_strength),
            strength.getLocalizedLabel(requireContext())
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
