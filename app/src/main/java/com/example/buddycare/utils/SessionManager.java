package com.example.buddycare.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "BuddyCareSession";
    private static final String KEY_USUARIO_ID = "usuario_id";
    private static final String KEY_EMAIL = "usuario_email";
    private static final String KEY_TIPO_AUTH = "tipo_autenticacao";
    private static final String KEY_LOGADO = "esta_logado";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void iniciarSessao(int usuarioId, String email, String tipoAutenticacao) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_USUARIO_ID, usuarioId);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_TIPO_AUTH, tipoAutenticacao);
        editor.putBoolean(KEY_LOGADO, true);
        editor.apply();
    }

    public boolean estaLogado() {
        return prefs.getBoolean(KEY_LOGADO, false) && getUsuarioId() > 0;
    }

    public int getUsuarioId() {
        return prefs.getInt(KEY_USUARIO_ID, -1);
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public String getTipoAutenticacao() {
        return prefs.getString(KEY_TIPO_AUTH, "OFFLINE");
    }

    public boolean isContaOffline() {
        return "OFFLINE".equals(getTipoAutenticacao());
    }

    public void encerrarSessao() {
        prefs.edit().clear().apply();
    }
}
