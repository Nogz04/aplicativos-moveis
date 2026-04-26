package com.example.crudaluno;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class EnderecoActivity extends AppCompatActivity {

    private EditText etCep, etLogradouro, etBairro, etCidade, etUf, etNumero, etComplemento;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_endereco);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicialização dos componentes
        etCep = findViewById(R.id.etCep);
        etLogradouro = findViewById(R.id.etLogradouro);
        etBairro = findViewById(R.id.etBairro);
        etCidade = findViewById(R.id.etCidade);
        etUf = findViewById(R.id.etUf);
        etNumero = findViewById(R.id.etNumero);
        etComplemento = findViewById(R.id.etComplemento);
    }

    // Metodo para o botão de busca (onClick="buscarCep")
    public void buscarCep(View view) {
        String cep = etCep.getText().toString();

        if (cep.length() != 8) {
            Toast.makeText(this, "Informe um CEP válido (8 dígitos)", Toast.LENGTH_SHORT).show();
            return;
        }

        // Operações de rede devem ser em Thread separada
        new Thread(() -> {
            try {
                URL url = new URL("https://viacep.com.br/ws/" + cep + "/json/");
                HttpURLConnection conexao = (HttpURLConnection) url.openConnection();
                conexao.setRequestMethod("GET");
                conexao.setConnectTimeout(5000);
                conexao.connect();

                InputStream is = conexao.getInputStream();
                Scanner scanner = new Scanner(is).useDelimiter("\\A");
                String resposta = scanner.hasNext() ? scanner.next() : "";

                JSONObject json = new JSONObject(resposta);

                runOnUiThread(() -> {
                    try {
                        if (!json.has("erro")) {
                            etLogradouro.setText(json.getString("logradouro"));
                            etBairro.setText(json.getString("bairro"));
                            etCidade.setText(json.getString("localidade"));
                            etUf.setText(json.getString("uf"));
                        } else {
                            Toast.makeText(this, "CEP não encontrado", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Erro ao conectar na API", Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }

    // Metodo para o botão de salvar (onClick="retornarEndereco")
    public void retornarEndereco(View view) {
        String logradouro = etLogradouro.getText().toString();
        String numero = etNumero.getText().toString();
        String bairro = etBairro.getText().toString();
        String cidade = etCidade.getText().toString();
        String uf = etUf.getText().toString();
        String complemento = etComplemento.getText().toString();

        // Formatação: Rua, Numero, Complemento - Bairro, Cidade - Estado
        String enderecoFormatado = logradouro + ", " + numero;
        if (!complemento.isEmpty()) {
            enderecoFormatado += ", " + complemento;
        }
        enderecoFormatado += " - " + bairro + ", " + cidade + " - " + uf;

        // Devolve o resultado para a MainActivity
        Intent resultIntent = new Intent();
        resultIntent.putExtra("endereco_final", enderecoFormatado);
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    public void voltar(View view) {
        finish();
    }
}