package com.example.unicalc

import android.os.Bundle
import android.text.Editable
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import com.example.unicalc.databinding.FragmentDlugoscBinding
import java.util.Locale
import android.text.TextWatcher

class Dlugosc : Fragment() {
    private lateinit var binding: FragmentDlugoscBinding

    //enum do jednostek i przeliczniki na metry
    private enum class LengthUnit(val nazwa: String, val naMetry: Double) {
        METERS("Metry (m)", 1.0),
        CENTIMETERS("Centymetry (cm)", 0.01),
        KILOMETERS("Kilometry (km)", 1000.0),
        INCHES("Cale (in)", 0.0254),
        FEET("Stopy (ft)", 0.3048),
        MILES("Mile (mi)", 1609.344)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentDlugoscBinding.inflate(inflater, container, false)

        setupSpinners()
        listeners()
        calculate()
        return binding.root
    }

    //konfiguracja spinnerow aby nie bylo bledu byjscia poza zakres
    private fun setupSpinners() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            LengthUnit.values().map { it.nazwa }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerFrom.adapter = adapter
        binding.spinnerTo.adapter = adapter
    }

    //nasluchiwanie na zmiany
    private fun listeners() {
        binding.etValue.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                calculate()
            }
        })

        val spinnerListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                calculate()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.spinnerFrom.onItemSelectedListener = spinnerListener
        binding.spinnerTo.onItemSelectedListener = spinnerListener
    }

    private fun calculate() {
        val inputText = binding.etValue.text.toString().trim()
        val inputValue = inputText.toDoubleOrNull() ?: 0.0

        //konfiguracja spinnerów ciąg dalszy
        val fromPos = binding.spinnerFrom.selectedItemPosition
        val toPos = binding.spinnerTo.selectedItemPosition
        if (fromPos == AdapterView.INVALID_POSITION || toPos == AdapterView.INVALID_POSITION) {
            return
        }
        val units = LengthUnit.values()
        val unitFrom = units[fromPos]
        val unitTo = units[toPos]


        val valueInMeters = inputValue * unitFrom.naMetry
        val finalResult = valueInMeters / unitTo.naMetry


        binding.tvResult.text = String.format(Locale.getDefault(), "Wynik: %.3f", finalResult)
    }
}