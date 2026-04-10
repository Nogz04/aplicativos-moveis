package com.example.crudaluno;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ActivityListarAlunos extends AppCompatActivity {

    private ListView listView;
    private AlunoDaoRoom daoRoom; // Usando o DAO do Room
    private List<Aluno> alunos = new ArrayList<>();
    private List<Aluno> alunosFiltrados = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listar_alunos);

        listView = findViewById(R.id.lista_alunos);

        // Inicializa o Room
        daoRoom = AppDatabase.getInstance(this).alunoDaoRoom();

        registerForContextMenu(listView);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Aluno alunoSelecionado = alunosFiltrados.get(position);

            AlertDialog dialog = new AlertDialog.Builder(this)
                    .setTitle(alunoSelecionado.getNome())
                    .setItems(new CharSequence[]{"Atualizar", "Excluir"}, (dialogInterface, which) -> {
                        if (which == 0) {
                            abrirTelaAtualizacao(alunoSelecionado);
                        } else {
                            confirmarExclusao(alunoSelecionado);
                        }
                    })
                    .create();
            dialog.show();
        });
    }

    public void irCadastro(View view) {
        finish(); // Apenas fecha essa tela e volta para a MainActivity
    }

    @Override
    protected void onResume() {
        super.onResume();
        recarregarLista(); // Garante que a lista atualiza sempre que você volta para esta tela
    }

    private void recarregarLista() {
        // 1. Limpa as listas locais
        alunos.clear();
        alunosFiltrados.clear();

        // 2. Busca os dados ATUALIZADOS do Room
        alunos.addAll(daoRoom.obterTodos());
        alunosFiltrados.addAll(alunos);

        // 3. Configura o adaptador
        ArrayAdapter<Aluno> adaptador = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                alunosFiltrados
        );
        listView.setAdapter(adaptador);
    }

    private void abrirTelaAtualizacao(Aluno aluno) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("aluno", aluno);
        startActivity(intent);
    }

    private void confirmarExclusao(Aluno alunoExcluir) {
        new AlertDialog.Builder(this)
                .setTitle("Atenção")
                .setMessage("Realmente deseja excluir o aluno " + alunoExcluir.getNome() + "?")
                .setNegativeButton("Não", null)
                .setPositiveButton("Sim", (dialogInterface, which) -> {
                    // Exclui no Room
                    daoRoom.excluir(alunoExcluir);
                    // Atualiza a interface
                    recarregarLista();
                })
                .show();
    }

    // Menu de contexto (Clique longo)
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_contexto, menu);
    }

    public void excluir(MenuItem item) {
        AdapterView.AdapterContextMenuInfo menuInfo = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        Aluno alunoExcluir = alunosFiltrados.get(menuInfo.position);
        confirmarExclusao(alunoExcluir);
    }

    public void atualizar(MenuItem item) {
        AdapterView.AdapterContextMenuInfo menuInfo = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        Aluno alunoAtualizar = alunosFiltrados.get(menuInfo.position);
        abrirTelaAtualizacao(alunoAtualizar);
    }
}