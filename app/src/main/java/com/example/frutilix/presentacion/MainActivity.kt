package com.example.frutilix.presentacion

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.frutilix.R
import com.example.frutilix.databinding.ActividadLoginBinding
import com.example.frutilix.datos.repositorios.AutenticacionRepositorioImpl
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActividadLoginBinding
    private lateinit var googleSignInClient: GoogleSignInClient

    private val authRepositorio = AutenticacionRepositorioImpl()

    private val launcherGoogle = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)!!
                procesarLoginConArquitectura(account)
            } catch (e: ApiException) {
                mostrarMensaje("Fallo Google: ${e.statusCode}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Firebase.auth.currentUser != null) {
            irAlHome()
            return
        }

        binding = ActividadLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarGoogleClient()

        binding.btnGoogleLogin.setOnClickListener {
            val intent = googleSignInClient.signInIntent
            launcherGoogle.launch(intent)
        }
    }

    private fun configurarGoogleClient() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun procesarLoginConArquitectura(account: GoogleSignInAccount) {
        lifecycleScope.launch {
            // Llamamos a la lógica que ahora reside en el Repositorio de Datos
            val exito = authRepositorio.autenticarYGuardar(account)
            if (exito) {
                Log.d("Frutilix", "Login procesado con éxito")
                irAlHome()
            } else {
                mostrarMensaje("Error en la autenticación con el servidor")
            }
        }
    }

    private fun irAlHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun mostrarMensaje(texto: String) {
        Toast.makeText(this, texto, Toast.LENGTH_SHORT).show()
    }
}