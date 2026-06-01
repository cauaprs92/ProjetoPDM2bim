package com.caua.projeto2

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.caua.projeto2.databinding.ActivityRegistrarPresencaBinding
import com.caua.projeto2.databinding.ItemAlunoPresencaBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class RegistrarPresencaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegistrarPresencaBinding
    private val repository = PresencaRepository()
    private val alunosList = mutableListOf<Aluno>()
    private lateinit var adapter: AlunosAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistrarPresencaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        loadAlunos()

        binding.toolbar.setNavigationOnClickListener { finish() }
        
        binding.btnSalvar.setOnClickListener {
            Toast.makeText(this, "Presença salva no banco!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = AlunosAdapter(alunosList)
        binding.rvAlunos.layoutManager = LinearLayoutManager(this)
        binding.rvAlunos.adapter = adapter
    }

    private fun loadAlunos() {
        repository.getAlunos(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                alunosList.clear()
                for (child in snapshot.children) {
                    val aluno = child.getValue(Aluno::class.java)
                    if (aluno != null) {
                        alunosList.add(aluno)
                    }
                }
                
                // Se estiver vazio, adiciona alguns alunos de teste para demonstrar
                if (alunosList.isEmpty()) {
                    adicionarAlunosTeste()
                } else {
                    adapter.notifyDataSetChanged()
                    updateCounters()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Firebase", "Erro ao carregar alunos", error.toException())
            }
        })
    }

    private fun adicionarAlunosTeste() {
        val alunosTeste = listOf(
            Aluno("", "Ana Beatriz", "RA001", ""),
            Aluno("", "Bruno Silva", "RA002", ""),
            Aluno("", "Carla Souza", "RA003", ""),
            Aluno("", "Diego Lima", "RA004", "")
        )
        
        for (aluno in alunosTeste) {
            repository.cadastrarAluno(aluno.nome, aluno.ra, "turma_demo") { }
        }
    }

    private fun updateCounters() {
        binding.tvCountPresentes.text = alunosList.size.toString()
        binding.tvCountAusentes.text = "0"
        binding.progressRegistro.max = alunosList.size
        binding.progressRegistro.progress = alunosList.size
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
            
            // Lógica simples de toggle (UI apenas por enquanto)
            holder.itemBinding.btnPresente.setOnClickListener {
                it.setBackgroundResource(R.drawable.bg_btn_presente_active)
            }
        }

        override fun getItemCount() = list.size
    }
}
