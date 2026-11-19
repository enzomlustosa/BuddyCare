package com.example.buddycare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

import com.example.buddycare.R;
import com.example.buddycare.dao.AnuncioDAO;
import com.example.buddycare.model.Anuncio;
import com.example.buddycare.model.Pet;
import com.example.buddycare.utils.ImageUtils;

import java.util.List;

/**
 * Tela de visualização completa de um anúncio e ações de edição/exclusão.
 */
public class AdDetailsActivity extends AppCompatActivity {

    private ImageButton btnVoltarAdDetails;
    private ImageView imgAdDetailsFoto;
    private TextView txtAdDetailsServico;
    private TextView txtAdDetailsPreco;
    private TextView txtAdDetailsTitulo;
    private TextView txtAdDetailsLocal;
    private TextView txtAdDetailsDataHora;
    private TextView txtAdDetailsDescricao;
    private LinearLayout containerAdDetailsPets;
    private AppCompatButton btnEditarAdDetails;
    private AppCompatButton btnExcluirAdDetails;

    private AnuncioDAO anuncioDAO;
    private int anuncioId = -1;
    private Anuncio anuncioAtual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ad_details);

        anuncioDAO = new AnuncioDAO(this);
        anuncioId = getIntent().getIntExtra("anuncio_id", -1);

        inicializarComponentes();
        configurarEventos();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarDados();
    }

    private void inicializarComponentes() {
        btnVoltarAdDetails = findViewById(R.id.btnVoltarAdDetails);
        imgAdDetailsFoto = findViewById(R.id.imgAdDetailsFoto);
        txtAdDetailsServico = findViewById(R.id.txtAdDetailsServico);
        txtAdDetailsPreco = findViewById(R.id.txtAdDetailsPreco);
        txtAdDetailsTitulo = findViewById(R.id.txtAdDetailsTitulo);
        txtAdDetailsLocal = findViewById(R.id.txtAdDetailsLocal);
        txtAdDetailsDataHora = findViewById(R.id.txtAdDetailsDataHora);
        txtAdDetailsDescricao = findViewById(R.id.txtAdDetailsDescricao);
        containerAdDetailsPets = findViewById(R.id.containerAdDetailsPets);
        btnEditarAdDetails = findViewById(R.id.btnEditarAdDetails);
        btnExcluirAdDetails = findViewById(R.id.btnExcluirAdDetails);
    }

    private void configurarEventos() {
        btnVoltarAdDetails.setOnClickListener(v -> finish());

        btnEditarAdDetails.setOnClickListener(v -> {
            if (anuncioAtual == null) {
                return;
            }
            Intent intent = new Intent(AdDetailsActivity.this, AdFormActivity.class);
            intent.putExtra("anuncio_id", anuncioAtual.getId());
            startActivity(intent);
        });

        btnExcluirAdDetails.setOnClickListener(v -> confirmarExclusao());
    }

    private void carregarDados() {
        anuncioAtual = anuncioDAO.buscarPorId(anuncioId);
        if (anuncioAtual == null) {
            Toast.makeText(this, "Anúncio não encontrado.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ImageUtils.carregarImagem(this, anuncioAtual.getFoto(), imgAdDetailsFoto, R.drawable.foto_anuncio1);
        txtAdDetailsServico.setText(anuncioAtual.getTipoServico());
        txtAdDetailsTitulo.setText(anuncioAtual.getTitulo());
        txtAdDetailsLocal.setText(anuncioAtual.getCidade() + " - " + anuncioAtual.getBairro());
        txtAdDetailsDataHora.setText(anuncioAtual.getData() + " • " + anuncioAtual.getHorario());

        String desc = anuncioAtual.getDescricao() != null ? anuncioAtual.getDescricao().trim() : "";
        txtAdDetailsDescricao.setText(desc.isEmpty() ? "Nenhuma observação adicional informada." : desc);

        if ("FIXO".equalsIgnoreCase(anuncioAtual.getTipoPreco())) {
            txtAdDetailsPreco.setBackgroundResource(R.drawable.bg_badge_green);
            txtAdDetailsPreco.setTextColor(ContextCompat.getColor(this, R.color.green_fixed_text));
            String valor = anuncioAtual.getValor() != null ? anuncioAtual.getValor().trim() : "0,00";
            txtAdDetailsPreco.setText("R$ " + valor);
        } else {
            txtAdDetailsPreco.setBackgroundResource(R.drawable.bg_badge_teal);
            txtAdDetailsPreco.setTextColor(ContextCompat.getColor(this, R.color.teal_negotiable_text));
            String valorNota = anuncioAtual.getValor() != null ? anuncioAtual.getValor().trim() : "";
            txtAdDetailsPreco.setText(TextUtils.isEmpty(valorNota) ? "A combinar" : "A combinar • " + valorNota);
        }

        carregarPetsVinculados();
    }

    private void carregarPetsVinculados() {
        containerAdDetailsPets.removeAllViews();
        List<Pet> pets = anuncioDAO.listarPetsDoAnuncio(anuncioAtual.getId());

        if (pets.isEmpty()) {
            TextView vazio = new TextView(this);
            vazio.setText("Nenhum pet vinculado a este anúncio.");
            vazio.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            vazio.setTextSize(13f);
            containerAdDetailsPets.addView(vazio);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Pet pet : pets) {
            View card = inflater.inflate(R.layout.item_pet_card, containerAdDetailsPets, false);
            ImageView imgFoto = card.findViewById(R.id.imgPetCardFoto);
            TextView txtNome = card.findViewById(R.id.txtPetCardNome);
            TextView txtTipoEspecie = card.findViewById(R.id.txtPetCardTipoEspecie);
            TextView txtDetalhes = card.findViewById(R.id.txtPetCardDetalhes);
            ImageButton btnEditar = card.findViewById(R.id.btnPetCardEditar);
            ImageButton btnExcluir = card.findViewById(R.id.btnPetCardExcluir);

            btnEditar.setVisibility(View.GONE);
            btnExcluir.setVisibility(View.GONE);

            txtNome.setText(pet.getNome());
            String infoTipo = "Outro".equalsIgnoreCase(pet.getTipo()) ? pet.getEspecie() : pet.getTipo() + " • " + pet.getRaca();
            txtTipoEspecie.setText(infoTipo);
            txtDetalhes.setText(pet.getIdade() + " • " + pet.getSexo() + " • Porte " + pet.getPorte());
            ImageUtils.carregarImagem(this, pet.getFoto(), imgFoto, R.drawable.foto_pet1);

            containerAdDetailsPets.addView(card);
        }
    }

    private void confirmarExclusao() {
        if (anuncioAtual == null) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Excluir anúncio")
                .setMessage("Deseja excluir o anúncio \"" + anuncioAtual.getTitulo() + "\"?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    if (anuncioDAO.excluir(anuncioAtual.getId())) {
                        Toast.makeText(this, "Anúncio excluído com sucesso.", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Erro ao excluir anúncio.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
