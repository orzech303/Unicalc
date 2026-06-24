package com.example.unicalc

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.core.widget.doAfterTextChanged
import androidx.navigation.fragment.findNavController
import com.example.unicalc.databinding.FragmentObjetoscBinding
import java.util.Locale

class Objetosc : Fragment() {
    private lateinit var binding: FragmentObjetoscBinding
    private val args: ObjetoscArgs by lazy { ObjetoscArgs.fromBundle(requireArguments()) }

    private val solids = listOf("Prostopadłościan", "Graniastosłup", "Ostrosłup", "Walec", "Stożek", "Kula")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentObjetoscBinding.inflate(inflater, container, false)

        binding.btnCalcArea.setOnClickListener {
            findNavController().navigate(ObjetoscDirections.actionObjetoscToPole(true))
        }

        binding.etBaseArea.setText(if (args.pole != 0.0F) {args.pole.toString()} else {""})

        setupSpinner()
        setupTextWatchers()

        return binding.root
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            solids
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerSolids.adapter = adapter

        binding.spinnerSolids.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                visibility(solids[position])
                calculate()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun visibility(selectedSolid: String) {
        binding.tilBaseArea.visibility = View.GONE
        binding.tilHeight.visibility = View.GONE
        binding.tilRadius.visibility = View.GONE
        binding.btnCalcArea.visibility = View.GONE

        when (selectedSolid) {
            "Prostopadłościan", "Graniastosłup", "Walec"-> {
                binding.tilBaseArea.visibility = View.VISIBLE //pole podstawy
                binding.tilHeight.visibility = View.VISIBLE //wysokosc
                binding.btnCalcArea.visibility = View.VISIBLE //button
                binding.ivEquation.setImageResource(R.drawable.prograwal)
            }
            "Ostrosłup", "Stożek" -> {
                binding.tilBaseArea.visibility = View.VISIBLE //pole podstawy
                binding.tilHeight.visibility = View.VISIBLE //wysokosc
                binding.btnCalcArea.visibility = View.VISIBLE //button
                binding.ivEquation.setImageResource(R.drawable.oststo)
            }
            "Kula" -> {
                binding.tilRadius.visibility = View.VISIBLE //promień
                binding.ivEquation.setImageResource(R.drawable.kula)
            }
        }
    }

    private fun setupTextWatchers() {
        val edits = listOf(binding.etBaseArea, binding.etHeight, binding.etRadius)
        edits.forEach { editText ->
            editText.doAfterTextChanged {
                calculate()
            }
        }
    }

    //pobranie danych
    private fun getInputValue(editText: android.widget.EditText): Double {
        return editText.text.toString().toDoubleOrNull() ?: 0.0
    }

    private fun calculate() {
        val selectedShape = binding.spinnerSolids.selectedItem?.toString() ?: return

        val base = getInputValue(binding.etBaseArea)
        val height = getInputValue(binding.etHeight)
        val radius = getInputValue(binding.etRadius)

        val pi = 3.141592
        val area = when (selectedShape) {
            "Prostopadłościan", "Graniastosłup", "Walec"  -> base * height
            "Ostrosłup", "Stożek" -> (base * height) / 3
            "Kula" -> (4 * pi * radius*radius*radius) / 3
            else -> 0.0
        }

        //formatowanie do trzech miejsc
        binding.tvVolumeResult.text = String.format(Locale.getDefault(), "Objętość: %.3f cm³", area)
    }


}