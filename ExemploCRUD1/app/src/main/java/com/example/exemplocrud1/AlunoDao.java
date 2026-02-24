package com.example.exemplocrud1;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

public class AlunoDao {

    private Conexao conexao;

    private SQLiteDatabase banco;

    public AlunoDao(Context context){
        conexao = new Conexao(context); //Criei uma conexão
        banco = conexao.getWritableDatabase(); //Iniciar um banco de dados para escrita
    }

}
