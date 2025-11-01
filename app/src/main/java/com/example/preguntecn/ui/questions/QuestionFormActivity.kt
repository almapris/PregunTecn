package com.example.preguntecn.ui.questions

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.preguntecn.R
import com.example.preguntecn.data.FireRepository
import com.example.preguntecn.data.Pregunta
import com.google.android.material.textfield.TextInputEditText

class QuestionFormActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_ID = "extra_id"
    }

    private var editingId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_question_form)

        editingId = intent.getStringExtra(EXTRA_ID)

        val inputPregunta = findViewById<TextInputEditText>(R.id.inputPregunta)
        val inputOpt1 = findViewById<TextInputEditText>(R.id.inputOpt1)
        val inputOpt2 = findViewById<TextInputEditText>(R.id.inputOpt2)
        val inputOpt3 = findViewById<TextInputEditText>(R.id.inputOpt3)
        val inputOpt4 = findViewById<TextInputEditText>(R.id.inputOpt4)
        val inputCorrecta = findViewById<TextInputEditText>(R.id.inputCorrecta)
        val inputCategoria = findViewById<TextInputEditText>(R.id.inputCategoria)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)

        // Cargar si se edita
        val id = editingId
        if (id != null) {
            FireRepository.getPreguntaById(id) { p ->
                if (p != null) {
                    inputPregunta.setText(p.pregunta)
                    val ops = p.opciones
                    if (ops.size >= 4) {
                        inputOpt1.setText(ops[0])
                        inputOpt2.setText(ops[1])
                        inputOpt3.setText(ops[2])
                        inputOpt4.setText(ops[3])
                    }
                    inputCorrecta.setText(p.respuestaCorrecta.toString())
                    inputCategoria.setText(p.categoria ?: "")
                }
            }
        }

        btnGuardar.setOnClickListener {
            val pregunta = inputPregunta.text?.toString()?.trim().orEmpty()
            val opt1 = inputOpt1.text?.toString()?.trim().orEmpty()
            val opt2 = inputOpt2.text?.toString()?.trim().orEmpty()
            val opt3 = inputOpt3.text?.toString()?.trim().orEmpty()
            val opt4 = inputOpt4.text?.toString()?.trim().orEmpty()
            val correctaStr = inputCorrecta.text?.toString()?.trim().orEmpty()
            val categoria = inputCategoria.text?.toString()?.trim()

            if (pregunta.isEmpty() || opt1.isEmpty() || opt2.isEmpty() || opt3.isEmpty() || opt4.isEmpty() || correctaStr.isEmpty()) {
                Toast.makeText(this, "Completá todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val correcta = correctaStr.toIntOrNull()
            if (correcta == null || correcta !in 0..3) {
                Toast.makeText(this, "Respuesta correcta debe ser 0,1,2 o 3", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val p = Pregunta(
                pregunta = pregunta,
                opciones = listOf(opt1, opt2, opt3, opt4),
                respuestaCorrecta = correcta,
                categoria = categoria
            )

            val eid = editingId
            if (eid == null) {
                FireRepository.addPregunta(p) { ok ->
                    Toast.makeText(this, if (ok) "Pregunta creada" else "Error al crear", Toast.LENGTH_SHORT).show()
                    if (ok) finish()
                }
            } else {
                FireRepository.updatePregunta(eid, p) { ok ->
                    Toast.makeText(this, if (ok) "Pregunta actualizada" else "Error al actualizar", Toast.LENGTH_SHORT).show()
                    if (ok) finish()
                }
            }
        }
    }
}