package com.amaurypm.ireaderqrcm.fragments

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.amaurypm.ireaderqrcm.R
import com.amaurypm.ireaderqrcm.databinding.FragmentMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainFragment : Fragment() {

    private var _binding: FragmentMainBinding? = null
    private val binding get() = _binding!!

    private var cameraPermissionGranted = false

    private val permissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ){ isGranted ->
        if(isGranted){
            //Sí se concedió
            actionPermissionGranted()
        }else{
            //Se negó el permiso
            //Revisamos si podemos dar una explicación
            if(shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)){
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Permiso requerido")
                    .setMessage("Solamente se requiere el permiso para leer códigos QR")
                    .setPositiveButton("Aceptar"){ _, _ ->
                        updateOrRequestPermission()
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }else{
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Permiso negado permanentemente")
                    .setMessage("El permiso se ha negado permanentemente. " +
                            "Puede activarlo manualmente en la configuración de la aplicación.")
                    .setPositiveButton("Ir a configuración"){ _, _ ->
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", requireContext().packageName, null)
                        }
                        startActivity(intent)
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMainBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.ivCamara.setOnClickListener {
            updateOrRequestPermission()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun updateOrRequestPermission(){

        //Revisamos si tenemos el permiso
        cameraPermissionGranted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if(cameraPermissionGranted){
            //Sí lo tenemos
            actionPermissionGranted()
        }else{
            //Hay que pedir el permiso
            permissionsLauncher.launch(
                Manifest.permission.CAMERA
            )
        }

    }

    private fun actionPermissionGranted(){
        requireActivity().supportFragmentManager.beginTransaction().replace(
            R.id.fcvMain,
            ScannerFragment()
        ).addToBackStack(null).commit()
    }

}