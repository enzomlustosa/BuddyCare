package com.example.buddycare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

import com.example.buddycare.R;
import com.example.buddycare.dao.AnuncioDAO;
import com.example.buddycare.model.Anuncio;
import com.example.buddycare.model.Pet;
import com.example.buddycare.utils.ImageUtils;
import com.example.buddycare.utils.SessionManager;

import java.util.List;

/**
 * Tela que lista todos os anúncios criados pelo usuário logado.
 */
public class MyAdsActivity extends AppCompatActivity {

    private ImageButton btnVoltarMeusAnuncios;
    private AppCompatButton btnNovoAnuncioLista;
    private LinearLayout layoutSemAnuncios;
    private LinearLayout containerAnuncios;

    private SessionManager sessionManager;
    private AnuncioDAO anuncioDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_ads);

        sessionManager = new SessionManager(this);
        anuncioDAO = new AnuncioDAO(this);

        inicializarComponentes();
        configurarEventos();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarDados();
    }

    private void inicializarComponentes() {
        btnVoltarMeusAnuncios = findViewById(R.id.btnVoltarMeusAnuncios);
        btnNovoAnuncioLista = findViewById(R.id.btnNovoAnuncioLista);
        layoutSemAnuncios = findViewById(R.id.layoutSemAnuncios);
        containerAnuncios = findViewById(R.id.containerAnuncios);
    }

    private void configurarEventos() {
        btnVoltarMeusAnuncios.setOnClickListener(v -> finish());
        btnNovoAnuncioLista.setOnClickListener(v ->
                startActivity(new Intent(MyAdsActivity.this, AdFormActivity.class)));
    }

    private void carregarDados() {
        containerAnuncios.removeAllViews();
        List<Anuncio> anuncios = anuncioDAO.listarPorUsuario(sessionManager.getUsuarioId());

        if (anuncios.isEmpty()) {
            layoutSemAnuncios.setVisibility(View.VISIBLE);
            return;
        }
        layoutSemAnuncios.setVisibility(View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Anuncio anuncio : anuncios) {
            View card = inflater.inflate(R.layout.item_anuncio_card, containerAnuncios, false);

            ImageView imgFoto = card.findViewById(R.id.imgAnuncioCardFoto);
            TextView txtServico = card.findViewById(R.id.txtAnuncioCardServico);
            TextView txtPreco = card.findViewById(R.id.txtAnuncioCardPreco);
            TextView txtTitulo = card.findViewById(R.id.txtAnuncioCardTitulo);
            TextView txtPets = card.findViewById(R.id.txtAnuncioCardPets);
            TextView txtLocalData = card.findViewById(R.id.txtAnuncioCardLocalData);

            ImageUtils.carregarImagem(this, anuncio.getFoto(), imgFoto, R.drawable.foto_anuncio1);
            txtServico.setText(anuncio.getTipoServico());
            txtTitulo.setText(anuncio.getTitulo());

            if ("FIXO".equalsIgnoreCase(anuncio.getTipoPreco())) {
                txtPreco.setBackgroundResource(R.drawable.bg_badge_green);
                txtPreco.setTextColor(ContextCompat.getColor(this, R.color.green_fixed_text));
                String valor = anuncio.getValor() != null ? anuncio.getValor().trim() : "0,00";
                txtPreco.setText("R$ " + valor);
            } else {
                txtPreco.setBackgroundResource(R.drawable.bg_badge_teal);
                txtPreco.setTextColor(ContextCompat.getColor(this, R.color.teal_negotiable_text));
                txtPreco.setText("A combinar");
            }

            List<Pet> petsVinculados = anuncioDAO.listarPetsDoAnuncio(anuncio.getId());
            txtPets.setText(formatarNomesPets(petsVinculados));
            txtLocalData.setText(anuncio.getCidade() + " - " + anuncio.getBairro()
                    + " • " + anuncio.getData() + " (" + anuncio.getHorario() + ")");

            card.setOnClickListener(v -> {
                Intent intent = new Intent(MyAdsActivity.this, AdDetailsActivity.class);
                intent.putExtra("anuncio_id", anuncio.getId());
                startActivity(intent);
            });

            containerAnuncios.addView(card);
        }
    }

    private String formatarNomesPets(List<Pet> pets) {
        if (pets == null || pets.isEmpty()) {
            return "Pets: Nenhum pet vinculado";
        }
        StringBuilder sb = new StringBuilder("Pets: ");
        for (int i = 0; i < pets.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(pets.get(i).getNome());
        }
        return sb.toString();
    }
}
