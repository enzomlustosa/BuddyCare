package com.example.buddycare.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.buddycare.database.DatabaseConnection;
import com.example.buddycare.model.Pet;

import java.util.ArrayList;
import java.util.List;

public class PetDAO {

    private final DatabaseConnection connection;

    public PetDAO(Context context) {
        this.connection = new DatabaseConnection(context);
    }

    public boolean inserir(Pet pet) {
        SQLiteDatabase db = connection.getWritableDatabase();
        ContentValues values = preencherValores(pet);
        long resultado = db.insert(DatabaseConnection.TABELA_PETS, null, values);
        return resultado != -1;
    }

    public List<Pet> listarPorUsuario(int usuarioId) {
        List<Pet> lista = new ArrayList<>();
        SQLiteDatabase db = connection.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + DatabaseConnection.TABELA_PETS
                        + " WHERE usuario_id = ? ORDER BY id DESC",
                new String[]{String.valueOf(usuarioId)}
        );
        while (cursor.moveToNext()) {
            lista.add(lerCursor(cursor));
        }
        cursor.close();
        return lista;
    }

    public Pet buscarPorId(int id) {
        SQLiteDatabase db = connection.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + DatabaseConnection.TABELA_PETS + " WHERE id = ? LIMIT 1",
                new String[]{String.valueOf(id)}
        );
        Pet pet = null;
        if (cursor.moveToFirst()) {
            pet = lerCursor(cursor);
        }
        cursor.close();
        return pet;
    }

    public boolean atualizar(Pet pet) {
        SQLiteDatabase db = connection.getWritableDatabase();
        ContentValues values = preencherValores(pet);
        int linhas = db.update(
                DatabaseConnection.TABELA_PETS,
                values,
                "id = ?",
                new String[]{String.valueOf(pet.getId())}
        );
        return linhas > 0;
    }

    public boolean excluir(int petId) {
        SQLiteDatabase db = connection.getWritableDatabase();
        db.delete(DatabaseConnection.TABELA_ANUNCIO_PETS, "pet_id = ?",
                new String[]{String.valueOf(petId)});
        int linhas = db.delete(DatabaseConnection.TABELA_PETS, "id = ?",
                new String[]{String.valueOf(petId)});
        return linhas > 0;
    }

    public int contarPorUsuario(int usuarioId) {
        SQLiteDatabase db = connection.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseConnection.TABELA_PETS + " WHERE usuario_id = ?",
                new String[]{String.valueOf(usuarioId)}
        );
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    private ContentValues preencherValores(Pet pet) {
        ContentValues values = new ContentValues();
        values.put("usuario_id", pet.getUsuarioId());
        values.put("nome", pet.getNome());
        values.put("tipo", pet.getTipo());
        values.put("especie", pet.getEspecie());
        values.put("raca", pet.getRaca());
        values.put("sexo", pet.getSexo());
        values.put("data_nascimento", pet.getDataNascimento());
        values.put("idade", pet.getIdade());
        values.put("porte", pet.getPorte());
        values.put("foto", pet.getFoto());
        return values;
    }

    public static Pet lerCursor(Cursor cursor) {
        Pet pet = new Pet();
        pet.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        pet.setUsuarioId(cursor.getInt(cursor.getColumnIndexOrThrow("usuario_id")));
        pet.setNome(cursor.getString(cursor.getColumnIndexOrThrow("nome")));
        pet.setTipo(cursor.getString(cursor.getColumnIndexOrThrow("tipo")));
        pet.setEspecie(cursor.getString(cursor.getColumnIndexOrThrow("especie")));
        pet.setRaca(cursor.getString(cursor.getColumnIndexOrThrow("raca")));
        pet.setSexo(cursor.getString(cursor.getColumnIndexOrThrow("sexo")));
        pet.setDataNascimento(cursor.getString(cursor.getColumnIndexOrThrow("data_nascimento")));
        pet.setIdade(cursor.getString(cursor.getColumnIndexOrThrow("idade")));
        pet.setPorte(cursor.getString(cursor.getColumnIndexOrThrow("porte")));
        pet.setFoto(cursor.getString(cursor.getColumnIndexOrThrow("foto")));
        return pet;
    }
}
