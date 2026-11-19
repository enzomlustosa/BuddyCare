package com.example.buddycare.activities;

import android.content.Intent;
import android.os.Bundle;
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

import com.example.buddycare.R;
import com.example.buddycare.dao.PetDAO;
import com.example.buddycare.model.Pet;
import com.example.buddycare.utils.ImageUtils;
import com.example.buddycare.utils.NavigationUtils;
import com.example.buddycare.utils.SessionManager;

import java.util.List;

/**
 * Tela de listagem e gerenciamento dos pets do usuário.
 */
public class PetsActivity extends AppCompatActivity {

    private AppCompatButton btnAdicionarPet;
    private LinearLayout layoutSemPets;
    private LinearLayout containerPets;

    private SessionManager sessionManager;
    private PetDAO petDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pets);

        sessionManager = new SessionManager(this);
        petDAO = new PetDAO(this);

        inicializarComponentes();
        configurarEventos();
        NavigationUtils.configurarBarraInferior(this, NavigationUtils.ABA_PETS);
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarDados();
    }

    private void inicializarComponentes() {
        btnAdicionarPet = findViewById(R.id.btnAdicionarPet);
        layoutSemPets = findViewById(R.id.layoutSemPets);
        containerPets = findViewById(R.id.containerPets);
    }

    private void configurarEventos() {
        btnAdicionarPet.setOnClickListener(v ->
                startActivity(new Intent(PetsActivity.this, PetFormActivity.class)));
    }

    private void carregarDados() {
        containerPets.removeAllViews();
        List<Pet> pets = petDAO.listarPorUsuario(sessionManager.getUsuarioId());

        if (pets.isEmpty()) {
            layoutSemPets.setVisibility(View.VISIBLE);
            return;
        }
        layoutSemPets.setVisibility(View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Pet pet : pets) {
            View card = inflater.inflate(R.layout.item_pet_card, containerPets, false);

            ImageView imgFoto = card.findViewById(R.id.imgPetCardFoto);
            TextView txtNome = card.findViewById(R.id.txtPetCardNome);
            TextView txtTipoEspecie = card.findViewById(R.id.txtPetCardTipoEspecie);
            TextView txtDetalhes = card.findViewById(R.id.txtPetCardDetalhes);
            ImageButton btnEditar = card.findViewById(R.id.btnPetCardEditar);
            ImageButton btnExcluir = card.findViewById(R.id.btnPetCardExcluir);

            txtNome.setText(pet.getNome());
            txtTipoEspecie.setText(formatarTipoEspecie(pet));
            txtDetalhes.setText(pet.getIdade() + " • " + pet.getSexo() + " • Porte " + pet.getPorte());
            ImageUtils.carregarImagem(this, pet.getFoto(), imgFoto, R.drawable.foto_pet1);

            View.OnClickListener abrirEdicao = v -> {
                Intent intent = new Intent(PetsActivity.this, PetFormActivity.class);
                intent.putExtra("pet_id", pet.getId());
                startActivity(intent);
            };

            card.setOnClickListener(abrirEdicao);
            btnEditar.setOnClickListener(abrirEdicao);
            btnExcluir.setOnClickListener(v -> confirmarExclusaoPet(pet));

            containerPets.addView(card);
        }
    }

    private String formatarTipoEspecie(Pet pet) {
        String tipo = pet.getTipo();
        if ("Outro".equalsIgnoreCase(tipo)) {
            String especie = pet.getEspecie() != null ? pet.getEspecie().trim() : "Outro";
            String detalhe = pet.getRaca() != null ? pet.getRaca().trim() : "";
            return detalhe.isEmpty() ? especie : especie + " (" + detalhe + ")";
        }
        String raca = pet.getRaca() != null ? pet.getRaca().trim() : "";
        return raca.isEmpty() ? tipo : tipo + " • " + raca;
    }

    private void confirmarExclusaoPet(Pet pet) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir pet")
                .setMessage("Deseja realmente excluir " + pet.getNome() + "? Os vínculos dele com anúncios também serão removidos.")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    if (petDAO.excluir(pet.getId())) {
                        Toast.makeText(this, "Pet excluído com sucesso.", Toast.LENGTH_SHORT).show();
                        carregarDados();
                    } else {
                        Toast.makeText(this, "Erro ao excluir pet.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
