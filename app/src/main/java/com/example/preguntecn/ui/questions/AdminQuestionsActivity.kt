package com.example.preguntecn.ui.questions

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.preguntecn.R
import com.example.preguntecn.data.FireRepository
import com.example.preguntecn.data.Pregunta
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.button.MaterialButton

class AdminQuestionsActivity : AppCompatActivity() {
    private lateinit var recycler: RecyclerView
    private lateinit var adapter: QuestionsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_questions)

        recycler = findViewById(R.id.recyclerPreguntas)
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = QuestionsAdapter(onEdit = { p ->
            val intent = Intent(this, QuestionFormActivity::class.java)
            intent.putExtra(QuestionFormActivity.EXTRA_ID, p.id)
            startActivity(intent)
        }, onDelete = { p ->
            val id = p.id
            if (id != null) {
                FireRepository.deletePregunta(id) { ok ->
                    if (ok) {
                        Toast.makeText(this, "Pregunta eliminada", Toast.LENGTH_SHORT).show()
                        loadData()
                    } else {
                        Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
        recycler.adapter = adapter

        val fab = findViewById<FloatingActionButton>(R.id.fabAdd)
        fab.setOnClickListener {
            startActivity(Intent(this, QuestionFormActivity::class.java))
        }

        val btnSeed = findViewById<MaterialButton>(R.id.btnSeed)
        btnSeed.setOnClickListener {
            FireRepository.seedDefaultQuestions { ok ->
                if (ok) {
                    Toast.makeText(this, "Preguntas de ejemplo cargadas", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(this, "Error al cargar preguntas", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        FireRepository.getPreguntas { list ->
            adapter.submitList(list)
        }
    }
}