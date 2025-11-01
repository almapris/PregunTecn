package com.example.preguntecn.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.preguntecn.R
import com.example.preguntecn.data.FireRepository
import com.example.preguntecn.ui.menu.MenuActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val emailInput = findViewById<TextInputEditText>(R.id.inputEmail)
        val passInput = findViewById<TextInputEditText>(R.id.inputPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val linkRegister = findViewById<TextView>(R.id.linkRegister)

        btnLogin.setOnClickListener {
            val email = emailInput.text?.toString()?.trim().orEmpty()
            val pass = passInput.text?.toString()?.trim().orEmpty()
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Ingresá email y contraseña", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // Credenciales de admin
            val adminEmail = "admin@gmail.com"
            val adminNewPass = "admin1"
            FireRepository.signIn(email, pass) { ok, err ->
                if (ok) {
                    // Si es el admin, asegurar flag isAdmin y documento
                    val uid = FireRepository.currentUserUid()
                    if (email.equals(adminEmail, ignoreCase = true) && uid != null) {
                        FireRepository.getUser(uid) { u ->
                            if (u == null) {
                                FireRepository.createUserDoc(uid, nombre = "Admin", email = adminEmail, isAdmin = true) { }
                            } else if (!u.isAdmin) {
                                FireRepository.setAdmin(uid, true) { }
                            }
                        }
                    }
                    startActivity(Intent(this, MenuActivity::class.java))
                    finish()
                } else {
                    if (email.equals(adminEmail, ignoreCase = true) && pass == adminNewPass) {
                        // Intentar crear el admin con la nueva contraseña
                        FireRepository.register(email, pass, nombre = "Admin", isAdmin = true) { regOk, regErr ->
                            if (regOk) {
                                Toast.makeText(this, "Admin creado y sesión iniciada", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this, MenuActivity::class.java))
                                finish()
                            } else {
                                // Si ya existe con la contraseña anterior, migrar a la nueva
                                FireRepository.signIn(adminEmail, adminNewPass) { okOld, errOld ->
                                    if (okOld) {
                                        val current = FirebaseAuth.getInstance().currentUser
                                        current?.updatePassword(adminNewPass)?.addOnCompleteListener { upTask ->
                                            val uid = FireRepository.currentUserUid()
                                            if (uid != null) {
                                                FireRepository.setAdmin(uid, true) { }
                                            }
                                            if (upTask.isSuccessful) {
                                                Toast.makeText(this, "Contraseña del admin actualizada", Toast.LENGTH_SHORT).show()
                                                startActivity(Intent(this, MenuActivity::class.java))
                                                finish()
                                            } else {
                                                Toast.makeText(this, "No se pudo actualizar la contraseña del admin", Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    } else {
                                        Toast.makeText(this, regErr ?: (errOld ?: "No se pudo crear/migrar admin"), Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        }
                    } else {
                        Toast.makeText(this, err ?: "Error al iniciar sesión", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        linkRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}