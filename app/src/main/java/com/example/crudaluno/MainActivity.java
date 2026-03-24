package com.example.crudaluno;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.core.app.ActivityCompat;
import android.Manifest;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import java.io.ByteArrayOutputStream;

public class MainActivity extends AppCompatActivity {

    private EditText nome;
    private EditText cpf;
    private EditText telefone;
    private EditText endereco;
    private EditText curso;
    private AlunoDAO dao;
    private Aluno aluno = null;

    /*------------------CONFIGURACOES PARA CAMERA--------------------*/
    private ImageView imageView; // Adicione a ImageView para exibir a foto tirada
    // Código de identificação para a solicitação de PERMISSÃO da câmera.
    // É usado no metodo 'tirarFoto' para pedir autorização e
    // verificado no 'onRequestPermissionsResult' para saber se o usuário aceitou.

    private static final int CAMERA_PERMISSION_CODE = 100;
    // Código de identificação para a CAPTURA DA IMAGEM (a foto em si).
    // É usado no metodo 'startCamera' ao iniciar a intenção da câmera e
    // verificado no 'onActivityResult' para garantir que os dados recebidos são da foto.

    private static final int REQUEST_IMAGE_CAPTURE = 200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        nome = findViewById(R.id.texto1);
        cpf = findViewById(R.id.texto2);
        telefone = findViewById(R.id.texto3);
        endereco = findViewById(R.id.texto4);
        curso = findViewById(R.id.texto5);


        // CAMERA - Vincula a ImageView no layout para mostrar a foto
        imageView = findViewById(R.id.viewFotoAluno);

        // Vincula o botão do layout com a variável 'btnTakePhoto'.
        // Este botão será utilizado para disparar o evento de captura de foto quando clicado.
        Button btnTakePhoto = findViewById(R.id.btnTakePhoto);

        dao = new AlunoDAO(this);

        Intent it = getIntent();
        if (it.hasExtra("aluno")) {
            aluno = (Aluno) it.getSerializableExtra("aluno");
            nome.setText(aluno.getNome());
            cpf.setText(aluno.getCpf());
            telefone.setText(aluno.getTelefone());
            endereco.setText(aluno.getEndereco());
            curso.setText(aluno.getCurso());

            // Carregar a foto no ImageView no momento que carregar os dados para atualizar
            byte[] fotoBytes = aluno.getFotoBytes();
            if (fotoBytes != null && fotoBytes.length > 0) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(fotoBytes, 0, fotoBytes.length);
                imageView.setImageBitmap(bitmap);
            }
        }
    }



    //--------------------MÉTODOS DA CAMERA --------------------------------------------------------------------
    /**
     * Método chamado pelo clique do botão "Tirar Foto" (android:onClick no XML).
     * Sua principal função é verificar se o usuário já permitiu o uso da câmera.
     */
    public void tirarFoto(View view) {
        // Verifica se a permissão de CAMERA já foi concedida anteriormente
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            // Se NÃO tem permissão, abre a janelinha do sistema pedindo a autorização.
            // O código CAMERA_PERMISSION_CODE (100) serve para identificarmos esta resposta depois.
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        } else {
            // Se JÁ tem permissão, chama o método para abrir a câmera de fato.
            startCamera();
        }
    }


    /** ---------------------------------------------------------------------------------------
     * Método chamado automaticamente após o usuário responder à solicitação de permissão.
     * @param requestCode O código (100) que enviamos lá no tirarFoto.
     * @param permissions O array de permissões solicitadas.
     * @param grantResults O resultado (concedido ou negado) para cada permissão.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        // Verifica se a resposta que chegou é referente ao nosso pedido de câmera (código 100)
        if (requestCode == CAMERA_PERMISSION_CODE) {
            // Verifica se o array de resultados não está vazio e se o usuário clicou em "Permitir"
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d("CAMERA_DEBUG", "Usuário permitiu, abrindo câmera...");
                startCamera();
            } else {
                // Se o usuário negou, avisamos que ele não conseguirá tirar fotos.
                Toast.makeText(this, "A permissão é necessária para usar a câmera.", Toast.LENGTH_SHORT).show();
            }
        }
    }


    /** ---------------------------------------------------------------------------------------
     * Método auxiliar que cria a "Intenção" de abrir o aplicativo de câmera do dispositivo.
     */
    private void startCamera() {
        try {
            // Cria uma Intent (intenção) para capturar uma imagem.
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            // Inicia a atividade da câmera esperando um resultado (a foto).
            // O código REQUEST_IMAGE_CAPTURE (200) serve para identificarmos esta foto quando ela voltar.
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        } catch (Exception e) {
            Log.e("CAMERA_DEBUG", "Erro ao abrir a câmera: " + e.getMessage());
            Toast.makeText(this, "Erro ao abrir a câmera no seu dispositivo.", Toast.LENGTH_SHORT).show();
        }
    }


    // Método chamado quando uma atividade que iniciamos (como a câmera) termina e nos devolve dados.
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // 1. Verifica se o resultado que está voltando é o da nossa Câmera (código 200)
        // 2. Verifica se a foto foi tirada com sucesso (RESULT_OK)
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            // Extrai a imagem compactada (thumbnail) que vem dentro da Intent 'data'
            Bundle extras = data.getExtras();
            Bitmap imageBitmap = (Bitmap) extras.get("data");
            // Exibe a foto na tela para o usuário ver
            imageView.setImageBitmap(imageBitmap);
            // --- PREPARAÇÃO PARA O BANCO DE DADOS ---
            // Transforma o Bitmap em um Array de Bytes (byte[]), que é como o SQLite guarda imagens (BLOB)
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            imageBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            byte[] byteArray = stream.toByteArray();
            // Se o objeto 'aluno' for nulo (novo cadastro), instanciamos ele aqui para guardar a foto
            if (aluno == null){
                aluno = new Aluno();
            }
            // Guarda os bytes da foto no objeto aluno (será usado no método salvar())
            aluno.setFotoBytes(byteArray);
        }
    }

    public void salvar(View view) {
        String cpfDigitado = cpf.getText().toString();
        String telefoneDigitado = telefone.getText().toString();

        // 1. Validações de entrada
        if (!dao.validaCpf(cpfDigitado)) {
            Toast.makeText(this, "CPF inválido!", Toast.LENGTH_LONG).show();
            cpf.requestFocus();
            return;
        }

        if (!dao.validaTelefone(telefoneDigitado)) {
            Toast.makeText(this, "Telefone inválido! Use o formato (XX) 9XXXX-XXXX.", Toast.LENGTH_LONG).show();
            telefone.requestFocus();
            return;
        }

        // 4. Decidir se insere novo ou atualiza existente
        if (aluno.getId() == null || aluno == null) {

            if (aluno == null){
                aluno = new Aluno();
            }

            // 3. Preencher o objeto com os dados dos campos da tela
            aluno.setNome(nome.getText().toString());
            aluno.setCpf(cpfDigitado);
            aluno.setTelefone(telefoneDigitado);
            aluno.setEndereco(endereco.getText().toString());
            aluno.setCurso(curso.getText().toString());

            // CADASTRO NOVO
            long id = dao.inserir(aluno);

            if (id == -1) {
                Toast.makeText(this, "Erro: CPF já cadastrado!", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Aluno inserido com id: " + id, Toast.LENGTH_SHORT).show();
                limparFormulario();
                aluno = null; // Reseta o objeto para o próximo cadastro
                imageView.setImageResource(android.R.drawable.ic_menu_camera); // Reseta a imagem (opcional)
            }
        } else {
            // ATUALIZAÇÃO
            aluno.setNome(nome.getText().toString());
            aluno.setCpf(cpfDigitado);
            aluno.setTelefone(telefoneDigitado);
            aluno.setEndereco(endereco.getText().toString());
            aluno.setCurso(curso.getText().toString());
            dao.atualizar(aluno);
            Toast.makeText(this, "Aluno atualizado com sucesso!", Toast.LENGTH_SHORT).show();
//            finish(); // Volta para a lista
        }
    }

    public void irLista(View view) {
        Intent intent = new Intent(this, ActivityListarAlunos.class);
        startActivity(intent);
    }

    private void limparFormulario() {
        nome.setText("");
        cpf.setText("");
        telefone.setText("");
        endereco.setText("");
        curso.setText("");
    }
}
