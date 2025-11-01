package com.example.preguntecn.data

data class Usuario(
    var id: String? = null,
    val nombre: String = "",
    val email: String = "",
    val fechaRegistro: String = "",
    val puntajeMaximo: Int = 0,
    val isAdmin: Boolean = false
)