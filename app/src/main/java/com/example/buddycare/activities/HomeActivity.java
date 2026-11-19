package com.example.buddycare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.example.buddycare.R;
import com.example.buddycare.dao.AnuncioDAO;
import com.example.buddycare.dao.CompromissoDAO;
import com.example.buddycare.dao.PetDAO;
import com.example.buddycare.dao.UsuarioDAO;
import com.example.buddycare.model.Compromisso;
import com.example.buddycare.model.Pet;
import com.example.buddycare.model.Usuario;
import com.example.buddycare.utils.ImageUtils;
import com.example.buddycare.utils.NavigationUtils;
import com.example.buddycare.utils.SessionManager;

import java.util.List;

/**
 * Tela principal (Início) fiel ao protótipo do Figma.
 */
public class HomeActivity extends AppCompatActivity {

    private View cardAvatarHome;
    private ImageView imgAvatarHome;
    private TextView txtSaudacaoHome;
    private View btnHomeCriarAnuncio;
    private View btnHomeMeusAnuncios;
    private TextView txtHomeMeusAnuncios;
    private TextView btnHomeMeusPets;
    private LinearLayout containerPetsHome;
    private TextView btnHomeVerAgenda;
    private View cardProximoCompromisso;
    private TextView txtProximoCompromissoData;
    private TextView txtProximoCompromissoStatus;
    private TextView txtProximoCompromissoTitulo;
    private TextView txtProximoCompromissoDesc;

    private SessionManager sessionManager;
    private UsuarioDAO usuarioDAO;
    private PetDAO petDAO;
    private AnuncioDAO anuncioDAO;
    private CompromissoDAO compromissoDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        sessionManager = new SessionManager(this);
        if (!sessionManager.estaLogado()) {
            irParaLogin();
            return;
        }

        usuarioDAO = new UsuarioDAO(this);
        petDAO = new PetDAO(this);
        anuncioDAO = new AnuncioDAO(this);
        compromissoDAO = new CompromissoDAO(this);

        inicializarComponentes();
        configurarEventos();
        NavigationUtils.configurarBarraInferior(this, NavigationUtils.ABA_INICIO);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!sessionManager.estaLogado()) {
            irParaLogin();
            return;
        }
        carregarDados();
    }

    private void inicializarComponentes() {
        cardAvatarHome = findViewById(R.id.cardAvatarHome);
        imgAvatarHome = findViewById(R.id.imgAvatarHome);
        txtSaudacaoHome = findViewById(R.id.txtSaudacaoHome);
        btnHomeCriarAnuncio = findViewById(R.id.btnHomeCriarAnuncio);
        btnHomeMeusAnuncios = findViewById(R.id.btnHomeMeusAnuncios);
        txtHomeMeusAnuncios = findViewById(R.id.txtHomeMeusAnuncios);
        btnHomeMeusPets = findViewById(R.id.btnHomeMeusPets);
        containerPetsHome = findViewById(R.id.containerPetsHome);
        btnHomeVerAgenda = findViewById(R.id.btnHomeVerAgenda);
        cardProximoCompromisso = findViewById(R.id.cardProximoCompromisso);
        txtProximoCompromissoData = findViewById(R.id.txtProximoCompromissoData);
        txtProximoCompromissoStatus = findViewById(R.id.txtProximoCompromissoStatus);
        txtProximoCompromissoTitulo = findViewById(R.id.txtProximoCompromissoTitulo);
        txtProximoCompromissoDesc = findViewById(R.id.txtProximoCompromissoDesc);
    }

    private void configurarEventos() {
        cardAvatarHome.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class)));

        btnHomeCriarAnuncio.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, AdFormActivity.class)));

        btnHomeMeusAnuncios.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, MyAdsActivity.class)));

        btnHomeMeusPets.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, PetsActivity.class)));

        btnHomeVerAgenda.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, AgendaActivity.class)));

        cardProximoCompromisso.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, AgendaActivity.class)));
    }

    private void carregarDados() {
        int usuarioId = sessionManager.getUsuarioId();

        Usuario usuario = usuarioDAO.buscarPorId(usuarioId);
        if (usuario != null) {
            String nomeCompleto = usuario.getNome() != null ? usuario.getNome().trim() : "";
            String primeiroNome = nomeCompleto.contains(" ")
                    ? nomeCompleto.substring(0, nomeCompleto.indexOf(' '))
                    : nomeCompleto;
            if (primeiroNome.isEmpty()) {
                primeiroNome = "Tutor";
            }
            txtSaudacaoHome.setText("Olá, " + primeiroNome + "!");
            ImageUtils.carregarImagem(this, usuario.getFoto(), imgAvatarHome, R.drawable.foto_usuario1);
        }

        int totalAnuncios = anuncioDAO.contarPorUsuario(usuarioId);
        txtHomeMeusAnuncios.setText("Meus Anúncios (" + totalAnuncios + ")");

        carregarListaPetsHorizontal(usuarioId);
        carregarProximoCompromisso(usuarioId);
    }

    private void carregarListaPetsHorizontal(int usuarioId) {
        containerPetsHome.removeAllViews();
        List<Pet> pets = petDAO.listarPorUsuario(usuarioId);

        if (pets.isEmpty()) {
            TextView vazio = new TextView(this);
            vazio.setText("Nenhum pet cadastrado ainda. Toque em Meus Pets para adicionar.");
            vazio.setTextColor(getResources().getColor(R.color.text_secondary, getTheme()));
            vazio.setTextSize(13f);
            vazio.setPadding(8, 24, 8, 24);
            vazio.setOnClickListener(v ->
                    startActivity(new Intent(HomeActivity.this, PetsActivity.class)));
            containerPetsHome.addView(vazio);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Pet pet : pets) {
            View card = inflater.inflate(R.layout.item_home_pet_card, containerPetsHome, false);
            ImageView imgFoto = card.findViewById(R.id.imgHomePetFoto);
            TextView txtNome = card.findViewById(R.id.txtHomePetNome);
            TextView txtEspecie = card.findViewById(R.id.txtHomePetEspecie);
            TextView txtResumo = card.findViewById(R.id.txtHomePetResumo);

            txtNome.setText(pet.getNome());
            txtEspecie.setText(formatarSubtituloPet(pet));
            txtResumo.setText(pet.getIdade() + " • " + pet.getPorte());
            ImageUtils.carregarImagem(this, pet.getFoto(), imgFoto, R.drawable.foto_pet1);

            card.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, PetFormActivity.class);
                intent.putExtra("pet_id", pet.getId());
                startActivity(intent);
            });

            containerPetsHome.addView(card);
        }
    }

    private String formatarSubtituloPet(Pet pet) {
        String tipo = pet.getTipo();
        if ("Outro".equalsIgnoreCase(tipo)) {
            if (pet.getEspecie() != null && !pet.getEspecie().trim().isEmpty()) {
                return pet.getEspecie().trim();
            }
            return "Outro";
        }
        if (pet.getRaca() != null && !pet.getRaca().trim().isEmpty()) {
            return tipo + " • " + pet.getRaca().trim();
        }
        return tipo;
    }

    private void carregarProximoCompromisso(int usuarioId) {
        Compromisso proximo = compromissoDAO.buscarProximoCompromisso(usuarioId);
        if (proximo == null) {
            txtProximoCompromissoData.setText("Sem agendamentos");
            txtProximoCompromissoStatus.setVisibility(View.GONE);
            txtProximoCompromissoTitulo.setText("Nenhum cuidado agendado");
            txtProximoCompromissoDesc.setText("Toque em Ver Tudo para agendar passeio, cuidado ou creche pet.");
            return;
        }

        txtProximoCompromissoStatus.setVisibility(View.VISIBLE);
        txtProximoCompromissoStatus.setText(proximo.getCategoria());
        txtProximoCompromissoData.setText(proximo.getData() + " • " + proximo.getHorario());
        txtProximoCompromissoTitulo.setText(proximo.getTitulo());

        String desc = proximo.getDescricao() != null ? proximo.getDescricao().trim() : "";
        if (desc.isEmpty()) {
            desc = "Compromisso registrado na sua agenda BuddyCare.";
        }
        txtProximoCompromissoDesc.setText(desc);
    }

    private void irParaLogin() {
        Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
