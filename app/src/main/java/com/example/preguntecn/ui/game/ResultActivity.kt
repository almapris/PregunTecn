package com.example.preguntecn.ui.game

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.preguntecn.R
import com.example.preguntecn.ui.menu.MenuActivity

class ResultActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_SCORE = "extra_score"
        const val EXTRA_TOTAL = "extra_total"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val score = intent.getIntExtra(EXTRA_SCORE, 0)
        val total = intent.getIntExtra(EXTRA_TOTAL, 0)

        val txtTitle = findViewById<TextView>(R.id.txtTitle)
        val txtResultado = findViewById<TextView>(R.id.txtResultado)
        val btnMenu = findViewById<Button>(R.id.btnMenu)
        val btnRepetir = findViewById<Button>(R.id.btnRepetir)

        txtTitle.text = "¡Juego terminado!"
        txtResultado.text = "$score / $total"

        // Actualiza puntaje máximo si corresponde
        com.example.preguntecn.data.FireRepository.updateUserMaxScoreIfHigher(score) { }

        btnMenu.setOnClickListener {
            startActivity(Intent(this, MenuActivity::class.java))
            finish()
        }

        btnRepetir.setOnClickListener {
            startActivity(Intent(this, GameActivity::class.java))
            finish()
        }
    }
}