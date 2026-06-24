package com.example.unicalc

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.example.unicalc.databinding.FragmentMenuBinding

class Menu : Fragment() {
    private lateinit var binding: FragmentMenuBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMenuBinding.inflate(inflater, container, false)

        binding.btnTips.setOnClickListener {
            findNavController().navigate(R.id.action_menu_to_napiwki)
        }
        binding.btnLength.setOnClickListener {
            findNavController().navigate(R.id.action_menu_to_dlugosc)
        }
        binding.btnArea.setOnClickListener {
            findNavController().navigate(MenuDirections.actionMenuToPole(false))
        }
        binding.btnVolume.setOnClickListener {
            findNavController().navigate(R.id.action_menu_to_objetosc)
        }
        binding.btnTemperature.setOnClickListener {
            findNavController().navigate(R.id.action_menu_to_temperatura)
        }
        binding.btnDatetime.setOnClickListener {
            findNavController().navigate(R.id.action_menu_to_data)
        }
        binding.btnBmi.setOnClickListener {
            findNavController().navigate(R.id.action_menu_to_bmi)
        }
        binding.btnGrades.setOnClickListener {
            findNavController().navigate(R.id.action_menu_to_srednia)
        }
        return binding.root
    }
}