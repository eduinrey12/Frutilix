package com.example.frutilix.presentacion.inicio

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.frutilix.core.di.ContenedorDependencias
import com.example.frutilix.databinding.FragmentInicioBinding
import com.example.frutilix.presentacion.adaptadores.PesajeAdapter
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class InicioFragment : Fragment() {

    private var _binding: FragmentInicioBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: InicioViewModel
    private lateinit var adaptador: PesajeAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, saved: Bundle?): View {
        _binding = FragmentInicioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val contenedor = ContenedorDependencias(requireContext())
        viewModel = InicioViewModel(contenedor.obtenerHistorialUseCase)

        configurarRecycler()
        suscribirALosDatos()
    }

    private fun configurarRecycler() {
        adaptador = PesajeAdapter(emptyList())
        binding.recyclerPesajes.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = adaptador
        }
    }

    private fun suscribirALosDatos() {
        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            when (estado) {
                is InicioEstado.Cargando -> {
                }
                is InicioEstado.Exito -> {
                    adaptador.actualizarLista(estado.lista)
                    binding.txtSubtitulo.text = "Total: ${estado.lista.size} registros"
                }
                is InicioEstado.Error -> {
                    Toast.makeText(context, estado.mensaje, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val uid = Firebase.auth.currentUser?.uid ?: ""
        viewModel.cargarHistorial(uid)
    }

    override fun onPause() {
        super.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}