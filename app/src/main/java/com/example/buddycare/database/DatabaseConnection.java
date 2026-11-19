package com.example.buddycare.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.buddycare.utils.PasswordUtils;

public class DatabaseConnection extends SQLiteOpenHelper {

    private static final String DB_NAME = "buddycare.db";
    private static final int DB_VERSION = 7;

    public static final String TABELA_USUARIOS = "usuarios";
    public static final String TABELA_PETS = "pets";
    public static final String TABELA_ANUNCIOS = "anuncios";
    public static final String TABELA_ANUNCIO_PETS = "anuncio_pets";
    public static final String TABELA_COMPROMISSOS = "compromissos";

    public static final String CONTA_DEMO_EMAIL = "usuario@email.com";
    public static final String CONTA_DEMO_SENHA = "senhausuario123";

    public DatabaseConnection(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sqlUsuarios = "CREATE TABLE " + TABELA_USUARIOS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nome TEXT NOT NULL, "
                + "email TEXT UNIQUE NOT NULL, "
                + "telefone TEXT, "
                + "senha_hash TEXT, "
                + "foto TEXT, "
                + "localizacao TEXT, "
                + "tipo_autenticacao TEXT NOT NULL)";

        String sqlPets = "CREATE TABLE " + TABELA_PETS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "usuario_id INTEGER NOT NULL, "
                + "nome TEXT NOT NULL, "
                + "tipo TEXT NOT NULL, "
                + "especie TEXT NOT NULL, "
                + "raca TEXT, "
                + "sexo TEXT, "
                + "data_nascimento TEXT, "
                + "idade TEXT, "
                + "porte TEXT, "
                + "foto TEXT, "
                + "FOREIGN KEY (usuario_id) REFERENCES " + TABELA_USUARIOS + "(id) ON DELETE CASCADE)";

        String sqlAnuncios = "CREATE TABLE " + TABELA_ANUNCIOS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "usuario_id INTEGER NOT NULL, "
                + "titulo TEXT NOT NULL, "
                + "descricao TEXT, "
                + "tipo_servico TEXT NOT NULL, "
                + "cidade TEXT, "
                + "bairro TEXT, "
                + "data TEXT, "
                + "horario TEXT, "
                + "tipo_preco TEXT NOT NULL, "
                + "valor TEXT, "
                + "foto TEXT, "
                + "FOREIGN KEY (usuario_id) REFERENCES " + TABELA_USUARIOS + "(id) ON DELETE CASCADE)";

        String sqlAnuncioPets = "CREATE TABLE " + TABELA_ANUNCIO_PETS + " ("
                + "anuncio_id INTEGER NOT NULL, "
                + "pet_id INTEGER NOT NULL, "
                + "PRIMARY KEY (anuncio_id, pet_id), "
                + "FOREIGN KEY (anuncio_id) REFERENCES " + TABELA_ANUNCIOS + "(id) ON DELETE CASCADE, "
                + "FOREIGN KEY (pet_id) REFERENCES " + TABELA_PETS + "(id) ON DELETE CASCADE)";

        String sqlCompromissos = "CREATE TABLE " + TABELA_COMPROMISSOS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "usuario_id INTEGER NOT NULL, "
                + "titulo TEXT NOT NULL, "
                + "descricao TEXT, "
                + "categoria TEXT NOT NULL, "
                + "data TEXT NOT NULL, "
                + "horario TEXT NOT NULL, "
                + "FOREIGN KEY (usuario_id) REFERENCES " + TABELA_USUARIOS + "(id) ON DELETE CASCADE)";

        db.execSQL(sqlUsuarios);
        db.execSQL(sqlPets);
        db.execSQL(sqlAnuncios);
        db.execSQL(sqlAnuncioPets);
        db.execSQL(sqlCompromissos);

        inserirDadosDemonstrativos(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        recriarEstrutura(db);
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        recriarEstrutura(db);
    }

    private void recriarEstrutura(SQLiteDatabase db) {
        // Remove possíveis tabelas de versões antigas do projeto antes das tabelas principais
        Cursor cursor = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' "
                        + "AND name NOT LIKE 'sqlite_%' AND name NOT LIKE 'android_%'",
                null
        );
        java.util.List<String> tabelas = new java.util.ArrayList<>();
        while (cursor.moveToNext()) {
            tabelas.add(cursor.getString(0));
        }
        cursor.close();

        // Faz até 3 passagens para garantir remoção mesmo se houver chaves estrangeiras antigas
        for (int tentativa = 0; tentativa < 3 && !tabelas.isEmpty(); tentativa++) {
            java.util.Iterator<String> it = tabelas.iterator();
            while (it.hasNext()) {
                String tabela = it.next();
                try {
                    db.execSQL("DROP TABLE IF EXISTS \"" + tabela + "\"");
                    it.remove();
                } catch (Exception ignored) {
                }
            }
        }

        db.execSQL("DROP TABLE IF EXISTS " + TABELA_ANUNCIO_PETS);
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_COMPROMISSOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_ANUNCIOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_PETS);
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_USUARIOS);
        onCreate(db);
    }

    private void inserirDadosDemonstrativos(SQLiteDatabase db) {
        Cursor cursor = db.rawQuery(
                "SELECT id FROM " + TABELA_USUARIOS + " WHERE email = ?",
                new String[]{CONTA_DEMO_EMAIL}
        );
        boolean jaExiste = cursor.moveToFirst();
        cursor.close();
        if (jaExiste) {
            return;
        }

        ContentValues userValues = new ContentValues();
        userValues.put("nome", "Enzo");
        userValues.put("email", CONTA_DEMO_EMAIL);
        userValues.put("telefone", "(19) 99812-3456");
        userValues.put("senha_hash", PasswordUtils.gerarHashSenha(CONTA_DEMO_SENHA));
        userValues.put("foto", "foto_usuario1");
        userValues.put("localizacao", "Indaiatuba - SP");
        userValues.put("tipo_autenticacao", "OFFLINE");
        long usuarioId = db.insert(TABELA_USUARIOS, null, userValues);

        long petRexId = inserirPetDemo(db, usuarioId, "Rex", "Cachorro", "Cachorro",
                "Golden Retriever", "Masculino", "15/05/2021", "Grande", "foto_pet1");
        long petLunaId = inserirPetDemo(db, usuarioId, "Luna", "Gato", "Gato",
                "Siamês", "Feminino", "10/08/2024", "Pequeno", "foto_pet2");
        long petBentoId = inserirPetDemo(db, usuarioId, "Bento", "Outro", "Coelho",
                "Mini Lion", "Masculino", "20/01/2025", "Pequeno", "foto_pet3");

        long ad1 = inserirAnuncioDemo(db, usuarioId,
                "Passeio matinal com o Rex no parque",
                "Procuro alguém carinhoso e responsável para passear com o Rex durante 1 hora pela manhã.",
                "Passeio", "Indaiatuba", "Parque da Cidade",
                "18/11/2026", "08:00 - 09:00", "FIXO", "45,00", "foto_anuncio1");
        vincularPetDemo(db, ad1, petRexId);

        long ad2 = inserirAnuncioDemo(db, usuarioId,
                "Cuidado e alimentação para a gatinha Luna",
                "Preciso de uma pessoa de confiança para trocar água, colocar ração e brincar com a Luna.",
                "Cuidado", "Indaiatuba", "Cidade Nova",
                "20/11/2026", "14:00 - 18:00", "FIXO", "80,00", "foto_anuncio2");
        vincularPetDemo(db, ad2, petLunaId);

        long ad3 = inserirAnuncioDemo(db, usuarioId,
                "Creche Pet para o coelho Bento",
                "Busco cuidador com experiência em pequenos pets e coelhos para passar o dia com o Bento.",
                "Creche Pet", "Indaiatuba", "Jardim Esplanada",
                "22/11/2026", "09:00 - 17:00", "A_COMBINAR", "Na faixa de R$ 60,00", "foto_anuncio3");
        vincularPetDemo(db, ad3, petBentoId);

        long ad4 = inserirAnuncioDemo(db, usuarioId,
                "Cuidado de fim de semana para Rex e Luna",
                "Viagem rápida de fim de semana. Ambos são dóceis e convivem muito bem juntos.",
                "Cuidado", "Indaiatuba", "Centro",
                "28/11/2026", "10:00 - 18:00", "A_COMBINAR", "Na faixa de R$ 150,00", "foto_anuncio4");
        vincularPetDemo(db, ad4, petRexId);
        vincularPetDemo(db, ad4, petLunaId);

        long ad5 = inserirAnuncioDemo(db, usuarioId,
                "Creche Pet durante o horário comercial",
                "Espaço seguro com sombra e companhia para o Rex enquanto trabalho fora no período da tarde.",
                "Creche Pet", "Indaiatuba", "Vila Todos os Santos",
                "02/12/2026", "08:00 - 17:00", "FIXO", "70,00", "foto_anuncio5");
        vincularPetDemo(db, ad5, petRexId);

        long ad6 = inserirAnuncioDemo(db, usuarioId,
                "Passeio tranquilo no fim da tarde",
                "Caminhada leve pela Praça do Sol para o Rex gastar energia após as 17h.",
                "Passeio", "Indaiatuba", "Praça do Sol",
                "05/12/2026", "17:00 - 18:00", "FIXO", "40,00", "foto_anuncio6");
        vincularPetDemo(db, ad6, petRexId);

        inserirCompromissoDemo(db, usuarioId, "Passeio · Rex",
                "Parque da Cidade — caminhada de 1 hora",
                "Passeio", "16/11/2026", "12:00");
        inserirCompromissoDemo(db, usuarioId, "Cuidado · Luna",
                "Em casa — alimentação, água fresca e companhia",
                "Cuidado", "19/11/2026", "14:00");
        inserirCompromissoDemo(db, usuarioId, "Passeio · Rex",
                "Praça do Sol — passeio tranquilo no fim da tarde",
                "Passeio", "21/11/2026", "17:00");
        inserirCompromissoDemo(db, usuarioId, "Creche Pet · Bento",
                "Casa do Cuidador — dia de cuidados e supervisão",
                "Creche Pet", "24/11/2026", "09:00");
    }

    private long inserirPetDemo(SQLiteDatabase db, long usuarioId, String nome, String tipo,
                                String especie, String raca, String sexo, String dataNasc,
                                String porte, String foto) {
        ContentValues v = new ContentValues();
        v.put("usuario_id", usuarioId);
        v.put("nome", nome);
        v.put("tipo", tipo);
        v.put("especie", especie);
        v.put("raca", raca);
        v.put("sexo", sexo);
        v.put("data_nascimento", dataNasc);
        v.put("idade", PasswordUtils.calcularIdade(dataNasc));
        v.put("porte", porte);
        v.put("foto", foto);
        return db.insert(TABELA_PETS, null, v);
    }

    private long inserirAnuncioDemo(SQLiteDatabase db, long usuarioId, String titulo,
                                    String descricao, String tipoServico, String cidade,
                                    String bairro, String data, String horario,
                                    String tipoPreco, String valor, String foto) {
        ContentValues v = new ContentValues();
        v.put("usuario_id", usuarioId);
        v.put("titulo", titulo);
        v.put("descricao", descricao);
        v.put("tipo_servico", tipoServico);
        v.put("cidade", cidade);
        v.put("bairro", bairro);
        v.put("data", data);
        v.put("horario", horario);
        v.put("tipo_preco", tipoPreco);
        v.put("valor", valor);
        v.put("foto", foto);
        return db.insert(TABELA_ANUNCIOS, null, v);
    }

    private void vincularPetDemo(SQLiteDatabase db, long anuncioId, long petId) {
        ContentValues v = new ContentValues();
        v.put("anuncio_id", anuncioId);
        v.put("pet_id", petId);
        db.insert(TABELA_ANUNCIO_PETS, null, v);
    }

    private void inserirCompromissoDemo(SQLiteDatabase db, long usuarioId, String titulo,
                                        String descricao, String categoria,
                                        String data, String horario) {
        ContentValues v = new ContentValues();
        v.put("usuario_id", usuarioId);
        v.put("titulo", titulo);
        v.put("descricao", descricao);
        v.put("categoria", categoria);
        v.put("data", data);
        v.put("horario", horario);
        db.insert(TABELA_COMPROMISSOS, null, v);
    }
}
