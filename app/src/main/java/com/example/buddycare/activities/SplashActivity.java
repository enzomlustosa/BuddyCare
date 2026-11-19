package com.example.buddycare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.buddycare.R;
import com.example.buddycare.dao.UsuarioDAO;
import com.example.buddycare.database.DatabaseConnection;
import com.example.buddycare.model.Usuario;
import com.example.buddycare.utils.SessionManager;

/**
 * Tela de abertura (~1,5s) exibida ao iniciar o aplicativo.
 * Inicializa o banco de dados local e direciona para a Home (se logado) ou Login.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long TEMPO_SPLASH_MS = 1500L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable navegacaoRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Garante criação e seed inicial do SQLite logo na abertura do app
        DatabaseConnection dbHelper = new DatabaseConnection(this);
        dbHelper.getReadableDatabase();

        navegacaoRunnable = () -> {
            SessionManager session = new SessionManager(this);
            boolean sessaoValida = false;
            if (session.estaLogado()) {
                Usuario usuario = new UsuarioDAO(this).buscarPorId(session.getUsuarioId());
                if (usuario != null && usuario.getEmail().equalsIgnoreCase(session.getEmail())) {
                    sessaoValida = true;
                } else {
                    session.encerrarSessao();
                }
            }

            Intent intent = new Intent(
                    SplashActivity.this,
                    sessaoValida ? HomeActivity.class : LoginActivity.class
            );
            startActivity(intent);
            finish();
        };

        handler.postDelayed(navegacaoRunnable, TEMPO_SPLASH_MS);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (navegacaoRunnable != null) {
            handler.removeCallbacks(navegacaoRunnable);
        }
    }
}
