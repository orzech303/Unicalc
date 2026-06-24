package com.example.unicalc

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import com.example.unicalc.databinding.FragmentBmiBinding

class Bmi : Fragment() {
    private lateinit var binding: FragmentBmiBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentBmiBinding.inflate(inflater, container, false)

        setupTextWatchers()
        return binding.root
    }
    private fun setupTextWatchers() {
        binding.etWeight.doAfterTextChanged { calculate() }
        binding.etHeight.doAfterTextChanged { calculate() }
    }
    //obliczenia
    private fun calculate() {
        val weight = binding.etWeight.text.toString().toDoubleOrNull() ?: 0.0
        val height = binding.etHeight.text.toString().toDoubleOrNull() ?: 0.0

        if (weight <= 0.0 || height <= 0.0) {
            binding.tvBmiResult.text = "Twoje BMI: 0,0"
            binding.tvBmiCategory.text = "Kategoria: -"
            return
        }

        val heightMeters = height / 100.0
        val bmi = weight / (heightMeters * heightMeters)

        val category = when {
            bmi < 16.0 -> "Wychudzenie"
            bmi in 16.0..16.99 -> "Chudość"
            bmi in 17.0..18.49 -> "Niedowaga"
            bmi in 18.5..24.99 -> "Waga prawidłowa"
            bmi in 25.0..29.99 -> "Nadwaga"
            bmi in 30.0..34.99 -> "Otyłość I stopnia"
            bmi in 35.0..39.99 -> "Otyłość II stopnia"
            else -> "Otyłość III stopnia"
        }

        binding.tvBmiResult.text = String.format("Twoje BMI: %.2f", bmi)
        binding.tvBmiCategory.text = "Kategoria: $category"
    }
}