package com.caua.projeto2

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.caua.projeto2.databinding.ActivityRelatorioBinding
import com.caua.projeto2.databinding.ItemRelatorioAlunoBinding
import java.util.Calendar
import java.util.Locale

data class AlunoRelatorio(
    val nome: String,
    val ra: String,
    val presencaPct: Int,
    val aulas: Int,
    val presencas: Int,
    val faltas: Int
)

class RelatorioActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRelatorioBinding
    private val repository = PresencaRepository()
    private val faltantesList = mutableListOf<AlunoRelatorio>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRelatorioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        setupClickListeners()
        setupRecyclerView()
        setupBottomNavigation()
        loadResumo()
        loadFaltantes()
    }

    private fun setupBottomNavigation() {
        binding.bottomNav.selectedItemId = R.id.nav_relatorios
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_turmas -> {
                    startActivity(Intent(this, TurmasActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_relatorios -> true
                else -> false
            }
        }
    }

    private fun setupClickListeners() {
        // Inicializa Dropdown de turmas
        val turmas = arrayOf("3º Ano A - Matemática", "2º Ano B - Física", "1º Ano C - Álgebra")
        binding.dropdownTurma.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, turmas))

        binding.btnGerar.setOnClickListener {
            Toast.makeText(this, "Gerando relatório para: ${binding.dropdownTurma.text}", Toast.LENGTH_SHORT).show()
        }

        binding.btnExportar.setOnClickListener {
            Toast.makeText(this, "Exportando PDF...", Toast.LENGTH_SHORT).show()
        }

        binding.etDataInicio.setOnClickListener { showDatePicker { binding.etDataInicio.setText(it) } }
        binding.etDataFim.setOnClickListener { showDatePicker { binding.etDataFim.setText(it) } }
    }

    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, dayOfMonth ->
            onDateSelected(String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, month + 1, year))
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun setupRecyclerView() {
        binding.rvFaltantes.layoutManager = LinearLayoutManager(this)
        binding.rvFaltantes.adapter = FaltantesAdapter(faltantesList)
    }

    private fun loadResumo() {
        // Valores estáticos para demonstração no relatório
        binding.tvTotalAulas.text = "24"
        binding.tvMediaPresenca.text = "87%"
        binding.tvAlunosRisco.text = "5"
    }

    private fun loadFaltantes() {
        faltantesList.clear()
        faltantesList.add(AlunoRelatorio("Maria da Silva", "RA: 2023008", 65, 24, 16, 8))
        faltantesList.add(AlunoRelatorio("João Pedro", "RA: 2023015", 70, 24, 17, 7))
        faltantesList.add(AlunoRelatorio("Lucas Gomes", "RA: 2023042", 58, 24, 14, 10))
        faltantesList.add(AlunoRelatorio("Ana Júlia", "RA: 2023012", 72, 24, 18, 6))
        faltantesList.add(AlunoRelatorio("Carlos Eduardo", "RA: 2023055", 60, 24, 15, 9))
        
        binding.rvFaltantes.adapter?.notifyDataSetChanged()
    }

    inner class FaltantesAdapter(private val list: List<AlunoRelatorio>) : RecyclerView.Adapter<FaltantesAdapter.ViewHolder>() {
        inner class ViewHolder(val itemBinding: ItemRelatorioAlunoBinding) : RecyclerView.ViewHolder(itemBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemRelatorioAlunoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = list[position]
            holder.itemBinding.tvNome.text = item.nome
            holder.itemBinding.tvRa.text = item.ra
            holder.itemBinding.tvPctPresenca.text = "${item.presencaPct}%"
            holder.itemBinding.progressPresenca.progress = item.presencaPct
            holder.itemBinding.tvAulasTotais.text = item.aulas.toString()
            holder.itemBinding.tvPresencas.text = item.presencas.toString()
            holder.itemBinding.tvFaltas.text = item.faltas.toString()

            val iniciais = item.nome.split(" ").filter { it.isNotEmpty() }.take(2).map { it[0] }.joinToString("").uppercase()
            holder.itemBinding.tvIniciais.text = iniciais
        }

        override fun getItemCount() = list.size
    }
}
