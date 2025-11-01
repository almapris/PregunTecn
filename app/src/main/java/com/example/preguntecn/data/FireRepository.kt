package com.example.preguntecn.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.firestore.firestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FireRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db = Firebase.firestore

    fun currentUserUid(): String? = auth.currentUser?.uid

    fun signIn(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) onResult(true, null) else onResult(false, task.exception?.message)
            }
    }

    fun register(email: String, password: String, nombre: String, isAdmin: Boolean = false, onResult: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser?.uid
                    if (uid == null) {
                        onResult(false, "UID nulo tras registro")
                    } else {
                        createUserDoc(uid, nombre, email, isAdmin) { ok ->
                            if (ok) onResult(true, null) else onResult(false, "Error creando documento de usuario")
                        }
                    }
                } else {
                    onResult(false, task.exception?.message)
                }
            }
    }

    fun signOut() {
        auth.signOut()
    }

    fun createUserDoc(uid: String, nombre: String, email: String, isAdmin: Boolean = false, onComplete: (Boolean) -> Unit) {
        val fecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val data = hashMapOf(
            "nombre" to nombre,
            "email" to email,
            "fechaRegistro" to fecha,
            "puntajeMaximo" to 0,
            "isAdmin" to isAdmin
        )
        db.collection("users").document(uid).set(data)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun setAdmin(uid: String, isAdmin: Boolean, onComplete: (Boolean) -> Unit) {
        db.collection("users").document(uid).update("isAdmin", isAdmin)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun getUser(uid: String, onResult: (Usuario?) -> Unit) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { snap ->
                val u = snapToUsuario(snap)
                onResult(u)
            }
            .addOnFailureListener { onResult(null) }
    }

    fun updateUserMaxScoreIfHigher(score: Int, onComplete: (Boolean) -> Unit) {
        val uid = currentUserUid() ?: return onComplete(false)
        db.collection("users").document(uid).get()
            .addOnSuccessListener { snap ->
                val current = (snap.data?.get("puntajeMaximo") as? Number)?.toInt() ?: 0
                if (score > current) {
                    db.collection("users").document(uid).update("puntajeMaximo", score)
                        .addOnSuccessListener { onComplete(true) }
                        .addOnFailureListener { onComplete(false) }
                } else {
                    onComplete(true)
                }
            }
            .addOnFailureListener { onComplete(false) }
    }

    private fun snapToUsuario(snap: DocumentSnapshot): Usuario? {
        if (!snap.exists()) return null
        val data = snap.data ?: return null
        return Usuario(
            id = snap.id,
            nombre = data["nombre"] as? String ?: "",
            email = data["email"] as? String ?: "",
            fechaRegistro = data["fechaRegistro"] as? String ?: "",
            puntajeMaximo = (data["puntajeMaximo"] as? Number)?.toInt() ?: 0,
            isAdmin = data["isAdmin"] as? Boolean ?: false
        )
    }

    // Preguntas
    fun getPreguntas(onResult: (List<Pregunta>) -> Unit) {
        db.collection("preguntas").get()
            .addOnSuccessListener { qs -> onResult(qsToPreguntas(qs)) }
            .addOnFailureListener { onResult(emptyList()) }
    }

    fun getPreguntaById(id: String, onResult: (Pregunta?) -> Unit) {
        db.collection("preguntas").document(id).get()
            .addOnSuccessListener { snap -> onResult(snapToPregunta(snap)) }
            .addOnFailureListener { onResult(null) }
    }

    fun addPregunta(p: Pregunta, onComplete: (Boolean) -> Unit) {
        val data = hashMapOf(
            "pregunta" to p.pregunta,
            "opciones" to p.opciones,
            "respuestaCorrecta" to p.respuestaCorrecta,
            "categoria" to p.categoria
        )
        db.collection("preguntas").add(data)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun updatePregunta(id: String, p: Pregunta, onComplete: (Boolean) -> Unit) {
        val data = hashMapOf(
            "pregunta" to p.pregunta,
            "opciones" to p.opciones,
            "respuestaCorrecta" to p.respuestaCorrecta,
            "categoria" to p.categoria
        )
        db.collection("preguntas").document(id).set(data)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun deletePregunta(id: String, onComplete: (Boolean) -> Unit) {
        db.collection("preguntas").document(id).delete()
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun getRandomPreguntas(n: Int, onResult: (List<Pregunta>) -> Unit) {
        getPreguntas { list ->
            val shuffled = list.shuffled()
            onResult(if (n <= 0) shuffled else shuffled.take(n))
        }
    }

    fun seedDefaultQuestions(onComplete: (Boolean) -> Unit) {
        // Evitar duplicados básicos: si ya hay 20 o más, no seedear
        getPreguntas { existing ->
            if (existing.size >= 20) {
                onComplete(true)
                return@getPreguntas
            }
            val preguntas = listOf(
                Pregunta(pregunta = "¿Qué estructura almacena pares clave-valor?", opciones = listOf("Lista enlazada", "Árbol binario", "Tabla hash", "Pila"), respuestaCorrecta = 2, categoria = "Estructuras de datos"),
                Pregunta(pregunta = "En programación, ¿qué es un algoritmo?", opciones = listOf("Una base de datos", "Un conjunto de pasos para resolver un problema", "Un lenguaje de programación", "Un sistema operativo"), respuestaCorrecta = 1, categoria = "Algoritmos"),
                Pregunta(pregunta = "¿Qué hace el operador '==' en Kotlin?", opciones = listOf("Compara referencias", "Asigna valores", "Compara igualdad estructural", "Crea un objeto"), respuestaCorrecta = 2, categoria = "Kotlin"),
                Pregunta(pregunta = "¿Qué principio de OOP promueve ocultar detalles internos?", opciones = listOf("Herencia", "Polimorfismo", "Encapsulamiento", "Acoplamiento"), respuestaCorrecta = 2, categoria = "POO"),
                Pregunta(pregunta = "¿Qué significa SQL?", opciones = listOf("Simple Query Language", "Structured Query Language", "Sequential Query Layer", "System Query List"), respuestaCorrecta = 1, categoria = "Bases de datos"),
                Pregunta(pregunta = "¿Qué estructura usa LIFO?", opciones = listOf("Cola", "Pila", "Árbol", "Grafo"), respuestaCorrecta = 1, categoria = "Estructuras de datos"),
                Pregunta(pregunta = "¿Qué comando de Git crea un nuevo repositorio?", opciones = listOf("git clone", "git init", "git push", "git status"), respuestaCorrecta = 1, categoria = "Git"),
                Pregunta(pregunta = "¿Qué ciclo de vida de Activity se llama cuando vuelve al frente?", opciones = listOf("onStop()", "onRestart()", "onDestroy()", "onCreate()"), respuestaCorrecta = 1, categoria = "Android"),
                Pregunta(pregunta = "¿Cuál es la unidad básica de datos en una base relacional?", opciones = listOf("Tabla", "Columna", "Tupla (fila)", "Índice"), respuestaCorrecta = 2, categoria = "Bases de datos"),
                Pregunta(pregunta = "¿Qué estructura recorre nodos con BFS?", opciones = listOf("Árbol binario", "Grafo/árbol usando una cola", "Pila", "Heap"), respuestaCorrecta = 1, categoria = "Algoritmos"),
                Pregunta(pregunta = "¿Qué palabra clave define una clase en Kotlin?", opciones = listOf("object", "class", "fun", "data"), respuestaCorrecta = 1, categoria = "Kotlin"),
                Pregunta(pregunta = "¿Qué método HTTP se usa para crear recursos?", opciones = listOf("GET", "POST", "PUT", "DELETE"), respuestaCorrecta = 1, categoria = "Web"),
                Pregunta(pregunta = "¿Qué es un IDE?", opciones = listOf("Un servidor web", "Un entorno de desarrollo integrado", "Un sistema de archivos", "Un protocolo"), respuestaCorrecta = 1, categoria = "Herramientas"),
                Pregunta(pregunta = "¿Qué estructura usa FIFO?", opciones = listOf("Pila", "Cola", "Lista", "Árbol"), respuestaCorrecta = 1, categoria = "Estructuras de datos"),
                Pregunta(pregunta = "¿Qué tipo de variable no puede cambiar su valor en Kotlin?", opciones = listOf("var", "val", "lateinit var", "mutableList"), respuestaCorrecta = 1, categoria = "Kotlin"),
                Pregunta(pregunta = "¿Qué comando de Git crea una rama nueva?", opciones = listOf("git status", "git checkout -b", "git pull", "git merge"), respuestaCorrecta = 1, categoria = "Git"),
                Pregunta(pregunta = "¿Qué estructura permite búsqueda promedio O(1)?", opciones = listOf("Árbol AVL", "Lista doblemente enlazada", "HashMap", "Cola"), respuestaCorrecta = 2, categoria = "Estructuras de datos"),
                Pregunta(pregunta = "¿Qué patrón separa UI de lógica de negocio?", opciones = listOf("Singleton", "MVC/MVVM", "Adapter", "Observer"), respuestaCorrecta = 1, categoria = "Arquitectura"),
                Pregunta(pregunta = "¿Qué hace una sentencia SELECT en SQL?", opciones = listOf("Elimina registros", "Actualiza registros", "Inserta registros", "Consulta datos"), respuestaCorrecta = 3, categoria = "Bases de datos"),
                Pregunta(pregunta = "¿Qué es un bucle 'for' en programación?", opciones = listOf("Una función", "Una estructura de repetición", "Un tipo de dato", "Un compilador"), respuestaCorrecta = 1, categoria = "Programación"),
            )

            var success = 0
            var completed = 0
            preguntas.forEach { p ->
                addPregunta(p) { ok ->
                    if (ok) success++
                    completed++
                    if (completed >= preguntas.size) onComplete(success > 0)
                }
            }
        }
    }

    private fun qsToPreguntas(qs: QuerySnapshot): List<Pregunta> {
        return qs.documents.mapNotNull { snapToPregunta(it) }
    }

    private fun snapToPregunta(snap: DocumentSnapshot): Pregunta? {
        if (!snap.exists()) return null
        val data = snap.data ?: return null
        val opciones = (data["opciones"] as? List<*>)?.map { it?.toString() ?: "" } ?: emptyList()
        return Pregunta(
            id = snap.id,
            pregunta = data["pregunta"] as? String ?: "",
            opciones = opciones,
            respuestaCorrecta = (data["respuestaCorrecta"] as? Number)?.toInt() ?: 0,
            categoria = data["categoria"] as? String
        )
    }
}