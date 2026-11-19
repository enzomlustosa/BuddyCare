package com.example.buddycare.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.buddycare.database.DatabaseConnection;
import com.example.buddycare.model.Compromisso;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CompromissoDAO {

    private final DatabaseConnection connection;

    public CompromissoDAO(Context context) {
        this.connection = new DatabaseConnection(context);
    }

    public boolean inserir(Compromisso compromisso) {
        SQLiteDatabase db = connection.getWritableDatabase();
        ContentValues values = preencherValores(compromisso);
        long resultado = db.insert(DatabaseConnection.TABELA_COMPROMISSOS, null, values);
        return resultado != -1;
    }

    public List<Compromisso> listarPorUsuario(int usuarioId, String filtroCategoria) {
        List<Compromisso> lista = new ArrayList<>();
        SQLiteDatabase db = connection.getReadableDatabase();

        Cursor cursor;
        if (filtroCategoria == null || "Todos".equals(filtroCategoria)) {
            cursor = db.rawQuery(
                    "SELECT * FROM " + DatabaseConnection.TABELA_COMPROMISSOS
                            + " WHERE usuario_id = ?",
                    new String[]{String.valueOf(usuarioId)}
            );
        } else {
            cursor = db.rawQuery(
                    "SELECT * FROM " + DatabaseConnection.TABELA_COMPROMISSOS
                            + " WHERE usuario_id = ? AND categoria = ?",
                    new String[]{String.valueOf(usuarioId), filtroCategoria}
            );
        }

        while (cursor.moveToNext()) {
            lista.add(lerCursor(cursor));
        }
        cursor.close();

        Collections.sort(lista, (c1, c2) -> compararDataHora(c1, c2));
        return lista;
    }

    public Compromisso buscarProximoCompromisso(int usuarioId) {
        List<Compromisso> todos = listarPorUsuario(usuarioId, "Todos");
        if (todos.isEmpty()) {
            return null;
        }
        return todos.get(0);
    }

    public boolean atualizar(Compromisso compromisso) {
        SQLiteDatabase db = connection.getWritableDatabase();
        ContentValues values = preencherValores(compromisso);
        int linhas = db.update(
                DatabaseConnection.TABELA_COMPROMISSOS,
                values,
                "id = ?",
                new String[]{String.valueOf(compromisso.getId())}
        );
        return linhas > 0;
    }

    public boolean excluir(int id) {
        SQLiteDatabase db = connection.getWritableDatabase();
        int linhas = db.delete(
                DatabaseConnection.TABELA_COMPROMISSOS,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
        return linhas > 0;
    }

    private int compararDataHora(Compromisso c1, Compromisso c2) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        try {
            Date d1 = sdf.parse(c1.getData() + " " + c1.getHorario());
            Date d2 = sdf.parse(c2.getData() + " " + c2.getHorario());
            if (d1 != null && d2 != null) {
                return d1.compareTo(d2);
            }
        } catch (ParseException ignored) {
        }
        return c1.getData().compareTo(c2.getData());
    }

    private ContentValues preencherValores(Compromisso compromisso) {
        ContentValues values = new ContentValues();
        values.put("usuario_id", compromisso.getUsuarioId());
        values.put("titulo", compromisso.getTitulo());
        values.put("descricao", compromisso.getDescricao());
        values.put("categoria", compromisso.getCategoria());
        values.put("data", compromisso.getData());
        values.put("horario", compromisso.getHorario());
        return values;
    }

    private Compromisso lerCursor(Cursor cursor) {
        Compromisso c = new Compromisso();
        c.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        c.setUsuarioId(cursor.getInt(cursor.getColumnIndexOrThrow("usuario_id")));
        c.setTitulo(cursor.getString(cursor.getColumnIndexOrThrow("titulo")));
        c.setDescricao(cursor.getString(cursor.getColumnIndexOrThrow("descricao")));
        c.setCategoria(cursor.getString(cursor.getColumnIndexOrThrow("categoria")));
        c.setData(cursor.getString(cursor.getColumnIndexOrThrow("data")));
        c.setHorario(cursor.getString(cursor.getColumnIndexOrThrow("horario")));
        return c;
    }
}
