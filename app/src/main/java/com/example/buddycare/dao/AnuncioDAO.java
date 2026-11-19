package com.example.buddycare.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.buddycare.database.DatabaseConnection;
import com.example.buddycare.model.Anuncio;
import com.example.buddycare.model.Pet;

import java.util.ArrayList;
import java.util.List;

public class AnuncioDAO {

    private final DatabaseConnection connection;

    public AnuncioDAO(Context context) {
        this.connection = new DatabaseConnection(context);
    }

    public boolean inserir(Anuncio anuncio, List<Integer> petIds) {
        SQLiteDatabase db = connection.getWritableDatabase();
        ContentValues values = preencherValores(anuncio);
        long anuncioId = db.insert(DatabaseConnection.TABELA_ANUNCIOS, null, values);
        if (anuncioId == -1) {
            return false;
        }
        salvarVinculosPets(db, (int) anuncioId, petIds);
        return true;
    }

    public List<Anuncio> listarPorUsuario(int usuarioId) {
        List<Anuncio> lista = new ArrayList<>();
        SQLiteDatabase db = connection.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + DatabaseConnection.TABELA_ANUNCIOS
                        + " WHERE usuario_id = ? ORDER BY id DESC",
                new String[]{String.valueOf(usuarioId)}
        );
        while (cursor.moveToNext()) {
            lista.add(lerCursor(cursor));
        }
        cursor.close();
        return lista;
    }

    public Anuncio buscarPorId(int id) {
        SQLiteDatabase db = connection.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + DatabaseConnection.TABELA_ANUNCIOS + " WHERE id = ? LIMIT 1",
                new String[]{String.valueOf(id)}
        );
        Anuncio anuncio = null;
        if (cursor.moveToFirst()) {
            anuncio = lerCursor(cursor);
        }
        cursor.close();
        return anuncio;
    }

    public boolean atualizar(Anuncio anuncio, List<Integer> petIds) {
        SQLiteDatabase db = connection.getWritableDatabase();
        ContentValues values = preencherValores(anuncio);
        int linhas = db.update(
                DatabaseConnection.TABELA_ANUNCIOS,
                values,
                "id = ?",
                new String[]{String.valueOf(anuncio.getId())}
        );
        if (linhas > 0) {
            db.delete(DatabaseConnection.TABELA_ANUNCIO_PETS, "anuncio_id = ?",
                    new String[]{String.valueOf(anuncio.getId())});
            salvarVinculosPets(db, anuncio.getId(), petIds);
            return true;
        }
        return false;
    }

    public boolean excluir(int anuncioId) {
        SQLiteDatabase db = connection.getWritableDatabase();
        db.delete(DatabaseConnection.TABELA_ANUNCIO_PETS, "anuncio_id = ?",
                new String[]{String.valueOf(anuncioId)});
        int linhas = db.delete(DatabaseConnection.TABELA_ANUNCIOS, "id = ?",
                new String[]{String.valueOf(anuncioId)});
        return linhas > 0;
    }

    public List<Pet> listarPetsDoAnuncio(int anuncioId) {
        List<Pet> pets = new ArrayList<>();
        SQLiteDatabase db = connection.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT p.* FROM " + DatabaseConnection.TABELA_PETS + " p "
                        + "INNER JOIN " + DatabaseConnection.TABELA_ANUNCIO_PETS + " ap "
                        + "ON p.id = ap.pet_id WHERE ap.anuncio_id = ?",
                new String[]{String.valueOf(anuncioId)}
        );
        while (cursor.moveToNext()) {
            pets.add(PetDAO.lerCursor(cursor));
        }
        cursor.close();
        return pets;
    }

    public List<Integer> listarIdsPetsDoAnuncio(int anuncioId) {
        List<Integer> ids = new ArrayList<>();
        SQLiteDatabase db = connection.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT pet_id FROM " + DatabaseConnection.TABELA_ANUNCIO_PETS
                        + " WHERE anuncio_id = ?",
                new String[]{String.valueOf(anuncioId)}
        );
        while (cursor.moveToNext()) {
            ids.add(cursor.getInt(0));
        }
        cursor.close();
        return ids;
    }

    public int contarPorUsuario(int usuarioId) {
        SQLiteDatabase db = connection.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseConnection.TABELA_ANUNCIOS + " WHERE usuario_id = ?",
                new String[]{String.valueOf(usuarioId)}
        );
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    private void salvarVinculosPets(SQLiteDatabase db, int anuncioId, List<Integer> petIds) {
        if (petIds == null) {
            return;
        }
        for (int petId : petIds) {
            ContentValues v = new ContentValues();
            v.put("anuncio_id", anuncioId);
            v.put("pet_id", petId);
            db.insert(DatabaseConnection.TABELA_ANUNCIO_PETS, null, v);
        }
    }

    private ContentValues preencherValores(Anuncio anuncio) {
        ContentValues values = new ContentValues();
        values.put("usuario_id", anuncio.getUsuarioId());
        values.put("titulo", anuncio.getTitulo());
        values.put("descricao", anuncio.getDescricao());
        values.put("tipo_servico", anuncio.getTipoServico());
        values.put("cidade", anuncio.getCidade());
        values.put("bairro", anuncio.getBairro());
        values.put("data", anuncio.getData());
        values.put("horario", anuncio.getHorario());
        values.put("tipo_preco", anuncio.getTipoPreco());
        values.put("valor", anuncio.getValor());
        values.put("foto", anuncio.getFoto());
        return values;
    }

    private Anuncio lerCursor(Cursor cursor) {
        Anuncio a = new Anuncio();
        a.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        a.setUsuarioId(cursor.getInt(cursor.getColumnIndexOrThrow("usuario_id")));
        a.setTitulo(cursor.getString(cursor.getColumnIndexOrThrow("titulo")));
        a.setDescricao(cursor.getString(cursor.getColumnIndexOrThrow("descricao")));
        a.setTipoServico(cursor.getString(cursor.getColumnIndexOrThrow("tipo_servico")));
        a.setCidade(cursor.getString(cursor.getColumnIndexOrThrow("cidade")));
        a.setBairro(cursor.getString(cursor.getColumnIndexOrThrow("bairro")));
        a.setData(cursor.getString(cursor.getColumnIndexOrThrow("data")));
        a.setHorario(cursor.getString(cursor.getColumnIndexOrThrow("horario")));
        a.setTipoPreco(cursor.getString(cursor.getColumnIndexOrThrow("tipo_preco")));
        a.setValor(cursor.getString(cursor.getColumnIndexOrThrow("valor")));
        a.setFoto(cursor.getString(cursor.getColumnIndexOrThrow("foto")));
        return a;
    }
}
