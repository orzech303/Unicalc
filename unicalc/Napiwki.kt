package com.example.unicalc

import android.os.Bundle
import android.text.Editable
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.NumberPicker
import com.example.unicalc.databinding.FragmentNapiwkiBinding
import android.text.TextWatcher
import java.util.Locale

class Napiwki : Fragment() {
    private lateinit var binding: FragmentNapiwkiBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentNapiwkiBinding.inflate(inflater, container, false)

        //dla wartosci poczatkowych
        pickers()
        listeners()
        calculate()
        return binding.root
    }

//ustawienie NumerPicker
    private fun pickers() {
        binding.npPercent.apply {
            minValue = 0
            maxValue = 99
            value = 10
            descendantFocusability = NumberPicker.FOCUS_BLOCK_DESCENDANTS
        }

        binding.npPeople.apply {
            minValue = 1
            maxValue = 99
            value = 1
            descendantFocusability = NumberPicker.FOCUS_BLOCK_DESCENDANTS
        }
    }

    //nasluchiwanie na zmiany
    private fun listeners() {
        binding.etBill.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                calculate()
            }
        })

        binding.npPercent.setOnValueChangedListener { _, _, _ ->
            calculate()
        }

        binding.npPeople.setOnValueChangedListener { _, _, _ ->
            calculate()
        }
    }

    //obliczenia i wyswietlanie
    private fun calculate() {
        val billText = binding.etBill.text.toString().trim()
        val billAmount = billText.toDoubleOrNull() ?: 0.0
        val tipPercent = binding.npPercent.value
        val peopleCount = binding.npPeople.value

        val totalTip = billAmount * (tipPercent / 100.0)
        val totalBill = billAmount + totalTip
        val totalPerPerson = totalBill / peopleCount

        binding.tvTotal.text = String.format(Locale.getDefault(), "Łączna kwota: %.2f zł", totalBill)
        binding.tvTotalTip.text = String.format(Locale.getDefault(), "Kwota napiwku: %.2f zł", totalTip)
        binding.tvTotalPerPerson.text = String.format(Locale.getDefault(), "Razem na osobę: %.2f zł", totalPerPerson)
    }
}