package com.example.crud_roupas

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale
class MainActivity : AppCompatActivity() {
    private lateinit var db: DBHelper
    private lateinit var listView: ListView
    private lateinit var adapter: ArrayAdapter<String>
    private var roupas = mutableListOf<Roupa>()
    private var posSelecionada = ListView.INVALID_POSITION
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        db = DBHelper(this)
        listView = findViewById(R.id.listRoupas)
        adapter = ArrayAdapter(this,
            android.R.layout.simple_list_item_activated_1, mutableListOf())
        listView.adapter = adapter
        listView.choiceMode = ListView.CHOICE_MODE_SINGLE
        listView.setOnItemClickListener { _, _, pos, _ ->
            posSelecionada = pos
            listView.setItemChecked(pos, true)
        }
        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            abrirDialogo(null) }
        findViewById<Button>(R.id.btnEdit).setOnClickListener {
            if (posSelecionada != ListView.INVALID_POSITION) {
                abrirDialogo(roupas[posSelecionada])
            } else {toast("Selecione um item para editar")
            }
        }
        findViewById<Button>(R.id.btnDel).setOnClickListener {
            if (posSelecionada != ListView.INVALID_POSITION) {
                confirmarExclusao(roupas[posSelecionada].id)
            } else {
                toast("Selecione um item para excluir")
            }
        }
    }
    override fun onResume() {
        super.onResume()
        carregar()
    }
    private fun carregar() {
        roupas = db.listar()
        val br = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
        val itens = roupas.map { r -> "${r.descricao} (T:${r.tamanho})${br.format(r.preco)} • Est:${r.estoque}" }
            adapter.clear()
            adapter.addAll(itens)
            adapter.notifyDataSetChanged()
            posSelecionada = ListView.INVALID_POSITION
            listView.clearChoices()
        }
        private fun abrirDialogo(r: Roupa?) {
            val v = LayoutInflater.from(this).inflate(R.layout.dialog_roupa, null)
            val edtDesc = v.findViewById<EditText>(R.id.edtDescricao)
            val edtTam = v.findViewById<EditText>(R.id.edtTamanho)
            val edtPre = v.findViewById<EditText>(R.id.edtPreco)
            val edtEst = v.findViewById<EditText>(R.id.edtEstoque)
            if (r != null) {
                edtDesc.setText(r.descricao)
                edtTam.setText(r.tamanho)
                edtPre.setText(r.preco.toString())
                edtEst.setText(r.estoque.toString())
            }
            AlertDialog.Builder(this)
                .setTitle(if (r == null) "Nova Roupa" else "Editar Roupa")
                .setView(v)
                .setPositiveButton("Salvar") { d, _ ->
                    val roupa = Roupa(
                        id = r?.id ?: 0,
                        descricao = edtDesc.text.toString().trim(),
                        tamanho = edtTam.text.toString().trim(),
                        preco = edtPre.text.toString().toDoubleOrNull() ?: 0.0,
                        estoque = edtEst.text.toString().toIntOrNull() ?: 0
                    )
                    if (r == null) db.inserir(roupa) else db.atualizar(roupa)
                    carregar()
                    d.dismiss()
                }
                .setNegativeButton("Cancelar") { d, _ -> d.dismiss() }.show()
        }
        private fun confirmarExclusao(id: Long) {
            AlertDialog.Builder(this)
                .setMessage("Deseja realmente excluir?")
                .setPositiveButton("Excluir") { d, _ ->
                    db.deletar(id)
                    carregar()
                    d.dismiss()
                }
                .setNegativeButton("Cancelar") { d, _ -> d.dismiss() }
                .show()
        }
        private fun toast(msg: String) = Toast.makeText(this, msg,
            Toast.LENGTH_SHORT).show()
    }
