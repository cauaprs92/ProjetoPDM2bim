package com.caua.projeto2

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.caua.projeto2.databinding.ActivityRelatorioBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class RelatorioActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRelatorioBinding
    private val repository = PresencaRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRelatorioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        loadResumo()
    }

    private fun loadResumo() {
        repository.getTurmasCount(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // Aqui você poderia atualizar algum campo no layout de relatório
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
