package com.example.unicalc

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.unicalc.databinding.FragmentSredniaBinding

//klasa oceny
data class Grade(
    val value: Double,
    val weight: Double = 1.0
)

//tworzenie listy ocen do recyclerview i ich umieszczanie tam
class GradeAdapter(
    private val grades: List<Grade>,
    private val onRemoveClick: (Int) -> Unit,
) : RecyclerView.Adapter<GradeAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textView: TextView = view.findViewById(android.R.id.text1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val grade = grades[position]

        holder.textView.text = if (grade.weight == 1.0) {
            "Ocena: ${grade.value}"
        } else {
            "Ocena: ${grade.value} (waga: ${grade.weight})"
        }

        holder.textView.setTextColor(holder.itemView.context.getColor(android.R.color.white))
        holder.itemView.setOnClickListener { onRemoveClick(position) }
    }

    override fun getItemCount() = grades.size
}
///////////////////////////////////////////////////////////////////////////
class Srednia : Fragment() {

    private lateinit var binding: FragmentSredniaBinding
    private val gradeList = mutableListOf<Grade>()
    private lateinit var gradeAdapter: GradeAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSredniaBinding.inflate(inflater, container, false)

        setupRecyclerView()
        setupListeners()

        return binding.root
    }

    private fun setupRecyclerView() {
        gradeAdapter = GradeAdapter(gradeList) { position ->
            gradeList.removeAt(position)
            gradeAdapter.notifyDataSetChanged()
            calculate()
        }
        binding.rvGrades.adapter = gradeAdapter
    }

    //przy zmianie trybu
    private fun setupListeners() {
        binding.switchAverageType.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.tilWeight.visibility = View.VISIBLE
                binding.tvWeightedLabel.setTypeface(null, android.graphics.Typeface.BOLD)
                binding.tvArithmeticLabel.setTypeface(null, android.graphics.Typeface.NORMAL)
                binding.etGrade.text?.clear()
                binding.etWeight.text?.clear()
                gradeList.clear()
                gradeAdapter.notifyDataSetChanged()
                calculate()
            } else {
                binding.tilWeight.visibility = View.GONE
                binding.tvArithmeticLabel.setTypeface(null, android.graphics.Typeface.BOLD)
                binding.tvWeightedLabel.setTypeface(null, android.graphics.Typeface.NORMAL)
                binding.etGrade.text?.clear()
                binding.etWeight.text?.clear()
                gradeList.clear()
                gradeAdapter.notifyDataSetChanged()
                calculate()
            }
        }

        //przyciski
        binding.btnAddGrade.setOnClickListener {
            addGradeFromInput() }

        binding.btnClearAll.setOnClickListener {
            gradeList.clear()
            gradeAdapter.notifyDataSetChanged()
            calculate() }
    }

    //dodawanie oceny
    private fun addGradeFromInput() {
        val gradeRaw = binding.etGrade.text.toString()
        val weightRaw = binding.etWeight.text.toString()

        val gradeValue = gradeRaw.toDoubleOrNull()

        if (gradeValue == null) {
            Toast.makeText(requireContext(), "Wpisz poprawną ocenę!", Toast.LENGTH_SHORT).show()
            return
        }

        val isWeighted = binding.switchAverageType.isChecked
        val weightValue = if (isWeighted) {
            weightRaw.toDoubleOrNull() ?: 1.0
        } else {
            1.0
        }

        gradeList.add(Grade(gradeValue, weightValue))
        gradeAdapter.notifyDataSetChanged()

        binding.etGrade.text?.clear()
        binding.etWeight.text?.clear()

        calculate()
    }

    //obliczenia
    private fun calculate() {
        if (gradeList.isEmpty()) {
            binding.tvResultValue.text = "0,00"
            return
        }

        var sumProduct = 0.0
        var sumWeights = 0.0

        for (grade in gradeList) {
            sumProduct += grade.value * grade.weight
            sumWeights += grade.weight
        }

        val finalAverage = if (sumWeights > 0) sumProduct / sumWeights else 0.0

        binding.tvResultValue.text = String.format("%.2f", finalAverage)
    }
}