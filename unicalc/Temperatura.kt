package com.example.unicalc

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import com.example.unicalc.databinding.FragmentTemperaturaBinding

class Temperatura : Fragment() {
    private lateinit var binding: FragmentTemperaturaBinding
    private var isSwapped = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentTemperaturaBinding.inflate(inflater, container, false)

        setupListeners()

        return binding.root
    }

    private fun setupListeners() {
        binding.etTemperature.doAfterTextChanged { calculateTemperature() }
        //przy zmianie jednostki
        binding.rgConversion.setOnCheckedChangeListener { _, _ ->
            updateLabels()
            calculateTemperature()
        }

        binding.btnSwap.setOnClickListener {
            isSwapped = !isSwapped
            updateLabels()
            calculateTemperature()
        }
    }

    //przy zamianie jednostek
    private fun updateLabels() {
        if (!isSwapped) {
            binding.rbCK.text = "Celsjusz → Kelwin (°C → K)"
            binding.rbCF.text = "Celsjusz → Fahrenheit (°C → °F)"
            binding.rbKF.text = "Kelwin → Fahrenheit (K → °F)"

            //zmiana hintu
            binding.tilTemperature.hint = when (binding.rgConversion.checkedRadioButtonId) {
                binding.rbCK.id -> "Temperatura w °C"
                binding.rbCF.id -> "Temperatura w °C"
                else -> "Temperatura w K"
            }
        } else {
            binding.rbCK.text = "Kelwin → Celsjusz (K → °C)"
            binding.rbCF.text = "Fahrenheit → Celsjusz (°F → °C)"
            binding.rbKF.text = "Fahrenheit → Kelwin (°F → K)"

            binding.tilTemperature.hint = when (binding.rgConversion.checkedRadioButtonId) {
                binding.rbCK.id -> "Temperatura w K"
                binding.rbCF.id -> "Temperatura w °F"
                else -> "Temperatura w °F"
            }
        }
    }

    //obliczenia i wyswietlanie
    private fun calculateTemperature() {
        val inputText = binding.etTemperature.text.toString()
        val inputTemp = inputText.toDoubleOrNull()

        if (inputTemp == null) {
            binding.tvResult.text = "Wynik: --"
            return
        }

        var result = 0.0
        var unitSymbol = ""

        when (binding.rgConversion.checkedRadioButtonId) {
            binding.rbCK.id -> {
                if (!isSwapped) {
                    //C→K
                    result = inputTemp + 273.15
                    unitSymbol = "K"
                } else {
                    //K→C
                    result = inputTemp - 273.15
                    unitSymbol = "°C"
                }
            }
            binding.rbCF.id -> {
                if (!isSwapped) {
                    //C→F
                    result = ((inputTemp * 9) / 5) + 32
                    unitSymbol = "°F"
                } else {
                    //F→C
                    result = ((inputTemp-32) * 5) / 9
                    unitSymbol = "°C"
                }
            }
            binding.rbKF.id -> {
                if (!isSwapped) {
                    //K→F
                    result = ((inputTemp-273.15) * 9) / 5 + 32
                    unitSymbol = "°F"
                } else {
                    //F→K
                    result = ((inputTemp-32) * 5) / 9 + 273.15
                    unitSymbol = "K"
                }
            }
        }

        binding.tvResult.text = String.format("Wynik: %.2f %s", result, unitSymbol)
    }
}