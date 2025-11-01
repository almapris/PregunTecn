package com.example.preguntecn.ui.menu

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.preguntecn.R
import com.example.preguntecn.data.FireRepository
import com.example.preguntecn.ui.auth.LoginActivity
import com.example.preguntecn.ui.game.GameActivity
import com.example.preguntecn.ui.questions.AdminQuestionsActivity

class MenuActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        // Título con énfasis de color en "Tecn"
        val titleView = findViewById<android.widget.TextView>(R.id.titleMenu)
        val fullTitle = "PregunTecn"
        val span = android.text.SpannableString(fullTitle)
        val start = fullTitle.indexOf("Tecn")
        if (start >= 0) {
            span.setSpan(
                android.text.style.ForegroundColorSpan(getColor(R.color.blue_primary)),
                start,
                start + 4,
                android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        titleView.text = span

        val btnJugar = findViewById<Button>(R.id.btnJugar)
        val btnAdmin = findViewById<Button>(R.id.btnAdmin)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        btnJugar.setOnClickListener {
            startActivity(Intent(this, GameActivity::class.java))
        }

        btnAdmin.setOnClickListener {
            startActivity(Intent(this, AdminQuestionsActivity::class.java))
        }

        btnLogout.setOnClickListener {
            FireRepository.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        // Control de visibilidad de botón admin
        val uid = FireRepository.currentUserUid()
        if (uid == null) {
            btnAdmin.visibility = View.GONE
        } else {
            FireRepository.getUser(uid) { user ->
                btnAdmin.visibility = if (user?.isAdmin == true) View.VISIBLE else View.GONE
            }
        }
    }
}