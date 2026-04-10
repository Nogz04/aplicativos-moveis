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
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.ByteArrayOutputStream;

public class MainActivity extends AppCompatActivity {

    private EditText nome, cpf, telefone, endereco, curso;
    private ImageView imageView;
    private AlunoDaoRoom alunoDaoRoom;
    private Aluno aluno = null;

    // Launcher moderno para substituir o startActivityForResult (resolve o "riscado")
    private ActivityResultLauncher<Intent> cameraLauncher;

    private static final int CAMERA_PERMISSION_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicialização dos componentes
        nome = findViewById(R.id.texto1);
        cpf = findViewById(R.id.texto2);
        telefone = findViewById(R.id.texto3);
        endereco = findViewById(R.id.texto4);
        curso = findViewById(R.id.texto5);
        imageView = findViewById(R.id.viewFotoAluno);

        // Inicializa o Room
        alunoDaoRoom = AppDatabase.getInstance(this).alunoDaoRoom();

        // Configura o Launcher da Câmera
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

                            // Converte Bitmap para byte[] para o Room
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
        endereco.setText(aluno.getEndereco());
        curso.setText(aluno.getCurso());

        if (aluno.getFotoBytes() != null) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(aluno.getFotoBytes(), 0, aluno.getFotoBytes().length);
            imageView.setImageBitmap(bitmap);
        }
    }

    public void salvar(View view) {
        String cpfTxt = cpf.getText().toString();

        if (cpfTxt.isEmpty()) {
            Toast.makeText(this, "O CPF é obrigatório", Toast.LENGTH_SHORT).show();
            return;
        }

        if (aluno == null) {
            aluno = new Aluno();
        }

        aluno.setNome(nome.getText().toString());
        aluno.setCpf(cpfTxt);
        aluno.setTelefone(telefone.getText().toString());
        aluno.setEndereco(endereco.getText().toString());
        aluno.setCurso(curso.getText().toString());

        try {
            if (aluno.getId() == null) {
                if (alunoDaoRoom.cpfExistente(cpfTxt) > 0) {
                    Toast.makeText(this, "Erro: CPF já cadastrado!", Toast.LENGTH_SHORT).show();
                } else {
                    alunoDaoRoom.inserir(aluno);
                    Toast.makeText(this, "Aluno cadastrado!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            } else {
                alunoDaoRoom.atualizar(aluno);
                Toast.makeText(this, "Dados atualizados!", Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (Exception e) {
            Log.e("ROOM_ERROR", "Erro ao persistir", e);
        }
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

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            abrirCamera();
        } else {
            Toast.makeText(this, "Permissão de câmera negada", Toast.LENGTH_SHORT).show();
        }
    }

    public void irLista(View view) {
        Intent intent = new Intent(this, ActivityListarAlunos.class);
        startActivity(intent);
    }
}