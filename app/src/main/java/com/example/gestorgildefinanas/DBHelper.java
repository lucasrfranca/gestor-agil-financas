package com.example.gestorgildefinanas;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.Cursor;
import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "gaf_banco.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_DESPESAS = "despesas";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TIPO = "tipo";
    private static final String COLUMN_VALOR = "valor";
    private static final String COLUMN_DATA = "data";
    private static final String COLUMN_DESCRICAO = "descricao";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String queryCriarTabela = "CREATE TABLE " + TABLE_DESPESAS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TIPO + " TEXT, " +
                COLUMN_VALOR + " REAL, " +
                COLUMN_DATA + " TEXT, " +
                COLUMN_DESCRICAO + " TEXT)";

        db.execSQL(queryCriarTabela);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DESPESAS);
        onCreate(db);
    }

    public long adicionarDespesa(Despesa despesa) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_TIPO, despesa.getTipo());
        values.put(COLUMN_VALOR, despesa.getValor());
        values.put(COLUMN_DATA, despesa.getData());
        values.put(COLUMN_DESCRICAO, despesa.getDescricao());

        long idGerado = db.insert(TABLE_DESPESAS, null, values);

        db.close();
        return idGerado;
    }

    public List<Despesa> listarDespesasPorMes(String mesAnoPesquisa) {
        List<Despesa> listaDespesas = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String queryBusca = "SELECT * FROM " + TABLE_DESPESAS + " WHERE " + COLUMN_DATA + " LIKE ?";
        Cursor cursor = db.rawQuery(queryBusca, new String[]{"%/" + mesAnoPesquisa});
        
        if (cursor.moveToFirst()) {
            do {
                Despesa despesa = new Despesa();
                despesa.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                despesa.setTipo(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIPO)));
                despesa.setValor(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_VALOR)));
                despesa.setData(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATA)));
                despesa.setDescricao(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRICAO)));

                listaDespesas.add(despesa);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return listaDespesas;
    }

    public void atualizarDespesa(Despesa despesa) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_TIPO, despesa.getTipo());
        values.put(COLUMN_VALOR, despesa.getValor());
        values.put(COLUMN_DATA, despesa.getData());
        values.put(COLUMN_DESCRICAO, despesa.getDescricao());

        db.update(TABLE_DESPESAS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(despesa.getId())});
        db.close();
    }

    public void deletarDespesa(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        db.delete(TABLE_DESPESAS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }
}