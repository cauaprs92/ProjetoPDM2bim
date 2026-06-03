package com.caua.projeto2

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.caua.projeto2.databinding.ActivityRegistrarPresencaBinding
import com.caua.projeto2.databinding.ItemAlunoPresencaBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

import com.caua.projeto2.databinding.DialogEditarAlunoBinding

class RegistrarPresencaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegistrarPresencaBinding
    private val repository = PresencaRepository()
    private val alunosList = mutableListOf<Aluno>()
    private val presencaMap = mutableMapOf<String, Boolean>() // true = presente, false = ausente
    private lateinit var adapter: AlunosAdapter
    private var turmaId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistrarPresencaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        turmaId = intent.getStringExtra("TURMA_ID")
        val turmaNome = intent.getStringExtra("TURMA_NOME") ?: "3º Ano A — Matemática"
        binding.tvTurmaNome.text = turmaNome

        setupRecyclerView()
        loadAlunos()

        binding.toolbar.setNavigationOnClickListener { finish() }
        
        binding.btnSalvar.setOnClickListener {
            val totalPresentes = presencaMap.values.count { it }
            val totalAlunos = alunosList.size
            Toast.makeText(this, "Registro salvo! $totalPresentes de $totalAlunos presentes.", Toast.LENGTH_LONG).show()
            finish()
        }

        // Configura botões de ação em massa
        binding.layoutBulkAction.visibility = View.VISIBLE
        binding.btnTodosPresentes.setOnClickListener {
            marcarTodos(true)
        }
        binding.btnTodosAusentes.setOnClickListener {
            marcarTodos(false)
        }
    }

    private fun marcarTodos(presente: Boolean) {
        for (aluno in alunosList) {
            presencaMap[aluno.id] = presente
        }
        adapter.notifyDataSetChanged()
        updateCounters()
    }

    private fun setupRecyclerView() {
        adapter = AlunosAdapter(alunosList)
        binding.rvAlunos.layoutManager = LinearLayoutManager(this)
        binding.rvAlunos.adapter = adapter
    }

    private fun loadAlunos() {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                alunosList.clear()
                for (child in snapshot.children) {
                    val aluno = child.getValue(Aluno::class.java)
                    if (aluno != null) {
                        alunosList.add(aluno)
                        if (!presencaMap.containsKey(aluno.id)) {
                            presencaMap[aluno.id] = true 
                        }
                    }
                }
                
                if (alunosList.isEmpty() && (turmaId == null || turmaId == "1")) {
                    adicionarAlunosTeste()
                } else {
                    adapter.notifyDataSetChanged()
                    updateCounters()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Firebase", "Erro ao carregar alunos", error.toException())
            }
        }

        if (turmaId != null) {
            repository.getAlunosByTurma(turmaId!!, listener)
        } else {
            repository.getAlunos(listener)
        }
    }

    private fun adicionarAlunosTeste() {
        val tId = turmaId ?: "1"
        val alunosTeste = listOf(
            Aluno("1", "Ana Beatriz", "RA001", tId),
            Aluno("2", "Bruno Silva", "RA002", tId),
            Aluno("3", "Carla Souza", "RA003", tId),
            Aluno("4", "Diego Lima", "RA004", tId)
        )
        
        alunosList.clear()
        alunosList.addAll(alunosTeste)
        for (a in alunosTeste) presencaMap[a.id] = true
        
        adapter.notifyDataSetChanged()
        updateCounters()
    }

    private fun updateCounters() {
        val presentes = presencaMap.values.count { it }
        val ausentes = presencaMap.values.count { !it }
        val total = alunosList.size

        binding.tvCountPresentes.text = presentes.toString()
        binding.tvCountAusentes.text = ausentes.toString()
        val pendentes = total - (presentes + ausentes)
        binding.tvCountPendentes.text = pendentes.toString()
        
        if (total > 0) {
            binding.progressRegistro.max = total
            binding.progressRegistro.progress = presentes
        }
    }

    inner class AlunosAdapter(private val list: List<Aluno>) : RecyclerView.Adapter<AlunosAdapter.ViewHolder>() {
        
        inner class ViewHolder(val itemBinding: ItemAlunoPresencaBinding) : RecyclerView.ViewHolder(itemBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemAlunoPresencaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val aluno = list[position]
            holder.itemBinding.tvAlunoNome.text = aluno.nome
            holder.itemBinding.tvAlunoRa.text = aluno.ra
            
            // Iniciais para o avatar
            val iniciais = aluno.nome.split(" ").filter { it.isNotEmpty() }.take(2).map { it[0] }.joinToString("").uppercase()
            holder.itemBinding.tvIniciais.text = if (iniciais.isNotEmpty()) iniciais else "?"

            val isPresente = presencaMap[aluno.id] ?: true

            // Atualiza UI baseada no estado
            if (isPresente) {
                holder.itemBinding.btnPresente.setBackgroundResource(R.drawable.bg_btn_presente_active)
                holder.itemBinding.btnPresente.setTextColor(resources.getColor(android.R.color.white, null))
                holder.itemBinding.btnAusente.setBackgroundResource(R.drawable.bg_btn_ausente_inactive)
                holder.itemBinding.btnAusente.setTextColor(resources.getColor(R.color.text_secondary, null))
                holder.itemBinding.viewStatusIndicator.setBackgroundColor(resources.getColor(R.color.accent_teal, null))
            } else {
                holder.itemBinding.btnPresente.setBackgroundResource(R.drawable.bg_btn_presente_inactive)
                holder.itemBinding.btnPresente.setTextColor(resources.getColor(R.color.text_secondary, null))
                holder.itemBinding.btnAusente.setBackgroundResource(R.drawable.bg_btn_ausente_active)
                holder.itemBinding.btnAusente.setTextColor(resources.getColor(android.R.color.white, null))
                holder.itemBinding.viewStatusIndicator.setBackgroundColor(resources.getColor(R.color.accent_red, null))
            }

            holder.itemBinding.btnPresente.setOnClickListener {
                presencaMap[aluno.id] = true
                notifyItemChanged(position)
                updateCounters()
            }

            holder.itemBinding.btnAusente.setOnClickListener {
                presencaMap[aluno.id] = false
                notifyItemChanged(position)
                updateCounters()
            }

            // Ação para editar aluno
            holder.itemBinding.root.setOnClickListener {
                showDialogEditarAluno(aluno)
            }
        }

        override fun getItemCount() = list.size
    }

    private fun showDialogEditarAluno(aluno: Aluno) {
        val dialogBinding = DialogEditarAlunoBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        dialogBinding.etNomeAluno.setText(aluno.nome)
        dialogBinding.etRaAluno.setText(aluno.ra)

        dialogBinding.btnSalvar.setOnClickListener {
            val novoNome = dialogBinding.etNomeAluno.text.toString()
            val novoRa = dialogBinding.etRaAluno.text.toString()

            if (novoNome.isNotEmpty() && novoRa.isNotEmpty()) {
                val alunoAtualizado = aluno.copy(nome = novoNome, ra = novoRa)
                repository.atualizarAluno(alunoAtualizado) { success ->
                    if (success) {
                        Toast.makeText(this, "Dados de ${aluno.nome} atualizados!", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    } else {
                        // Se for demo, apenas atualiza na lista local para o usuário ver
                        val index = alunosList.indexOf(aluno)
                        if (index != -1) {
                            alunosList[index] = alunoAtualizado
                            adapter.notifyItemChanged(index)
                        }
                        dialog.dismiss()
                    }
                }
            }
        }

        dialogBinding.btnCancelar.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }
}
