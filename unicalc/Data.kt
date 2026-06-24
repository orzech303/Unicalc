package com.example.unicalc

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.NumberPicker
import com.example.unicalc.databinding.FragmentDataBinding
import com.google.android.material.datepicker.MaterialDatePicker
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter


class Data : Fragment() {
    private lateinit var binding: FragmentDataBinding

    private val modes = listOf("Data i czas", "Data", "Czas")
    private var startDate: LocalDate = LocalDate.now()
    private var endDate: LocalDate = LocalDate.now()
    private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentDataBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupSpinners()
        setupTimePickers()
        setupCalendarToggles()

        updateDateLabels()
        calculate()
    }

    private fun setupSpinners() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            modes
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerMode.adapter = adapter

        binding.spinnerMode.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val mode = modes[position]
                val showDate = mode == "Data i czas" || mode == "Data"
                val showTime = mode == "Data i czas" || mode == "Czas"

                binding.mcvStartDateTrigger.visibility = if (showDate) View.VISIBLE else View.GONE
                binding.mcvEndDateTrigger.visibility = if (showDate) View.VISIBLE else View.GONE
                binding.llStartTimePicker.visibility = if (showTime) View.VISIBLE else View.GONE
                binding.llEndTimePicker.visibility = if (showTime) View.VISIBLE else View.GONE
                calculate()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupTimePickers() {
        val configurePicker = { picker: NumberPicker, min: Int, max: Int ->
            picker.minValue = min
            picker.maxValue = max
            picker.setFormatter { String.format("%02d", it) }
            picker.setOnValueChangedListener { _, _, _ -> calculate() }
        }

        configurePicker(binding.npStartHour, 0, 23)
        configurePicker(binding.npStartMinute, 0, 59)
        configurePicker(binding.npEndHour, 0, 23)
        configurePicker(binding.npEndMinute, 0, 59)

        //domyslny czas
        val now = LocalTime.now()
        binding.npStartHour.value = now.hour
        binding.npStartMinute.value = now.minute
        binding.npEndHour.value = now.hour
        binding.npEndMinute.value = now.minute
    }

private fun setupCalendarToggles() {
    // Kliknięcie w datę początkową
    binding.mcvStartDateTrigger.setOnClickListener {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Wybierz datę początkową")
            // Ustawia domyślnie zaznaczoną datę
            .setSelection(startDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli())
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            // Konwersja milisekund na LocalDate
            startDate = Instant.ofEpochMilli(selection)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            updateDateLabels()
            calculate()
        }
        datePicker.show(childFragmentManager, "START_DATE_PICKER")
    }

    // Kliknięcie w datę końcową
    binding.mcvEndDateTrigger.setOnClickListener {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Wybierz datę końcową")
            .setSelection(endDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli())
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            endDate = Instant.ofEpochMilli(selection)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            updateDateLabels()
            calculate()
        }
        datePicker.show(childFragmentManager, "END_DATE_PICKER")
    }
}

    private fun updateDateLabels() {
        binding.tvStartDateValue.text = "Data początkowa: ${startDate.format(dateFormatter)}"
        binding.tvEndDateValue.text = "Data końcowa: ${endDate.format(dateFormatter)}"
    }

    //obliczenia
    private fun calculate() {
        val startTime = LocalTime.of(binding.npStartHour.value, binding.npStartMinute.value)
        val endTime = LocalTime.of(binding.npEndHour.value, binding.npEndMinute.value)

        val startDateTime = LocalDateTime.of(startDate, startTime)
        val endDateTime = LocalDateTime.of(endDate, endTime)

        if (endDateTime.isBefore(startDateTime)) {
            binding.tvResultValue.text = "Data końcowa musi być po początkowej"
            return
        }

        val duration = Duration.between(startDateTime, endDateTime)
        val selectedMode = binding.spinnerMode.selectedItem?.toString() ?: return


        binding.tvResultValue.text = when (selectedMode) {
            "Data i czas" -> {
                val days = duration.toDays()
                val hours = duration.toHours() % 24
                val minutes = duration.toMinutes() % 60
                "$days dni, $hours godzin, $minutes minut"
            }
            "Data" -> "${duration.toDays()} dni"
            "Czas" -> "${duration.toHours()} godzin, ${duration.toMinutes() % 60} minut"
            else -> "0"
        }
    }
}