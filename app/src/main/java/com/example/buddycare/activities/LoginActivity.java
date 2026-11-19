package com.example.buddycare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.example.buddycare.R;
import com.example.buddycare.dao.UsuarioDAO;
import com.example.buddycare.database.DatabaseConnection;
import com.example.buddycare.model.Usuario;
import com.example.buddycare.utils.FirebaseAuthHelper;
import com.example.buddycare.utils.PasswordUtils;
import com.example.buddycare.utils.SessionManager;
import com.google.firebase.auth.FirebaseUser;

/**
 * Tela de Login com autenticação local no SQLite (e suporte Firebase quando configurado).
 */
public class LoginActivity extends AppCompatActivity {

    private EditText edtEmailLogin;
    private EditText edtSenhaLogin;
    private AppCompatButton btnEntrar;
    private TextView txtIrParaCadastro;
    private TextView txtPreencherDemo;

    private UsuarioDAO usuarioDAO;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        usuarioDAO = new UsuarioDAO(this);
        sessionManager = new SessionManager(this);

        if (sessionManager.estaLogado()) {
            abrirHome();
            return;
        }

        inicializarComponentes();
        configurarEventos();
    }

    private void inicializarComponentes() {
        edtEmailLogin = findViewById(R.id.edtEmailLogin);
        edtSenhaLogin = findViewById(R.id.edtSenhaLogin);
        btnEntrar = findViewById(R.id.btnEntrar);
        txtIrParaCadastro = findViewById(R.id.txtIrParaCadastro);
        txtPreencherDemo = findViewById(R.id.txtPreencherDemo);
    }

    private void configurarEventos() {
        btnEntrar.setOnClickListener(v -> realizarLogin());

        txtIrParaCadastro.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        txtPreencherDemo.setOnClickListener(v -> {
            edtEmailLogin.setText(DatabaseConnection.CONTA_DEMO_EMAIL);
            edtSenhaLogin.setText(DatabaseConnection.CONTA_DEMO_SENHA);
            Toast.makeText(this, "Conta demonstrativa preenchida. Toque em Entrar.", Toast.LENGTH_SHORT).show();
        });
    }

    private void realizarLogin() {
        String email = edtEmailLogin.getText().toString().trim().toLowerCase();
        String senha = edtSenhaLogin.getText().toString();

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmailLogin.setError("Informe um email válido");
            edtEmailLogin.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(senha)) {
            edtSenhaLogin.setError("Informe sua senha");
            edtSenhaLogin.requestFocus();
            return;
        }

        if (DatabaseConnection.CONTA_DEMO_EMAIL.equals(email)) {
            autenticarLocalmente(email, senha, null);
            return;
        }

        if (FirebaseAuthHelper.isFirebaseDisponivel(this)) {
            btnEntrar.setEnabled(false);
            btnEntrar.setText("Entrando...");
            FirebaseAuthHelper.entrar(this, email, senha, new FirebaseAuthHelper.AuthCallback() {
                @Override
                public void onSucesso(FirebaseUser user) {
                    btnEntrar.setEnabled(true);
                    btnEntrar.setText(R.string.btn_entrar);
                    sincronizarUsuarioFirebaseEEntrar(email, senha, user);
                }

                @Override
                public void onErro(String mensagem) {
                    btnEntrar.setEnabled(true);
                    btnEntrar.setText(R.string.btn_entrar);
                    autenticarLocalmente(email, senha, mensagem);
                }
            });
        } else {
            autenticarLocalmente(email, senha, null);
        }
    }

    private void autenticarLocalmente(String email, String senha, String mensagemErroFirebase) {
        Usuario usuarioLocal = usuarioDAO.login(email, senha);
        if (usuarioLocal != null) {
            sessionManager.iniciarSessao(
                    usuarioLocal.getId(),
                    usuarioLocal.getEmail(),
                    usuarioLocal.getTipoAutenticacao()
            );
            abrirHome();
        } else {
            String erro = mensagemErroFirebase != null ? mensagemErroFirebase : "Email ou senha incorretos.";
            Toast.makeText(this, erro, Toast.LENGTH_SHORT).show();
        }
    }

    private void sincronizarUsuarioFirebaseEEntrar(String email, String senha, FirebaseUser firebaseUser) {
        Usuario usuario = usuarioDAO.buscarPorEmail(email);
        if (usuario == null) {
            String nomeFallback = email.contains("@") ? email.substring(0, email.indexOf('@')) : "Tutor";
            String nome = (firebaseUser != null && !TextUtils.isEmpty(firebaseUser.getDisplayName()))
                    ? firebaseUser.getDisplayName()
                    : nomeFallback;

            Usuario novo = new Usuario();
            novo.setNome(nome);
            novo.setEmail(email);
            novo.setTelefone("");
            novo.setSenhaHash(PasswordUtils.gerarHashSenha(senha));
            novo.setFoto("foto_usuario1");
            novo.setLocalizacao("");
            novo.setTipoAutenticacao("FIREBASE");

            long novoId = usuarioDAO.inserir(novo);
            if (novoId > 0) {
                sessionManager.iniciarSessao((int) novoId, email, "FIREBASE");
                abrirHome();
                return;
            }
            Toast.makeText(this, "Erro ao preparar perfil local.", Toast.LENGTH_SHORT).show();
            return;
        }

        sessionManager.iniciarSessao(usuario.getId(), usuario.getEmail(), "FIREBASE");
        abrirHome();
    }

    private void abrirHome() {
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
