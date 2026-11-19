package com.example.buddycare.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.buddycare.database.DatabaseConnection;
import com.example.buddycare.model.Usuario;
import com.example.buddycare.utils.PasswordUtils;

public class UsuarioDAO {

    private final DatabaseConnection connection;

    public UsuarioDAO(Context context) {
        this.connection = new DatabaseConnection(context);
    }

    public long inserir(Usuario usuario) {
        SQLiteDatabase db = connection.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nome", usuario.getNome());
        values.put("email", usuario.getEmail());
        values.put("telefone", usuario.getTelefone());
        values.put("senha_hash", usuario.getSenhaHash());
        values.put("foto", usuario.getFoto());
        values.put("localizacao", usuario.getLocalizacao());
        values.put("tipo_autenticacao", usuario.getTipoAutenticacao());
        return db.insert(DatabaseConnection.TABELA_USUARIOS, null, values);
    }

    public Usuario login(String email, String senha) {
        Usuario usuario = buscarPorEmail(email);
        if (usuario == null) {
            return null;
        }
        if (PasswordUtils.verificarSenha(senha, usuario.getSenhaHash())) {
            return usuario;
        }
        return null;
    }

    public Usuario buscarPorEmail(String email) {
        SQLiteDatabase db = connection.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + DatabaseConnection.TABELA_USUARIOS + " WHERE email = ? LIMIT 1",
                new String[]{email}
        );
        Usuario usuario = null;
        if (cursor.moveToFirst()) {
            usuario = lerCursor(cursor);
        }
        cursor.close();
        return usuario;
    }

    public Usuario buscarPorId(int id) {
        SQLiteDatabase db = connection.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + DatabaseConnection.TABELA_USUARIOS + " WHERE id = ? LIMIT 1",
                new String[]{String.valueOf(id)}
        );
        Usuario usuario = null;
        if (cursor.moveToFirst()) {
            usuario = lerCursor(cursor);
        }
        cursor.close();
        return usuario;
    }

    public boolean atualizar(Usuario usuario) {
        SQLiteDatabase db = connection.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nome", usuario.getNome());
        values.put("telefone", usuario.getTelefone());
        values.put("foto", usuario.getFoto());
        values.put("localizacao", usuario.getLocalizacao());
        int linhas = db.update(
                DatabaseConnection.TABELA_USUARIOS,
                values,
                "id = ?",
                new String[]{String.valueOf(usuario.getId())}
        );
        return linhas > 0;
    }

    private Usuario lerCursor(Cursor cursor) {
        Usuario u = new Usuario();
        u.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        u.setNome(cursor.getString(cursor.getColumnIndexOrThrow("nome")));
        u.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
        u.setTelefone(cursor.getString(cursor.getColumnIndexOrThrow("telefone")));
        u.setSenhaHash(cursor.getString(cursor.getColumnIndexOrThrow("senha_hash")));
        u.setFoto(cursor.getString(cursor.getColumnIndexOrThrow("foto")));
        u.setLocalizacao(cursor.getString(cursor.getColumnIndexOrThrow("localizacao")));
        u.setTipoAutenticacao(cursor.getString(cursor.getColumnIndexOrThrow("tipo_autenticacao")));
        return u;
    }
}
