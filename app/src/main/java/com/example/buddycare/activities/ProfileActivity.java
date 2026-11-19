package com.example.buddycare.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.example.buddycare.R;
import com.example.buddycare.dao.UsuarioDAO;
import com.example.buddycare.model.Usuario;
import com.example.buddycare.utils.FirebaseAuthHelper;
import com.example.buddycare.utils.ImageUtils;
import com.example.buddycare.utils.LocationUtils;
import com.example.buddycare.utils.NavigationUtils;
import com.example.buddycare.utils.SessionManager;

import java.io.File;

/**
 * Tela de perfil do usuário com edição de dados, troca de foto e logout.
 */
public class ProfileActivity extends AppCompatActivity {

    private FrameLayout frameFotoPerfil;
    private ImageView imgFotoPerfil;
    private TextView txtTipoContaPerfil;
    private EditText edtNomePerfil;
    private EditText edtEmailPerfil;
    private EditText edtTelefonePerfil;
    private EditText edtLocalizacaoPerfil;
    private TextView btnUsarGpsPerfil;
    private AppCompatButton btnSalvarPerfil;
    private AppCompatButton btnSairConta;

    private SessionManager sessionManager;
    private UsuarioDAO usuarioDAO;
    private Usuario usuarioAtual;

    private String caminhoFotoAtual = "";
    private File arquivoCameraTemp;
    private ActivityResultLauncher<Uri> cameraLauncher;
    private ActivityResultLauncher<String> galeriaLauncher;
    private ActivityResultLauncher<String[]> permissaoGpsLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sessionManager = new SessionManager(this);
        usuarioDAO = new UsuarioDAO(this);

        registrarLaunchersMidia();
        inicializarComponentes();
        configurarEventos();
        NavigationUtils.configurarBarraInferior(this, NavigationUtils.ABA_PERFIL);
        carregarDados();
    }

    private void registrarLaunchersMidia() {
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                sucesso -> {
                    if (sucesso && arquivoCameraTemp != null && arquivoCameraTemp.exists()) {
                        caminhoFotoAtual = arquivoCameraTemp.getAbsolutePath();
                        ImageUtils.carregarImagem(this, caminhoFotoAtual, imgFotoPerfil, R.drawable.foto_usuario1);
                    }
                }
        );

        galeriaLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        String caminhoSalvo = ImageUtils.copiarImagemParaInterno(this, uri);
                        if (caminhoSalvo != null) {
                            caminhoFotoAtual = caminhoSalvo;
                            ImageUtils.carregarImagem(this, caminhoFotoAtual, imgFotoPerfil, R.drawable.foto_usuario1);
                        } else {
                            Toast.makeText(this, "Não foi possível carregar a imagem.", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        permissaoGpsLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                resultado -> {
                    if (LocationUtils.temPermissaoLocalizacao(this)) {
                        preencherCidadePeloGps();
                    } else {
                        Toast.makeText(this, "Permissão de localização negada.", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void inicializarComponentes() {
        frameFotoPerfil = findViewById(R.id.frameFotoPerfil);
        imgFotoPerfil = findViewById(R.id.imgFotoPerfil);
        txtTipoContaPerfil = findViewById(R.id.txtTipoContaPerfil);
        edtNomePerfil = findViewById(R.id.edtNomePerfil);
        edtEmailPerfil = findViewById(R.id.edtEmailPerfil);
        edtTelefonePerfil = findViewById(R.id.edtTelefonePerfil);
        edtLocalizacaoPerfil = findViewById(R.id.edtLocalizacaoPerfil);
        btnUsarGpsPerfil = findViewById(R.id.btnUsarGpsPerfil);
        btnSalvarPerfil = findViewById(R.id.btnSalvarPerfil);
        btnSairConta = findViewById(R.id.btnSairConta);
    }

    private void configurarEventos() {
        frameFotoPerfil.setOnClickListener(v ->
                ImageUtils.mostrarDialogoEscolhaFoto(this, this::abrirCamera, this::abrirGaleria));

        btnUsarGpsPerfil.setOnClickListener(v -> solicitarOuObterGps());
        btnSalvarPerfil.setOnClickListener(v -> salvarPerfil());
        btnSairConta.setOnClickListener(v -> confirmarSaida());
    }

    private void solicitarOuObterGps() {
        if (LocationUtils.temPermissaoLocalizacao(this)) {
            preencherCidadePeloGps();
        } else {
            permissaoGpsLauncher.launch(LocationUtils.permissoesLocalizacao());
        }
    }

    private void preencherCidadePeloGps() {
        Toast.makeText(this, "Buscando cidade pelo GPS...", Toast.LENGTH_SHORT).show();
        LocationUtils.obterCidadeAtual(this, new LocationUtils.LocalizacaoCallback() {
            @Override
            public void onLocalizacaoEncontrada(String cidade, String bairro, String resumoCidade) {
                edtLocalizacaoPerfil.setText(resumoCidade);
                Toast.makeText(ProfileActivity.this, "Cidade preenchida pelo GPS!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onErro(String mensagem) {
                Toast.makeText(ProfileActivity.this, mensagem, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void abrirCamera() {
        try {
            arquivoCameraTemp = ImageUtils.criarArquivoCamera(this);
            Uri uri = ImageUtils.obterUriParaArquivo(this, arquivoCameraTemp);
            cameraLauncher.launch(uri);
        } catch (Exception e) {
            Toast.makeText(this, "Não foi possível abrir a câmera.", Toast.LENGTH_SHORT).show();
        }
    }

    private void abrirGaleria() {
        galeriaLauncher.launch("image/*");
    }

    private void carregarDados() {
        usuarioAtual = usuarioDAO.buscarPorId(sessionManager.getUsuarioId());
        if (usuarioAtual == null) {
            encerrarSessaoEVoltarLogin();
            return;
        }

        edtNomePerfil.setText(usuarioAtual.getNome());
        edtEmailPerfil.setText(usuarioAtual.getEmail());
        edtTelefonePerfil.setText(usuarioAtual.getTelefone());
        edtLocalizacaoPerfil.setText(usuarioAtual.getLocalizacao());

        String tipoAuth = usuarioAtual.getTipoAutenticacao();
        if ("OFFLINE".equalsIgnoreCase(tipoAuth)) {
            txtTipoContaPerfil.setText("Conta Demonstrativa Offline");
        } else if ("FIREBASE".equalsIgnoreCase(tipoAuth)) {
            txtTipoContaPerfil.setText("Conta Firebase + Dados Offline");
        } else {
            txtTipoContaPerfil.setText("Conta Local Offline");
        }

        caminhoFotoAtual = usuarioAtual.getFoto() != null ? usuarioAtual.getFoto() : "foto_usuario1";
        ImageUtils.carregarImagem(this, caminhoFotoAtual, imgFotoPerfil, R.drawable.foto_usuario1);
    }

    private void salvarPerfil() {
        if (usuarioAtual == null) {
            return;
        }

        String nome = edtNomePerfil.getText().toString().trim();
        String telefone = edtTelefonePerfil.getText().toString().trim();
        String localizacao = edtLocalizacaoPerfil.getText().toString().trim();

        if (TextUtils.isEmpty(nome)) {
            edtNomePerfil.setError("Informe seu nome");
            edtNomePerfil.requestFocus();
            return;
        }

        usuarioAtual.setNome(nome);
        usuarioAtual.setTelefone(telefone);
        usuarioAtual.setLocalizacao(localizacao);
        usuarioAtual.setFoto(caminhoFotoAtual);

        if (usuarioDAO.atualizar(usuarioAtual)) {
            Toast.makeText(this, "Perfil atualizado com sucesso!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Erro ao atualizar perfil.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmarSaida() {
        new AlertDialog.Builder(this)
                .setTitle("Sair da conta")
                .setMessage("Deseja encerrar sua sessão atual no BuddyCare?")
                .setPositiveButton("Sair", (dialog, which) -> encerrarSessaoEVoltarLogin())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void encerrarSessaoEVoltarLogin() {
        FirebaseAuthHelper.sair(this);
        sessionManager.encerrarSessao();
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
