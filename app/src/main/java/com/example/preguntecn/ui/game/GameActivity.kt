package com.example.preguntecn.ui.game

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.preguntecn.R
import com.example.preguntecn.data.FireRepository
import com.example.preguntecn.data.Pregunta

class GameActivity : AppCompatActivity() {
    private val N_QUESTIONS = 20
    private var preguntas: List<Pregunta> = emptyList()
    private var index = 0
    private var score = 0

    private lateinit var txtPregunta: TextView
    private lateinit var txtProgreso: TextView
    private lateinit var btnOpt1: Button
    private lateinit var btnOpt2: Button
    private lateinit var btnOpt3: Button
    private lateinit var btnOpt4: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        txtPregunta = findViewById(R.id.txtPregunta)
        txtProgreso = findViewById(R.id.txtProgreso)
        btnOpt1 = findViewById(R.id.btnOpt1)
        btnOpt2 = findViewById(R.id.btnOpt2)
        btnOpt3 = findViewById(R.id.btnOpt3)
        btnOpt4 = findViewById(R.id.btnOpt4)

        FireRepository.getRandomPreguntas(N_QUESTIONS) { list ->
            preguntas = list
            index = 0
            score = 0
            if (preguntas.isEmpty()) {
                Toast.makeText(this, "No hay preguntas", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                render()
            }
        }

        val handler: (Int) -> Unit = { selected ->
            val p = preguntas[index]
            val correct = p.respuestaCorrecta
            if (selected == correct) {
                score++
                Toast.makeText(this, "Correcto!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Incorrecto", Toast.LENGTH_SHORT).show()
            }
            index++
            if (index >= preguntas.size) {
                val intent = Intent(this, ResultActivity::class.java)
                intent.putExtra(ResultActivity.EXTRA_SCORE, score)
                intent.putExtra(ResultActivity.EXTRA_TOTAL, preguntas.size)
                startActivity(intent)
                finish()
            } else {
                render()
            }
        }

        btnOpt1.setOnClickListener { handler(0) }
        btnOpt2.setOnClickListener { handler(1) }
        btnOpt3.setOnClickListener { handler(2) }
        btnOpt4.setOnClickListener { handler(3) }
    }

    private fun render() {
        val p = preguntas[index]
        txtPregunta.text = p.pregunta
        txtProgreso.text = "Pregunta ${index + 1} de ${preguntas.size}"
        // Puntuación visible solo en la pantalla de resultado, no en juego
        val ops = p.opciones
        if (ops.size >= 4) {
            btnOpt1.text = ops[0]
            btnOpt2.text = ops[1]
            btnOpt3.text = ops[2]
            btnOpt4.text = ops[3]
        }
    }
}