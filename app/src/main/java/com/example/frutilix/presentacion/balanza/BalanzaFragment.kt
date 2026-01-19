package com.example.frutilix.presentacion.balanza

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.frutilix.R
import com.example.frutilix.core.di.ContenedorDependencias
import com.example.frutilix.core.utilidades.CalculosPeso
import com.example.frutilix.databinding.FragmentBalanzaBinding
import com.example.frutilix.dominio.modelos.Fruta
import com.example.frutilix.dominio.modelos.Pesaje
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import java.text.SimpleDateFormat
import java.util.*

class BalanzaFragment : Fragment() {

    private var _binding: FragmentBalanzaBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: BalanzaViewModel
    private val contenedor by lazy { ContenedorDependencias(requireContext()) }

    private var bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()

    // Ahora estaConectado puede ser manejado por el ViewModel, pero lo dejamos
    // como bandera simple para el botón de la interfaz.
    private var estaConectado = false

    private var frutaSeleccionada: Fruta? = null
    private var listaFrutas: List<Fruta> = emptyList()

    private var dialogoGuardar: AlertDialog? = null
    private var txtDialogPeso: TextView? = null

    private val requestBluetoothPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.entries.all { it.value }) mostrarDialogoDispositivos()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, saved: Bundle?): View {
        _binding = FragmentBalanzaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = BalanzaViewModel(
            contenedor.validarRangoPesoUseCase,
            contenedor.conectarBalanzaUseCase,
            contenedor.pesajeRepositorio
        )

        configurarEventos()
        suscribirAEstados()
        cargarFrutas()
    }

    private fun configurarEventos() {
        binding.btnConectar.setOnClickListener {
            if (estaConectado) desconectar() else verificarPermisos()
        }
        binding.btnEncerar.setOnClickListener {
            contenedor.pesajeRepositorio.enviarComandoEncerar()
        }
        binding.btnCambiarFruta.setOnClickListener { mostrarDialogoSeleccionFruta() }
    }

    private fun suscribirAEstados() {
        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            when (estado) {
                is BalanzaEstado.Pesando -> actualizarUIPesaje(estado)
                is BalanzaEstado.RetirarPlato -> mostrarAlertaRetiro()
                is BalanzaEstado.Desconectado -> resetearUI()
                else -> {}
            }
        }

        viewModel.nombreDispositivo.observe(viewLifecycleOwner) { nombre ->
            estaConectado = true
            actualizarEstadoConexionUI(true, "Conectado")
            binding.txtNombreDispositivo.text = nombre
        }

        viewModel.errorConexion.observe(viewLifecycleOwner) { mensaje ->
            Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
            desconectar()
        }
    }

    private fun actualizarUIPesaje(estado: BalanzaEstado.Pesando) {
        binding.txtPesoActual.text = CalculosPeso.formatearPeso(estado.peso)
        binding.txtUltimaActualizacion.text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        actualizarIndicadorEstabilidad(estado.tipoRango)

        if (dialogoGuardar?.isShowing == true) {
            txtDialogPeso?.text = "${CalculosPeso.formatearPeso(estado.peso)} kg"
        }

        if (estado.mostrarDialogo) {
            mostrarDialogoGuardado(estado.peso)
        } else {
            dialogoGuardar?.dismiss()
        }
    }

    private fun mostrarAlertaRetiro() {
        binding.cardDisplayBalanza.setCardBackgroundColor(Color.parseColor("#FFC107"))
        binding.lblUnidad.text = "¡RETIRE EL PLATO!"
        binding.lblUnidad.setTextColor(Color.BLACK)
        binding.txtPesoActual.setTextColor(Color.BLACK)
        binding.btnEncerar.isEnabled = false
        binding.btnCambiarFruta.isEnabled = false
        binding.indicadorEstabilidad.visibility = View.GONE
    }

    private fun resetearUI() {
        binding.cardDisplayBalanza.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.primario_alt))
        binding.txtPesoActual.text = "0.00"
        binding.txtPesoActual.setTextColor(Color.WHITE)

        val fruta = frutaSeleccionada
        binding.lblUnidad.text = if (fruta != null) "Rango: ${fruta.pesoMin}kg - ${fruta.pesoMax}kg" else "kilogramos"
        binding.lblUnidad.setTextColor(Color.WHITE)

        binding.btnEncerar.isEnabled = estaConectado
        binding.btnCambiarFruta.isEnabled = true
    }

    private fun mostrarDialogoGuardado(peso: Double) {
        if (dialogoGuardar?.isShowing == true) return

        val v = LayoutInflater.from(requireContext()).inflate(R.layout.dialogo_guardar_pesaje, null)
        txtDialogPeso = v.findViewById(R.id.dialogPesoTiempoReal)
        v.findViewById<TextView>(R.id.dialogNombreFruta).text = frutaSeleccionada?.nombre
        txtDialogPeso?.text = "${CalculosPeso.formatearPeso(peso)} kg"

        dialogoGuardar = AlertDialog.Builder(requireContext(), R.style.CustomDialogTheme)
            .setView(v)
            .setCancelable(false)
            .create()

        v.findViewById<MaterialButton>(R.id.btnConfirmarGuardar).setOnClickListener {
            val pesoTexto = txtDialogPeso?.text.toString()
                .replace(" kg", "")
                .replace(",", ".")

            val pesoActualizado = pesoTexto.toDoubleOrNull() ?: 0.0
            fijarPesajeYGuardar(pesoActualizado)
        }

        v.findViewById<MaterialButton>(R.id.btnCancelarGuardar).setOnClickListener {
            dialogoGuardar?.dismiss()
        }

        dialogoGuardar?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialogoGuardar?.show()
    }

    private fun fijarPesajeYGuardar(peso: Double) {
        val fruta = frutaSeleccionada ?: return
        val pesaje = Pesaje(
            idUsuario = Firebase.auth.currentUser?.uid ?: "",
            idFruta = fruta.id,
            nombreFruta = fruta.nombre,
            pesoRegistrado = peso
        )

        contenedor.pesajeRepositorio.guardarPesaje(pesaje) {
            if (isAdded && context != null) {
                Toast.makeText(requireContext(), "Registro guardado correctamente", Toast.LENGTH_SHORT).show()
            }
        }
        viewModel.confirmarGuardadoYNotificarRetiro()
        dialogoGuardar?.dismiss()
    }

    private fun actualizarIndicadorEstabilidad(tipo: Int) {
        binding.indicadorEstabilidad.visibility = if (tipo > 0) View.VISIBLE else View.GONE
        when (tipo) {
            1 -> {
                binding.txtEstabilidad.text = "Peso insuficiente"
                binding.txtEstabilidad.setTextColor(ContextCompat.getColor(requireContext(), R.color.aviso))
                binding.circuloEstabilidad.setBackgroundResource(R.drawable.bg_indicador_aviso)
            }
            2 -> {
                binding.txtEstabilidad.text = "Peso estable"
                binding.txtEstabilidad.setTextColor(ContextCompat.getColor(requireContext(), R.color.primario))
                binding.circuloEstabilidad.setBackgroundResource(R.drawable.bg_indicador_estable)
            }
            3 -> {
                binding.txtEstabilidad.text = "Peso excedente"
                binding.txtEstabilidad.setTextColor(ContextCompat.getColor(requireContext(), R.color.error))
                binding.circuloEstabilidad.setBackgroundResource(R.drawable.bg_indicador_error)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun mostrarDialogoDispositivos() {
        val devices = bluetoothAdapter?.bondedDevices?.toList() ?: emptyList()
        val names = devices.map { "${it.name}\n${it.address}" }

        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialogo_buscar_fruta, null)
        val listView = dialogView.findViewById<ListView>(R.id.listaFrutas)
        listView.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, names)

        val dialog = AlertDialog.Builder(requireContext()).setTitle("Seleccionar Balanza").setView(dialogView).create()
        listView.setOnItemClickListener { _, _, i, _ ->
            conectarADispositivo(devices[i])
            dialog.dismiss()
        }
        dialog.window?.setBackgroundDrawableResource(R.color.fondo_2)
        dialog.show()
    }

    private fun mostrarDialogoSeleccionFruta() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialogo_buscar_fruta, null)
        val listView = dialogView.findViewById<ListView>(R.id.listaFrutas)
        val nombresFrutas = listaFrutas.map { it.nombre }
        listView.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, nombresFrutas)

        val dialog = AlertDialog.Builder(requireContext()).setTitle("Seleccionar Fruta").setView(dialogView).create()
        listView.setOnItemClickListener { _, _, i, _ ->
            actualizarFrutaUI(listaFrutas[i])
            dialog.dismiss()
        }
        dialog.window?.setBackgroundDrawableResource(R.color.fondo_2)
        dialog.show()
    }

    private fun conectarADispositivo(device: BluetoothDevice) {
        binding.txtEstadoConexion.text = "Conectando..."
        viewModel.conectarBalanza(device)
    }

    private fun actualizarEstadoConexionUI(conectado: Boolean, msg: String) {
        binding.txtEstadoConexion.text = msg
        if (conectado) {
            binding.indicadorEstado.setBackgroundResource(R.drawable.bg_indicador_estado_conectado)
            binding.btnConectar.text = "Desconectar"
            binding.btnEncerar.isEnabled = true
        } else {
            binding.indicadorEstado.setBackgroundResource(R.drawable.bg_indicador_estado)
            binding.btnConectar.text = "Conectar"
            binding.btnEncerar.isEnabled = false
        }
    }

    private fun verificarPermisos() {
        val permisos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN)
        } else {
            arrayOf(Manifest.permission.BLUETOOTH, Manifest.permission.BLUETOOTH_ADMIN)
        }
        requestBluetoothPermissions.launch(permisos)
    }

    private fun desconectar() {
        estaConectado = false
        contenedor.pesajeRepositorio.detenerLectura()
        resetearUI()
        actualizarEstadoConexionUI(false, "Desconectado")
    }

    private fun cargarFrutas() {
        contenedor.frutaRepositorio.obtenerFrutasEnTiempoReal { lista ->
            listaFrutas = lista
            if (frutaSeleccionada == null && lista.isNotEmpty()) {
                actualizarFrutaUI(lista[0])
            }
        }
    }

    private fun actualizarFrutaUI(fruta: Fruta) {
        frutaSeleccionada = fruta
        binding.txtFrutaSeleccionada.text = fruta.nombre
        binding.lblUnidad.text = "Rango: ${fruta.pesoMin}kg - ${fruta.pesoMax}kg"
        viewModel.actualizarFrutaSeleccionada(fruta)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}