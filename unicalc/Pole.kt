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
import com.example.unicalc.databinding.FragmentPoleBinding
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.tan

class Pole : Fragment() {
    private lateinit var binding: FragmentPoleBinding
    private val shapes = listOf("Prostokąt", "Trapez", "Równoległobok", "Trójkąt", "Koło", "Wielokąt foremny")
    private var areaForVolume = 0.0F

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentPoleBinding.inflate(inflater, container, false)

        //argumenty
        val args = PoleArgs.fromBundle(requireArguments())

        if (args.czyZObj){
            binding.btnToVolume.visibility = View.VISIBLE }
        else{binding.btnToVolume.visibility = View.GONE}

        //safeargs do objetosci
        binding.btnToVolume.setOnClickListener {
            findNavController().navigate(PoleDirections.actionPoleToObjetosc(areaForVolume.toFloat()))
        }

        setupSpinner()
        setupTextWatchers()

        return binding.root
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            shapes
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerShapes.adapter = adapter

        binding.spinnerShapes.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                visibility(shapes[position])
                calculate()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    //ukrywanie niepotrzebnych pol
    private fun visibility(selectedShape: String) {
        binding.tilBase1.visibility = View.GONE
        binding.tilBase2.visibility = View.GONE
        binding.tilHeight.visibility = View.GONE
        binding.tilRadius.visibility = View.GONE
        binding.tilEdges.visibility = View.GONE

        when (selectedShape) {
            "Prostokąt" -> {
                binding.tilBase1.visibility = View.VISIBLE //bok a
                binding.tilBase2.visibility = View.VISIBLE //bok b
                binding.tilBase1.hint = "Bok (a)"
                binding.tilBase2.hint = "Bok (b)"
                binding.ivEquation.setImageResource(R.drawable.prostokat)
            }
            "Trapez" -> {
                binding.tilBase1.visibility = View.VISIBLE //podstawa a
                binding.tilBase2.visibility = View.VISIBLE //podstawa b
                binding.tilHeight.visibility = View.VISIBLE //wysokosc
                binding.tilBase1.hint = "Podstawa (a)"
                binding.tilBase2.hint = "Podstawa (b)"
                binding.ivEquation.setImageResource(R.drawable.trapez)
            }
            "Równoległobok" -> {
                binding.tilBase1.visibility = View.VISIBLE //podstawa
                binding.tilHeight.visibility = View.VISIBLE //wysokosc
                binding.tilBase1.hint = "Podstawa (a)"
                binding.ivEquation.setImageResource(R.drawable.rownoleglobok)
            }
            "Trójkąt" -> {
                binding.tilBase1.visibility = View.VISIBLE //podstawa
                binding.tilHeight.visibility = View.VISIBLE //wysokosc
                binding.tilBase1.hint = "Podstawa (a)"
                binding.ivEquation.setImageResource(R.drawable.trojkat)
            }
            "Koło" -> {
                binding.tilRadius.visibility = View.VISIBLE //promień
                binding.ivEquation.setImageResource(R.drawable.kolo)
            }
            "Wielokąt foremny" -> {
                binding.tilBase1.visibility = View.VISIBLE //bok
                binding.tilEdges.visibility = View.VISIBLE //liczba bokow
                binding.tilBase1.hint = "Bok (a)"
                binding.ivEquation.setImageResource(R.drawable.nkat)
            }
        }
    }

    //obliczanie po zmianie wartosci
    private fun setupTextWatchers() {
        val edits = listOf(binding.etBase1, binding.etBase2, binding.etHeight, binding.etRadius, binding.etEdges)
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

    //obliczenia
    private fun calculate() {
        val selectedShape = binding.spinnerShapes.selectedItem?.toString() ?: return

        val base1 = getInputValue(binding.etBase1)
        val base2 = getInputValue(binding.etBase2)
        val height = getInputValue(binding.etHeight)
        val radius = getInputValue(binding.etRadius)
        val edges = getInputValue(binding.etEdges)

        val pi = 3.141592
        val area = when (selectedShape) {
            "Prostokąt" -> base1 * base2
            "Trapez" -> ((base1 + base2) * height) / 2.0
            "Równoległobok" -> base1 * height
            "Trójkąt" -> (base1 * height) / 2.0
            "Koło" -> pi * radius * radius
            "Wielokąt foremny" -> if (edges > 2) ((edges * base1 * base1) / 4.0) * (1 / tan(pi / edges)) else 0.0
            else -> 0.0
        }

        //formatowanie do trzech miejsc
        binding.tvAreaResult.text = String.format(Locale.getDefault(), "Pole powierzchni: %.3f cm²", area)
        //zeby wyslac 3 miejsca po przecinku
        areaForVolume = ((area * 1000.0).roundToInt() / 1000.0).toFloat()
    }
}