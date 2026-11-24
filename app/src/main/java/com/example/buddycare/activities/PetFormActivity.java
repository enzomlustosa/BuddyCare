package com.example.buddycare.activities;

import android.app.DatePickerDialog;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.buddycare.R;
import com.example.buddycare.dao.PetDAO;
import com.example.buddycare.model.Pet;
import com.example.buddycare.utils.ImageUtils;
import com.example.buddycare.utils.PasswordUtils;
import com.example.buddycare.utils.SessionManager;

import java.io.File;
import java.util.Calendar;
import java.util.Locale;

/**
 * Formulário de cadastro e edição de Pet, fiel ao protótipo do Figma.
 */
public class PetFormActivity extends AppCompatActivity {

    private static final String[] ESPECIES_OUTRO = {
            "Coelho", "Pássaro", "Tartaruga", "Peixe", "Hamster",
            "Porquinho-da-índia", "Furão", "Outros"
    };

    private ImageButton btnVoltarPetForm;
    private TextView txtTituloPetForm;
    private FrameLayout frameFotoPet;
    private ImageView imgFotoPetForm;
    private EditText edtNomePet;

    private TextView btnTipoCachorro;
    private TextView btnTipoGato;
    private TextView btnTipoOutro;

    private LinearLayout layoutRacaPet;
    private EditText edtRacaPet;
    private LinearLayout layoutEspecieOutro;
    private Spinner spnEspecieOutro;
    private EditText edtDetalheEspecieOutro;

    private LinearLayout btnSelecionarDataNascimento;
    private TextView txtDataNascimentoPet;
    private TextView txtIdadeCalculadaPet;

    private TextView btnSexoMasculino;
    private TextView btnSexoFeminino;

    private TextView btnPortePequeno;
    private TextView btnPorteMedio;
    private TextView btnPorteGrande;

    private AppCompatButton btnSalvarPet;
    private AppCompatButton btnExcluirPetForm;

    private SessionManager sessionManager;
    private PetDAO petDAO;

    private int petIdEdicao = -1;
    private Pet petEdicao;

    private String tipoSelecionado = "Cachorro";
    private String sexoSelecionado = "Masculino";
    private String porteSelecionado = "Pequeno";
    private String dataNascimentoSelecionada = "";
    private String idadeCalculada = "";
    private String caminhoFotoAtual = "";

    private File arquivoCameraTemp;

    private ActivityResultLauncher<Uri> cameraLauncher;
    private ActivityResultLauncher<String> galeriaLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_form);

        sessionManager = new SessionManager(this);
        petDAO = new PetDAO(this);
        petIdEdicao = getIntent().getIntExtra("pet_id", -1);

        registrarLaunchersMidia();
        inicializarComponentes();
        configurarSpinnerEspecies();
        configurarEventos();

        if (petIdEdicao != -1) {
            carregarPetParaEdicao();
        } else {
            atualizarSelecaoTipo("Cachorro");
            atualizarSelecaoSexo("Masculino");
            atualizarSelecaoPorte("Pequeno");
        }
    }

    private void registrarLaunchersMidia() {
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                sucesso -> {
                    if (sucesso && arquivoCameraTemp != null && arquivoCameraTemp.exists()) {
                        caminhoFotoAtual = arquivoCameraTemp.getAbsolutePath();
                        exibirFotoPet(caminhoFotoAtual);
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
                            exibirFotoPet(caminhoFotoAtual);
                        } else {
                            Toast.makeText(this, "Não foi possível carregar a imagem selecionada.", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }

    private void inicializarComponentes() {
        btnVoltarPetForm = findViewById(R.id.btnVoltarPetForm);
        txtTituloPetForm = findViewById(R.id.txtTituloPetForm);
        frameFotoPet = findViewById(R.id.frameFotoPet);
        imgFotoPetForm = findViewById(R.id.imgFotoPetForm);
        edtNomePet = findViewById(R.id.edtNomePet);

        btnTipoCachorro = findViewById(R.id.btnTipoCachorro);
        btnTipoGato = findViewById(R.id.btnTipoGato);
        btnTipoOutro = findViewById(R.id.btnTipoOutro);

        layoutRacaPet = findViewById(R.id.layoutRacaPet);
        edtRacaPet = findViewById(R.id.edtRacaPet);
        layoutEspecieOutro = findViewById(R.id.layoutEspecieOutro);
        spnEspecieOutro = findViewById(R.id.spnEspecieOutro);
        edtDetalheEspecieOutro = findViewById(R.id.edtDetalheEspecieOutro);

        btnSelecionarDataNascimento = findViewById(R.id.btnSelecionarDataNascimento);
        txtDataNascimentoPet = findViewById(R.id.txtDataNascimentoPet);
        txtIdadeCalculadaPet = findViewById(R.id.txtIdadeCalculadaPet);

        btnSexoMasculino = findViewById(R.id.btnSexoMasculino);
        btnSexoFeminino = findViewById(R.id.btnSexoFeminino);

        btnPortePequeno = findViewById(R.id.btnPortePequeno);
        btnPorteMedio = findViewById(R.id.btnPorteMedio);
        btnPorteGrande = findViewById(R.id.btnPorteGrande);

        btnSalvarPet = findViewById(R.id.btnSalvarPet);
        btnExcluirPetForm = findViewById(R.id.btnExcluirPetForm);
    }

    private void configurarSpinnerEspecies() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                ESPECIES_OUTRO
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnEspecieOutro.setAdapter(adapter);
    }

    private void configurarEventos() {
        btnVoltarPetForm.setOnClickListener(v -> finish());

        frameFotoPet.setOnClickListener(v ->
                ImageUtils.mostrarDialogoEscolhaFoto(this, this::abrirCamera, this::abrirGaleria));

        btnTipoCachorro.setOnClickListener(v -> atualizarSelecaoTipo("Cachorro"));
        btnTipoGato.setOnClickListener(v -> atualizarSelecaoTipo("Gato"));
        btnTipoOutro.setOnClickListener(v -> atualizarSelecaoTipo("Outro"));

        btnSelecionarDataNascimento.setOnClickListener(v -> abrirCalendarioNascimento());

        btnSexoMasculino.setOnClickListener(v -> atualizarSelecaoSexo("Masculino"));
        btnSexoFeminino.setOnClickListener(v -> atualizarSelecaoSexo("Feminino"));

        btnPortePequeno.setOnClickListener(v -> atualizarSelecaoPorte("Pequeno"));
        btnPorteMedio.setOnClickListener(v -> atualizarSelecaoPorte("Médio"));
        btnPorteGrande.setOnClickListener(v -> atualizarSelecaoPorte("Grande"));

        btnSalvarPet.setOnClickListener(v -> salvarPet());
        btnExcluirPetForm.setOnClickListener(v -> confirmarExclusao());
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

    private void exibirFotoPet(String caminho) {
        imgFotoPetForm.setPadding(0, 0, 0, 0);
        ImageViewCompat.setImageTintList(imgFotoPetForm, null);
        imgFotoPetForm.setColorFilter(null);
        imgFotoPetForm.setScaleType(ImageView.ScaleType.CENTER_CROP);
        ImageUtils.carregarImagem(this, caminho, imgFotoPetForm, R.drawable.foto_pet1);
    }

    private void abrirCalendarioNascimento() {
        Calendar cal = Calendar.getInstance();
        if (!TextUtils.isEmpty(dataNascimentoSelecionada)) {
            String[] partes = dataNascimentoSelecionada.split("/");
            if (partes.length == 3) {
                try {
                    int dia = Integer.parseInt(partes[0]);
                    int mes = Integer.parseInt(partes[1]) - 1;
                    int ano = Integer.parseInt(partes[2]);
                    cal.set(ano, mes, dia);
                } catch (NumberFormatException ignored) {
                }
            }
        }

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    dataNascimentoSelecionada = String.format(
                            Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, month + 1, year);
                    idadeCalculada = PasswordUtils.calcularIdade(dataNascimentoSelecionada);
                    txtDataNascimentoPet.setText(dataNascimentoSelecionada);
                    txtIdadeCalculadaPet.setText(idadeCalculada);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void atualizarSelecaoTipo(String tipo) {
        tipoSelecionado = tipo;
        aplicarEstiloBotaoSeletor(btnTipoCachorro, "Cachorro".equals(tipo));
        aplicarEstiloBotaoSeletor(btnTipoGato, "Gato".equals(tipo));
        aplicarEstiloBotaoSeletor(btnTipoOutro, "Outro".equals(tipo));

        if ("Outro".equals(tipo)) {
            layoutRacaPet.setVisibility(View.GONE);
            layoutEspecieOutro.setVisibility(View.VISIBLE);
        } else {
            layoutRacaPet.setVisibility(View.VISIBLE);
            layoutEspecieOutro.setVisibility(View.GONE);
        }
    }

    private void atualizarSelecaoSexo(String sexo) {
        sexoSelecionado = sexo;
        aplicarEstiloBotaoSeletor(btnSexoMasculino, "Masculino".equals(sexo));
        aplicarEstiloBotaoSeletor(btnSexoFeminino, "Feminino".equals(sexo));
    }

    private void atualizarSelecaoPorte(String porte) {
        porteSelecionado = porte;
        aplicarEstiloBotaoSeletor(btnPortePequeno, "Pequeno".equals(porte));
        aplicarEstiloBotaoSeletor(btnPorteMedio, "Médio".equals(porte));
        aplicarEstiloBotaoSeletor(btnPorteGrande, "Grande".equals(porte));
    }

    private void aplicarEstiloBotaoSeletor(TextView botao, boolean ativo) {
        botao.setBackgroundResource(ativo ? R.drawable.bg_selector_active : R.drawable.bg_selector_inactive);
        botao.setTextColor(ContextCompat.getColor(
                this, ativo ? R.color.hot_pink : R.color.text_secondary));
    }

    private void carregarPetParaEdicao() {
        petEdicao = petDAO.buscarPorId(petIdEdicao);
        if (petEdicao == null) {
            Toast.makeText(this, "Pet não encontrado.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtTituloPetForm.setText("Editar pet");
        btnSalvarPet.setText("Atualizar Pet");
        btnExcluirPetForm.setVisibility(View.VISIBLE);

        edtNomePet.setText(petEdicao.getNome());
        atualizarSelecaoTipo(petEdicao.getTipo());

        if ("Outro".equalsIgnoreCase(petEdicao.getTipo())) {
            String especieSalva = petEdicao.getEspecie();
            for (int i = 0; i < ESPECIES_OUTRO.length; i++) {
                if (ESPECIES_OUTRO[i].equalsIgnoreCase(especieSalva)) {
                    spnEspecieOutro.setSelection(i);
                    break;
                }
            }
            edtDetalheEspecieOutro.setText(petEdicao.getRaca());
        } else {
            edtRacaPet.setText(petEdicao.getRaca());
        }

        dataNascimentoSelecionada = petEdicao.getDataNascimento() != null ? petEdicao.getDataNascimento() : "";
        txtDataNascimentoPet.setText(dataNascimentoSelecionada);
        idadeCalculada = !TextUtils.isEmpty(dataNascimentoSelecionada)
                ? PasswordUtils.calcularIdade(dataNascimentoSelecionada)
                : petEdicao.getIdade();
        txtIdadeCalculadaPet.setText(TextUtils.isEmpty(idadeCalculada) ? "Automática" : idadeCalculada);

        atualizarSelecaoSexo(petEdicao.getSexo());
        atualizarSelecaoPorte(petEdicao.getPorte());

        caminhoFotoAtual = petEdicao.getFoto() != null ? petEdicao.getFoto() : "";
        if (!TextUtils.isEmpty(caminhoFotoAtual)) {
            exibirFotoPet(caminhoFotoAtual);
        }
    }

    private void salvarPet() {
        String nome = edtNomePet.getText().toString().trim();
        if (TextUtils.isEmpty(nome)) {
            edtNomePet.setError("Informe o nome do pet");
            edtNomePet.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(dataNascimentoSelecionada)) {
            Toast.makeText(this, "Selecione a data de nascimento no calendário.", Toast.LENGTH_SHORT).show();
            return;
        }

        String especie;
        String raca;
        if ("Outro".equals(tipoSelecionado)) {
            especie = spnEspecieOutro.getSelectedItem().toString();
            raca = edtDetalheEspecieOutro.getText().toString().trim();
        } else {
            especie = tipoSelecionado;
            raca = edtRacaPet.getText().toString().trim();
            if (TextUtils.isEmpty(raca)) {
                edtRacaPet.setError("Informe a raça do pet");
                edtRacaPet.requestFocus();
                return;
            }
        }

        if (TextUtils.isEmpty(caminhoFotoAtual)) {
            caminhoFotoAtual = "Gato".equals(tipoSelecionado) ? "foto_pet2"
                    : ("Outro".equals(tipoSelecionado) ? "foto_pet3" : "foto_pet1");
        }

        idadeCalculada = PasswordUtils.calcularIdade(dataNascimentoSelecionada);

        Pet pet = petEdicao != null ? petEdicao : new Pet();
        pet.setUsuarioId(sessionManager.getUsuarioId());
        pet.setNome(nome);
        pet.setTipo(tipoSelecionado);
        pet.setEspecie(especie);
        pet.setRaca(raca);
        pet.setDataNascimento(dataNascimentoSelecionada);
        pet.setIdade(idadeCalculada);
        pet.setSexo(sexoSelecionado);
        pet.setPorte(porteSelecionado);
        pet.setFoto(caminhoFotoAtual);

        boolean sucesso = (petIdEdicao == -1) ? petDAO.inserir(pet) : petDAO.atualizar(pet);
        if (sucesso) {
            Toast.makeText(this,
                    petIdEdicao == -1 ? "Pet cadastrado com sucesso!" : "Pet atualizado com sucesso!",
                    Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Erro ao salvar dados do pet.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmarExclusao() {
        if (petEdicao == null) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Excluir pet")
                .setMessage("Deseja excluir " + petEdicao.getNome() + "?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    if (petDAO.excluir(petEdicao.getId())) {
                        Toast.makeText(this, "Pet excluído.", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Erro ao excluir pet.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
