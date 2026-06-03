package com.caua.projeto2

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.caua.projeto2.databinding.ActivityTurmasBinding
import com.caua.projeto2.databinding.DialogCadastroTurmaBinding
import com.caua.projeto2.databinding.ItemTurmaBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class TurmasActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTurmasBinding
    private val repository = PresencaRepository()
    private val turmasList = mutableListOf<Turma>()
    private lateinit var adapter: TurmasAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTurmasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupBottomNavigation()
        loadTurmas()

        binding.fabAddTurma.setOnClickListener {
            showDialogCadastroTurma()
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNav.selectedItemId = R.id.nav_turmas
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_turmas -> true
                R.id.nav_relatorios -> {
                    startActivity(Intent(this, RelatorioActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = TurmasAdapter(turmasList)
        binding.rvTurmas.layoutManager = LinearLayoutManager(this)
        binding.rvTurmas.adapter = adapter
    }

    private fun loadTurmas() {
        repository.getTurmasCount(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                turmasList.clear()
                for (child in snapshot.children) {
                    val turma = child.getValue(Turma::class.java)
                    if (turma != null) {
                        turmasList.add(turma)
                    }
                }
                
                if (turmasList.isEmpty()) {
                    // Adiciona dados de teste se o banco estiver vazio
                    turmasList.add(Turma("1", "3º Ano A - Matemática", "", "Manhã", "3º", 32, 87))
                    turmasList.add(Turma("2", "2º Ano B - Física", "", "Tarde", "2º", 28, 92))
                }
                
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@TurmasActivity, "Erro ao carregar turmas", Toast.LENGTH_SHORT).show()
            }
        })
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
                viewsCores.forEach { it.alpha = 0.5f }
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
                Toast.makeText(this@TurmasActivity, "Turma: ${turma.nome}", Toast.LENGTH_SHORT).show()
            }
        }

        override fun getItemCount() = list.size
    }
}
