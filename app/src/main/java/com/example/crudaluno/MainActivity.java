package com.example.crudaluno;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.ByteArrayOutputStream;

public class MainActivity extends AppCompatActivity {

    private EditText nome, cpf, telefone, curso; // Removi o 'endereco' como EditText
    private TextView tvEndereco; // Adicionei o TextView para o endereço
    private ImageView imageView;
    private AlunoDaoRoom alunoDaoRoom;
    private Aluno aluno = null;

    private ActivityResultLauncher<Intent> cameraLauncher;
    private static final int CAMERA_PERMISSION_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicialização correta dos componentes
        nome = findViewById(R.id.texto1);
        cpf = findViewById(R.id.texto2);
        telefone = findViewById(R.id.texto3);
        curso = findViewById(R.id.texto5);
        tvEndereco = findViewById(R.id.textView4); // Inicializando o campo de endereço
        imageView = findViewById(R.id.viewFotoAluno);

        // Inicializa o Room
        alunoDaoRoom = AppDatabase.getInstance(this).alunoDaoRoom();

        configurarLauncherCamera();

        // Verifica se veio um aluno para edição
        Intent it = getIntent();
        if (it != null && it.hasExtra("aluno")) {
            aluno = (Aluno) it.getSerializableExtra("aluno");
            preencherCampos();
        }
    }

    private void configurarLauncherCamera() {
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bundle extras = result.getData().getExtras();
                        Bitmap imageBitmap = (Bitmap) extras.get("data");

                        if (imageBitmap != null) {
                            imageView.setImageBitmap(imageBitmap);
                            ByteArrayOutputStream stream = new ByteArrayOutputStream();
                            imageBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                            byte[] byteArray = stream.toByteArray();

                            if (aluno == null) aluno = new Aluno();
                            aluno.setFotoBytes(byteArray);
                        }
                    }
                }
        );
    }

    private void preencherCampos() {
        nome.setText(aluno.getNome());
        cpf.setText(aluno.getCpf());
        telefone.setText(aluno.getTelefone());
        curso.setText(aluno.getCurso());

        // Se houver endereço salvo, coloca no TextView
        if (aluno.getEndereco() != null) {
            tvEndereco.setText(aluno.getEndereco());
            tvEndereco.setTextColor(android.graphics.Color.BLACK);
        }

        if (aluno.getFotoBytes() != null) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(aluno.getFotoBytes(), 0, aluno.getFotoBytes().length);
            imageView.setImageBitmap(bitmap);
        }
    }

    public void abrirBuscaCep(View view) {
        Intent intent = new Intent(this, EnderecoActivity.class);
        startActivityForResult(intent, 100);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            String enderecoVindoDaAPI = data.getStringExtra("endereco_final");
            tvEndereco.setText(enderecoVindoDaAPI);
            tvEndereco.setTextColor(android.graphics.Color.BLACK);
        }
    }

    public void salvar(View view) {
        final String nomeTxt = nome.getText().toString();
        final String cpfTxt = cpf.getText().toString();
        final String telTxt = telefone.getText().toString();
        final String cursoTxt = curso.getText().toString();
        final String enderecoTxt = tvEndereco.getText().toString();

        if (cpfTxt.isEmpty()) {
            Toast.makeText(this, "O CPF é obrigatório", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                if (aluno == null) {
                    aluno = new Aluno();
                }

                aluno.setNome(nomeTxt);
                aluno.setCpf(cpfTxt);
                aluno.setTelefone(telTxt);
                aluno.setEndereco(enderecoTxt);
                aluno.setCurso(cursoTxt);

                // CORREÇÃO DO NULL POINTER: Verifica se o ID é nulo antes da comparação
                boolean ehNovoAluno = (aluno.getId() == null || aluno.getId() == 0);

                if (ehNovoAluno) {
                    if (alunoDaoRoom.cpfExistente(cpfTxt) > 0) {
                        runOnUiThread(() -> Toast.makeText(this, "Erro: CPF já cadastrado!", Toast.LENGTH_SHORT).show());
                    } else {
                        alunoDaoRoom.inserir(aluno);
                        runOnUiThread(() -> {
                            Toast.makeText(this, "Aluno cadastrado!", Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    }
                } else {
                    alunoDaoRoom.atualizar(aluno);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Dados atualizados!", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }
            } catch (Exception e) {
                Log.e("ROOM_ERROR", "Erro detalhado: ", e);
                runOnUiThread(() -> Toast.makeText(this, "Erro ao salvar", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    public void tirarFoto(View view) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        } else {
            abrirCamera();
        }
    }

    private void abrirCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraLauncher.launch(takePictureIntent);
    }

    public void irLista(View view) {
        Intent intent = new Intent(this, ActivityListarAlunos.class);
        startActivity(intent);
    }
}