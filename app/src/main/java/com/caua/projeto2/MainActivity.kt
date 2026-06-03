package com.caua.projeto2

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.caua.projeto2.databinding.ActivityMainBinding
import com.caua.projeto2.databinding.DialogCadastroTurmaBinding
import com.caua.projeto2.databinding.ItemTurmaBinding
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
    val serie: String = "",
    val alunosCount: Int = 0,
    val presencaMedia: Int = 0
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
    private val turmasRecentes = mutableListOf<Turma>()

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

        setupRecyclerView()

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

    private fun setupRecyclerView() {
        binding.rvAulasRecentes.layoutManager = LinearLayoutManager(this)
        binding.rvAulasRecentes.adapter = TurmasAdapter(turmasRecentes)
        
        // Dados de teste para aulas recentes
        turmasRecentes.clear()
        turmasRecentes.add(Turma("1", "3º Ano A - Matemática", "", "Manhã", "3º", 32, 87))
        turmasRecentes.add(Turma("2", "2º Ano B - Física", "", "Tarde", "2º", 28, 92))
        turmasRecentes.add(Turma("3", "1º Ano C - Álgebra", "", "Manhã", "1º", 35, 75))
        binding.rvAulasRecentes.adapter?.notifyDataSetChanged()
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
            showDialogCadastroTurma() // Facilitando o acesso por enquanto
        }

        binding.cardRelatorio.setOnClickListener {
            startActivity(Intent(this, RelatorioActivity::class.java))
        }

        binding.fabAdd.setOnClickListener {
            showDialogCadastroTurma()
        }

        binding.ivAvatar.setOnClickListener {
            Toast.makeText(this, "Perfil do Professor: Carlos Oliveira", Toast.LENGTH_SHORT).show()
        }

        binding.tvVerTodas.setOnClickListener {
            startActivity(Intent(this, TurmasActivity::class.java))
        }

        binding.bottomNav.selectedItemId = R.id.nav_home
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    Toast.makeText(this, "Você já está no Início", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_turmas -> {
                    startActivity(Intent(this, TurmasActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_relatorios -> {
                    startActivity(Intent(this, RelatorioActivity::class.java))
                    finish()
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

        // Inicializa Dropdowns
        val turnos = arrayOf("Manhã", "Tarde", "Noite", "Integral")
        dialogBinding.dropdownTurno.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, turnos))

        val series = arrayOf("1º Ano", "2º Ano", "3º Ano", "1º Médio", "2º Médio", "3º Médio")
        dialogBinding.dropdownSerie.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, series))

        // Seleção de cores
        var corSelecionada = "teal"
        val viewsCores = listOf(
            dialogBinding.colorTeal, dialogBinding.colorBlue, 
            dialogBinding.colorPurple, dialogBinding.colorOrange, dialogBinding.colorRed
        )
        
        viewsCores.forEach { view ->
            view.setOnClickListener {
                // Remove destaque de todos
                viewsCores.forEach { it.alpha = 0.5f }
                // Destaca o selecionado
                it.alpha = 1.0f
                corSelecionada = when(it.id) {
                    R.id.color_blue -> "blue"
                    R.id.color_purple -> "purple"
                    R.id.color_orange -> "orange"
                    R.id.color_red -> "red"
                    else -> "teal"
                }
            }
        }
        // Inicializa com teal selecionado
        dialogBinding.colorTeal.performClick()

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

    inner class TurmasAdapter(private val list: List<Turma>) : RecyclerView.Adapter<TurmasAdapter.ViewHolder>() {
        inner class ViewHolder(val itemBinding: ItemTurmaBinding) : RecyclerView.ViewHolder(itemBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemTurmaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val turma = list[position]
            holder.itemBinding.tvTurmaNome.text = turma.nome
            holder.itemBinding.tvTotalAlunos.text = "${turma.alunosCount} alunos"
            holder.itemBinding.tvTurno.text = turma.turno
            holder.itemBinding.tvPresencaPct.text = "${turma.presencaMedia}% de presença"
            holder.itemBinding.tvTurmaInicial.text = turma.nome.take(1)
            
            holder.itemBinding.root.setOnClickListener {
                val intent = Intent(this@MainActivity, RegistrarPresencaActivity::class.java)
                intent.putExtra("TURMA_ID", turma.id)
                intent.putExtra("TURMA_NOME", turma.nome)
                startActivity(intent)
            }
        }

        override fun getItemCount() = list.size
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

    fun getAlunosByTurma(turmaId: String, listener: ValueEventListener) {
        database.child("alunos").orderByChild("turmaId").equalTo(turmaId).addValueEventListener(listener)
    }

    fun cadastrarAluno(nome: String, ra: String, turmaId: String, onComplete: (Boolean) -> Unit) {
        val alunoId = database.child("alunos").push().key ?: return
        val aluno = Aluno(id = alunoId, nome = nome, ra = ra, turmaId = turmaId)
        
        database.child("alunos").child(alunoId).setValue(aluno)
            .addOnCompleteListener { task -> onComplete(task.isSuccessful) }
    }

    fun atualizarAluno(aluno: Aluno, onComplete: (Boolean) -> Unit) {
        database.child("alunos").child(aluno.id).setValue(aluno)
            .addOnCompleteListener { task -> onComplete(task.isSuccessful) }
    }
}
