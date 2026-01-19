package com.example.frutilix.datos.repositorios

import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

class AutenticacionRepositorioImpl {

    private val auth = Firebase.auth
    private val db = Firebase.firestore
    suspend fun autenticarYGuardar(account: GoogleSignInAccount): Boolean {
        return try {
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)

            val authResult = auth.signInWithCredential(credential).await()
            val usuario = authResult.user ?: return false

            val docRef = db.collection("usuarios").document(usuario.uid)
            val snapshot = docRef.get().await()

            if (snapshot.exists()) {
                docRef.update("ultimoAcceso", FieldValue.serverTimestamp()).await()
            } else {
                val datosUsuario = hashMapOf(
                    "uid" to usuario.uid,
                    "email" to (usuario.email ?: ""),
                    "nombre" to (usuario.displayName ?: "Sin Nombre"),
                    "fotoUrl" to (usuario.photoUrl?.toString() ?: ""),
                    "fechaCreacion" to FieldValue.serverTimestamp(),
                    "ultimoAcceso" to FieldValue.serverTimestamp(),
                    "rol" to "usuario"
                )
                docRef.set(datosUsuario).await()
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}