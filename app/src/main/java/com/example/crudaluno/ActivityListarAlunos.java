package com.example.crudaluno;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ActivityListarAlunos extends AppCompatActivity {

    private ListView listView;
    private EditText etPesquisa;
    private AlunoDaoRoom daoRoom;
    private List<Aluno> alunosFiltrados = new ArrayList<>();
    private ArrayAdapter<Aluno> adaptador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listar_alunos);

        listView = findViewById(R.id.lista_alunos);
        etPesquisa = findViewById(R.id.etPesquisaNome);

        daoRoom = AppDatabase.getInstance(this).alunoDaoRoom();

        // Inicializa o adaptador vazio conforme o PDF
        adaptador = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                alunosFiltrados
        );
        listView.setAdapter(adaptador);

        registerForContextMenu(listView);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Aluno alunoSelecionado = alunosFiltrados.get(position);

            new AlertDialog.Builder(this)
                    .setTitle(alunoSelecionado.getNome())
                    .setItems(new CharSequence[]{"Atualizar", "Excluir"}, (dialogInterface, which) -> {
                        if (which == 0) {
                            abrirTelaAtualizacao(alunoSelecionado);
                        } else {
                            confirmarExclusao(alunoSelecionado);
                        }
                    })
                    .show();
        });
    }

    // Método de pesquisa atualizado com a Thread e trim()
    public void pesquisarAluno(View view) {
        // Pega o texto do campo (se o campo existir)
        String nomeOriginal = (etPesquisa != null) ? etPesquisa.getText().toString() : "";

        new Thread(() -> {
            // Remove espaços inúteis no início e no fim
            String buscaFormatada = nomeOriginal.trim();

            List<Aluno> resultado;

            if (buscaFormatada.isEmpty()) {
                resultado = daoRoom.obterTodos();
            } else {
                resultado = daoRoom.filtrarPorNome(buscaFormatada);
            }

            // Atualiza a lista na UI Thread
            runOnUiThread(() -> {
                alunosFiltrados.clear();
                alunosFiltrados.addAll(resultado);
                adaptador.notifyDataSetChanged();

                if (resultado.isEmpty() && !buscaFormatada.isEmpty()) {
                    Toast.makeText(this, "Nenhum aluno encontrado.", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    public void irCadastro(View view) {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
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
                    new Thread(() -> {
                        daoRoom.excluir(alunoExcluir);
                        runOnUiThread(() -> {
                            pesquisarAluno(null);
                            Toast.makeText(this, "Aluno removido com sucesso!", Toast.LENGTH_SHORT).show();
                        });
                    }).start();
                })
                .show();
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_contexto, menu);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo menuInfo = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        Aluno alunoSelecionado = alunosFiltrados.get(menuInfo.position);

        if (item.getItemId() == R.id.menu_excluir) {
            confirmarExclusao(alunoSelecionado);
            return true;
        } else if (item.getItemId() == R.id.menu_atualizar) {
            abrirTelaAtualizacao(alunoSelecionado);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    public void excluir(MenuItem item) {
        onContextItemSelected(item);
    }

    public void atualizar(MenuItem item) {
        onContextItemSelected(item);
    }
}