package com.amaurypm.ireaderqrcm.fragments

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.fragment.app.FragmentManager
import com.amaurypm.ireaderqrcm.R
import com.amaurypm.ireaderqrcm.databinding.FragmentScannerBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ScannerFragment : Fragment() {

    private var _binding: FragmentScannerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScannerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cbvScanner.decodeContinuous { result ->

            Log.d("APPLOGS", "Código: ${result.text}")
            binding.cbvScanner.pause()

            requireActivity().supportFragmentManager.popBackStack(
                null,
                FragmentManager.POP_BACK_STACK_INCLUSIVE
            )

            requireActivity().supportFragmentManager.beginTransaction().replace(
                R.id.fcvMain,
                MainFragment()
            ).commit()

            val texto = result.text.trim()
            val uri = texto.toUri()

            val esWeb = uri.scheme.equals("http", ignoreCase = true) ||
                    uri.scheme.equals("https", ignoreCase = true)

            if (!esWeb || texto.isEmpty()) {
                mostrarError("El código no es válido para la aplicación")
            }else{
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                }

                try {
                    startActivity(intent)
                } catch (e: ActivityNotFoundException) {
                    mostrarError("No hay ningún navegador instalado para abrir este enlace")
                }
            }

        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onResume() {
        super.onResume()
        binding.cbvScanner.resume()
    }

    override fun onPause() {
        super.onPause()
        binding.cbvScanner.pause()
    }

    private fun mostrarError(mensaje: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Error")
            .setMessage(mensaje)
            .setPositiveButton("Aceptar", null)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show()
    }

}