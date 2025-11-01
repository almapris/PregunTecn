package com.example.preguntecn.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.preguntecn.R
import com.example.preguntecn.data.FireRepository
import com.example.preguntecn.ui.menu.MenuActivity
import com.google.android.material.textfield.TextInputEditText

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val nombreInput = findViewById<TextInputEditText>(R.id.inputNombre)
        val emailInput = findViewById<TextInputEditText>(R.id.inputEmail)
        val passInput = findViewById<TextInputEditText>(R.id.inputPassword)
        val btnCrear = findViewById<Button>(R.id.btnCrearCuenta)

        btnCrear.setOnClickListener {
            val nombre = nombreInput.text?.toString()?.trim().orEmpty()
            val email = emailInput.text?.toString()?.trim().orEmpty()
            val pass = passInput.text?.toString()?.trim().orEmpty()
            if (nombre.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Completá todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            FireRepository.register(email, pass, nombre) { ok, err ->
                if (ok) {
                    startActivity(Intent(this, MenuActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, err ?: "Error al crear cuenta", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}