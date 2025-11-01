package com.example.preguntecn.data

data class Pregunta(
    var id: String? = null,
    val pregunta: String = "",
    val opciones: List<String> = listOf(),
    val respuestaCorrecta: Int = 0,
    val categoria: String? = null
)