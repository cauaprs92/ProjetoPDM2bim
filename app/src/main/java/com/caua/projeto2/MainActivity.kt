package com.caua.projeto2

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.caua.projeto2.databinding.ActivityMainBinding
import com.caua.projeto2.databinding.DialogCadastroTurmaBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

// Data Classes para o Firebase
data class Turma(
    val id: String = "",
    val nome: String = "",
    val professorId: String = "",
    val turno: String = "",
    val serie: String = ""
)

data class Aluno(
    val id: String = "",
    val nome: String = "",
    val ra: String = "",
    val turmaId: String = ""
)

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val repository = PresencaRepository()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Garantir que o usuário está "logado" para poder escrever no banco
        if (auth.currentUser == null) {
            auth.signInAnonymously().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("Firebase", "Login anônimo bem-sucedido")
                    setupFirebaseListeners()
                } else {
                    Log.e("Firebase", "Falha no login anônimo", task.exception)
                    Toast.makeText(this, "Erro de conexão com Firebase", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            setupFirebaseListeners()
        }

        setupClickListeners()
    }

    private fun setupFirebaseListeners() {
        repository.getTurmasCount(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                binding.tvTotalTurmas.text = snapshot.childrenCount.toString()
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        repository.getAlunosCount(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                binding.tvTotalAlunos.text = snapshot.childrenCount.toString()
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun setupClickListeners() {
        binding.cardRegistrarPresenca.setOnClickListener {
            startActivity(Intent(this, RegistrarPresencaActivity::class.java))
        }

        binding.cardNovaAula.setOnClickListener {
            Toast.makeText(this, "Funcionalidade em desenvolvimento", Toast.LENGTH_SHORT).show()
        }

        binding.cardRelatorio.setOnClickListener {
            startActivity(Intent(this, RelatorioActivity::class.java))
        }

        binding.fabAdd.setOnClickListener {
            showDialogCadastroTurma()
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_turmas -> {
                    Toast.makeText(this, "Lista de Turmas em breve", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_relatorios -> {
                    startActivity(Intent(this, RelatorioActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun showDialogCadastroTurma() {
        val dialogBinding = DialogCadastroTurmaBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()
        
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.btnSalvarTurma.setOnClickListener {
            val nomeTurma = dialogBinding.etNomeTurma.text.toString()
            val turno = dialogBinding.dropdownTurno.text.toString()
            val serie = dialogBinding.dropdownSerie.text.toString()

            if (nomeTurma.isNotEmpty()) {
                repository.cadastrarTurma(nomeTurma, turno, serie) { success ->
                    if (success) {
                        Toast.makeText(this, "Turma $nomeTurma cadastrada!", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    } else {
                        Toast.makeText(this, "Erro no banco", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                dialogBinding.etNomeTurma.error = "Digite o nome"
            }
        }

        dialogBinding.ivFechar.setOnClickListener { dialog.dismiss() }
        dialogBinding.btnCancelar.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }
}

class PresencaRepository {
    private val database = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

    fun cadastrarTurma(nome: String, turno: String, serie: String, onComplete: (Boolean) -> Unit) {
        val turmaId = database.child("turmas").push().key ?: return
        val professorId = auth.currentUser?.uid ?: "professor_demo_id"
        val turma = Turma(id = turmaId, nome = nome, professorId = professorId, turno = turno, serie = serie)

        database.child("turmas").child(turmaId).setValue(turma)
            .addOnCompleteListener { task -> onComplete(task.isSuccessful) }
    }

    fun getTurmasCount(listener: ValueEventListener) {
        database.child("turmas").addValueEventListener(listener)
    }

    fun getAlunosCount(listener: ValueEventListener) {
        database.child("alunos").addValueEventListener(listener)
    }

    fun getAlunos(listener: ValueEventListener) {
        database.child("alunos").addValueEventListener(listener)
    }

    fun cadastrarAluno(nome: String, ra: String, turmaId: String, onComplete: (Boolean) -> Unit) {
        val alunoId = database.child("alunos").push().key ?: return
        val aluno = Aluno(id = alunoId, nome = nome, ra = ra, turmaId = turmaId)
        
        database.child("alunos").child(alunoId).setValue(aluno)
            .addOnCompleteListener { task -> onComplete(task.isSuccessful) }
    }
}
