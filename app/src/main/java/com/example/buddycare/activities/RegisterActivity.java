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
import com.example.buddycare.model.Usuario;
import com.example.buddycare.utils.FirebaseAuthHelper;
import com.example.buddycare.utils.PasswordUtils;
import com.example.buddycare.utils.SessionManager;
import com.google.firebase.auth.FirebaseUser;

/**
 * Tela de criação de conta de usuário.
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText edtNomeRegistro;
    private EditText edtEmailRegistro;
    private EditText edtTelefoneRegistro;
    private EditText edtSenhaRegistro;
    private AppCompatButton btnCadastrar;
    private TextView txtVoltarLogin;

    private UsuarioDAO usuarioDAO;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        usuarioDAO = new UsuarioDAO(this);
        sessionManager = new SessionManager(this);

        inicializarComponentes();
        configurarEventos();
    }

    private void inicializarComponentes() {
        edtNomeRegistro = findViewById(R.id.edtNomeRegistro);
        edtEmailRegistro = findViewById(R.id.edtEmailRegistro);
        edtTelefoneRegistro = findViewById(R.id.edtTelefoneRegistro);
        edtSenhaRegistro = findViewById(R.id.edtSenhaRegistro);
        btnCadastrar = findViewById(R.id.btnCadastrar);
        txtVoltarLogin = findViewById(R.id.txtVoltarLogin);
    }

    private void configurarEventos() {
        btnCadastrar.setOnClickListener(v -> cadastrarUsuario());
        txtVoltarLogin.setOnClickListener(v -> finish());
    }

    private void cadastrarUsuario() {
        String nome = edtNomeRegistro.getText().toString().trim();
        String email = edtEmailRegistro.getText().toString().trim().toLowerCase();
        String telefone = edtTelefoneRegistro.getText().toString().trim();
        String senha = edtSenhaRegistro.getText().toString();

        if (TextUtils.isEmpty(nome)) {
            edtNomeRegistro.setError("Informe seu nome completo");
            edtNomeRegistro.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmailRegistro.setError("Informe um email válido");
            edtEmailRegistro.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(telefone)) {
            edtTelefoneRegistro.setError("Informe seu telefone");
            edtTelefoneRegistro.requestFocus();
            return;
        }
        if (senha.length() < 6) {
            edtSenhaRegistro.setError("A senha deve ter ao menos 6 caracteres");
            edtSenhaRegistro.requestFocus();
            return;
        }

        if (usuarioDAO.buscarPorEmail(email) != null) {
            edtEmailRegistro.setError("Já existe uma conta cadastrada com este email");
            edtEmailRegistro.requestFocus();
            return;
        }

        if (FirebaseAuthHelper.isFirebaseDisponivel(this)) {
            btnCadastrar.setEnabled(false);
            btnCadastrar.setText("Cadastrando...");
            FirebaseAuthHelper.cadastrar(this, email, senha, new FirebaseAuthHelper.AuthCallback() {
                @Override
                public void onSucesso(FirebaseUser user) {
                    btnCadastrar.setEnabled(true);
                    btnCadastrar.setText(R.string.btn_cadastrar);
                    salvarUsuarioNoSqliteEEntrar(nome, email, telefone, senha, "FIREBASE");
                }

                @Override
                public void onErro(String mensagem) {
                    btnCadastrar.setEnabled(true);
                    btnCadastrar.setText(R.string.btn_cadastrar);
                    Toast.makeText(RegisterActivity.this, mensagem, Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            salvarUsuarioNoSqliteEEntrar(nome, email, telefone, senha, "LOCAL");
        }
    }

    private void salvarUsuarioNoSqliteEEntrar(String nome, String email, String telefone,
                                              String senha, String tipoAutenticacao) {
        Usuario novoUsuario = new Usuario();
        novoUsuario.setNome(nome);
        novoUsuario.setEmail(email);
        novoUsuario.setTelefone(telefone);
        novoUsuario.setSenhaHash(PasswordUtils.gerarHashSenha(senha));
        novoUsuario.setFoto("foto_usuario1");
        novoUsuario.setLocalizacao("");
        novoUsuario.setTipoAutenticacao(tipoAutenticacao);

        long novoId = usuarioDAO.inserir(novoUsuario);
        if (novoId > 0) {
            sessionManager.iniciarSessao((int) novoId, email, tipoAutenticacao);
            Toast.makeText(this, "Conta criada com sucesso!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(RegisterActivity.this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Não foi possível criar a conta. Tente novamente.", Toast.LENGTH_SHORT).show();
        }
    }
}
