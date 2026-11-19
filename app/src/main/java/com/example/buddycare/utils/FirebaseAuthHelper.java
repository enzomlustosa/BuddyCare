package com.example.buddycare.utils;

import android.content.Context;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;

/**
 * Helper simples para autenticação de usuário via Firebase Auth (Email/Senha).
 * Os demais dados do app permanecem 100% offline no SQLite.
 */
public final class FirebaseAuthHelper {

    public interface AuthCallback {
        void onSucesso(FirebaseUser user);
        void onErro(String mensagem);
    }

    private FirebaseAuthHelper() {
    }

    /**
     * Verifica se o google-services.json está configurado e o Firebase inicializado.
     */
    public static boolean isFirebaseDisponivel(Context context) {
        try {
            return !FirebaseApp.getApps(context).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public static void cadastrar(Context context, String email, String senha, AuthCallback callback) {
        if (!isFirebaseDisponivel(context)) {
            callback.onErro("Firebase não configurado neste projeto.");
            return;
        }
        FirebaseAuth.getInstance()
                .createUserWithEmailAndPassword(email, senha)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSucesso(FirebaseAuth.getInstance().getCurrentUser());
                    } else {
                        callback.onErro(traduzirErro(task.getException()));
                    }
                });
    }

    public static void entrar(Context context, String email, String senha, AuthCallback callback) {
        if (!isFirebaseDisponivel(context)) {
            callback.onErro("Firebase não configurado neste projeto.");
            return;
        }
        FirebaseAuth.getInstance()
                .signInWithEmailAndPassword(email, senha)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSucesso(FirebaseAuth.getInstance().getCurrentUser());
                    } else {
                        callback.onErro(traduzirErro(task.getException()));
                    }
                });
    }

    public static void sair(Context context) {
        if (isFirebaseDisponivel(context)) {
            FirebaseAuth.getInstance().signOut();
        }
    }

    private static String traduzirErro(Exception e) {
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "Este email já está cadastrado no Firebase.";
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return "Email ou senha inválidos.";
        }
        if (e != null && e.getMessage() != null && e.getMessage().toLowerCase().contains("network")) {
            return "Sem conexão com a internet para autenticar no Firebase.";
        }
        return "Falha na autenticação. Verifique seus dados.";
    }
}
