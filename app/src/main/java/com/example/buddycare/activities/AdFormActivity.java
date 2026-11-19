package com.example.buddycare.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

import com.example.buddycare.R;
import com.example.buddycare.dao.AnuncioDAO;
import com.example.buddycare.dao.PetDAO;
import com.example.buddycare.model.Anuncio;
import com.example.buddycare.model.Pet;
import com.example.buddycare.utils.ImageUtils;
import com.example.buddycare.utils.LocationUtils;
import com.example.buddycare.utils.SessionManager;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Formulário para criar ou editar um anúncio de cuidado pet.
 */
public class AdFormActivity extends AppCompatActivity {

    private ImageButton btnVoltarAdForm;
    private TextView txtTituloAdForm;

    private LinearLayout btnServicoPasseio;
    private ImageView imgServicoPasseio;
    private TextView txtServicoPasseio;

    private LinearLayout btnServicoHospedagem;
    private ImageView imgServicoHospedagem;
    private TextView txtServicoHospedagem;

    private LinearLayout btnServicoCreche;
    private ImageView imgServicoCreche;
    private TextView txtServicoCreche;

    private LinearLayout containerPetsSelecaoAnuncio;
    private TextView btnUsarGpsAnuncio;
    private EditText edtTituloAnuncio;
    private EditText edtCidadeAnuncio;
    private EditText edtBairroAnuncio;

    private LinearLayout btnSelecionarDataAnuncio;
    private TextView txtDataAnuncioForm;
    private LinearLayout btnSelecionarHorarioAnuncio;
    private TextView txtHorarioAnuncioForm;

    private TextView btnTipoPrecoFixo;
    private TextView btnTipoPrecoCombinar;
    private LinearLayout layoutValorAnuncioForm;
    private EditText edtValorAnuncioForm;

    private TextView txtContadorNotasAnuncio;
    private EditText edtDescricaoAnuncio;

    private FrameLayout frameFotoAnuncio;
    private ImageView imgFotoAnuncioPreview;
    private LinearLayout layoutPlaceholderFotoAnuncio;
    private AppCompatButton btnPublicarAnuncio;

    private SessionManager sessionManager;
    private AnuncioDAO anuncioDAO;
    private PetDAO petDAO;

    private int anuncioIdEdicao = -1;
    private Anuncio anuncioEdicao;

    private String servicoSelecionado = "Passeio";
    private String tipoPrecoSelecionado = "FIXO";
    private String dataSelecionada = "";
    private String horarioSelecionado = "";
    private String caminhoFotoAtual = "";

    private final Set<Integer> petsSelecionadosIds = new HashSet<>();
    private List<Pet> listaPetsUsuario = new ArrayList<>();

    private File arquivoCameraTemp;
    private ActivityResultLauncher<Uri> cameraLauncher;
    private ActivityResultLauncher<String> galeriaLauncher;
    private ActivityResultLauncher<String[]> permissaoGpsLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ad_form);

        sessionManager = new SessionManager(this);
        anuncioDAO = new AnuncioDAO(this);
        petDAO = new PetDAO(this);
        anuncioIdEdicao = getIntent().getIntExtra("anuncio_id", -1);

        registrarLaunchersMidia();
        inicializarComponentes();
        configurarEventos();

        if (anuncioIdEdicao != -1) {
            carregarAnuncioParaEdicao();
        } else {
            atualizarSelecaoServico("Passeio");
            atualizarSelecaoTipoPreco("FIXO");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarPetsSelecao();
    }

    private void registrarLaunchersMidia() {
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                sucesso -> {
                    if (sucesso && arquivoCameraTemp != null && arquivoCameraTemp.exists()) {
                        caminhoFotoAtual = arquivoCameraTemp.getAbsolutePath();
                        exibirPreviewFoto(caminhoFotoAtual);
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
                            exibirPreviewFoto(caminhoFotoAtual);
                        } else {
                            Toast.makeText(this, "Não foi possível carregar a foto escolhida.", Toast.LENGTH_SHORT).show();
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
        btnVoltarAdForm = findViewById(R.id.btnVoltarAdForm);
        txtTituloAdForm = findViewById(R.id.txtTituloAdForm);

        btnServicoPasseio = findViewById(R.id.btnServicoPasseio);
        imgServicoPasseio = findViewById(R.id.imgServicoPasseio);
        txtServicoPasseio = findViewById(R.id.txtServicoPasseio);

        btnServicoHospedagem = findViewById(R.id.btnServicoHospedagem);
        imgServicoHospedagem = findViewById(R.id.imgServicoHospedagem);
        txtServicoHospedagem = findViewById(R.id.txtServicoHospedagem);

        btnServicoCreche = findViewById(R.id.btnServicoCreche);
        imgServicoCreche = findViewById(R.id.imgServicoCreche);
        txtServicoCreche = findViewById(R.id.txtServicoCreche);

        containerPetsSelecaoAnuncio = findViewById(R.id.containerPetsSelecaoAnuncio);
        btnUsarGpsAnuncio = findViewById(R.id.btnUsarGpsAnuncio);
        edtTituloAnuncio = findViewById(R.id.edtTituloAnuncio);
        edtCidadeAnuncio = findViewById(R.id.edtCidadeAnuncio);
        edtBairroAnuncio = findViewById(R.id.edtBairroAnuncio);

        btnSelecionarDataAnuncio = findViewById(R.id.btnSelecionarDataAnuncio);
        txtDataAnuncioForm = findViewById(R.id.txtDataAnuncioForm);
        btnSelecionarHorarioAnuncio = findViewById(R.id.btnSelecionarHorarioAnuncio);
        txtHorarioAnuncioForm = findViewById(R.id.txtHorarioAnuncioForm);

        btnTipoPrecoFixo = findViewById(R.id.btnTipoPrecoFixo);
        btnTipoPrecoCombinar = findViewById(R.id.btnTipoPrecoCombinar);
        layoutValorAnuncioForm = findViewById(R.id.layoutValorAnuncioForm);
        edtValorAnuncioForm = findViewById(R.id.edtValorAnuncioForm);

        txtContadorNotasAnuncio = findViewById(R.id.txtContadorNotasAnuncio);
        edtDescricaoAnuncio = findViewById(R.id.edtDescricaoAnuncio);

        frameFotoAnuncio = findViewById(R.id.frameFotoAnuncio);
        imgFotoAnuncioPreview = findViewById(R.id.imgFotoAnuncioPreview);
        layoutPlaceholderFotoAnuncio = findViewById(R.id.layoutPlaceholderFotoAnuncio);
        btnPublicarAnuncio = findViewById(R.id.btnPublicarAnuncio);
    }

    private void configurarEventos() {
        btnVoltarAdForm.setOnClickListener(v -> finish());

        btnServicoPasseio.setOnClickListener(v -> atualizarSelecaoServico("Passeio"));
        btnServicoHospedagem.setOnClickListener(v -> atualizarSelecaoServico("Cuidado"));
        btnServicoCreche.setOnClickListener(v -> atualizarSelecaoServico("Creche Pet"));

        btnUsarGpsAnuncio.setOnClickListener(v -> solicitarOuObterGps());
        btnSelecionarDataAnuncio.setOnClickListener(v -> abrirDatePicker());
        btnSelecionarHorarioAnuncio.setOnClickListener(v -> abrirTimePicker());

        btnTipoPrecoFixo.setOnClickListener(v -> atualizarSelecaoTipoPreco("FIXO"));
        btnTipoPrecoCombinar.setOnClickListener(v -> atualizarSelecaoTipoPreco("A_COMBINAR"));

        edtDescricaoAnuncio.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                txtContadorNotasAnuncio.setText(s.length() + "/500");
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        frameFotoAnuncio.setOnClickListener(v ->
                ImageUtils.mostrarDialogoEscolhaFoto(this, this::abrirCamera, this::abrirGaleria));

        btnPublicarAnuncio.setOnClickListener(v -> salvarAnuncio());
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
                edtCidadeAnuncio.setText(cidade);
                if (!TextUtils.isEmpty(bairro)) {
                    edtBairroAnuncio.setText(bairro);
                }
                Toast.makeText(AdFormActivity.this, "Cidade preenchida pelo GPS!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onErro(String mensagem) {
                Toast.makeText(AdFormActivity.this, mensagem, Toast.LENGTH_SHORT).show();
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

    private void exibirPreviewFoto(String caminho) {
        if (TextUtils.isEmpty(caminho)) {
            imgFotoAnuncioPreview.setVisibility(View.GONE);
            layoutPlaceholderFotoAnuncio.setVisibility(View.VISIBLE);
            return;
        }
        imgFotoAnuncioPreview.setVisibility(View.VISIBLE);
        layoutPlaceholderFotoAnuncio.setVisibility(View.GONE);
        ImageUtils.carregarImagem(this, caminho, imgFotoAnuncioPreview, R.drawable.foto_anuncio1);
    }

    private void carregarPetsSelecao() {
        containerPetsSelecaoAnuncio.removeAllViews();
        listaPetsUsuario = petDAO.listarPorUsuario(sessionManager.getUsuarioId());

        if (listaPetsUsuario.isEmpty()) {
            TextView aviso = new TextView(this);
            aviso.setText("Nenhum pet cadastrado. Toque aqui para cadastrar um pet.");
            aviso.setTextColor(ContextCompat.getColor(this, R.color.hot_pink));
            aviso.setTextSize(13f);
            aviso.setPadding(12, 16, 12, 16);
            aviso.setOnClickListener(v ->
                    startActivity(new Intent(AdFormActivity.this, PetFormActivity.class)));
            containerPetsSelecaoAnuncio.addView(aviso);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Pet pet : listaPetsUsuario) {
            View item = inflater.inflate(R.layout.item_ad_pet_select, containerPetsSelecaoAnuncio, false);
            LinearLayout card = item.findViewById(R.id.cardPetSelectAnuncio);
            ImageView imgFoto = item.findViewById(R.id.imgPetSelectFoto);
            ImageView imgCheck = item.findViewById(R.id.imgPetSelectCheck);
            TextView txtNome = item.findViewById(R.id.txtPetSelectNome);
            TextView txtTipo = item.findViewById(R.id.txtPetSelectTipo);

            txtNome.setText(pet.getNome());
            txtTipo.setText("Outro".equalsIgnoreCase(pet.getTipo()) ? pet.getEspecie() : pet.getTipo());
            ImageUtils.carregarImagem(this, pet.getFoto(), imgFoto, R.drawable.foto_pet1);

            boolean selecionado = petsSelecionadosIds.contains(pet.getId());
            atualizarVisualPetSelect(card, imgCheck, selecionado);

            card.setOnClickListener(v -> {
                if (petsSelecionadosIds.contains(pet.getId())) {
                    petsSelecionadosIds.remove(pet.getId());
                    atualizarVisualPetSelect(card, imgCheck, false);
                } else {
                    petsSelecionadosIds.add(pet.getId());
                    atualizarVisualPetSelect(card, imgCheck, true);
                }
            });

            containerPetsSelecaoAnuncio.addView(item);
        }
    }

    private void atualizarVisualPetSelect(LinearLayout card, ImageView imgCheck, boolean ativo) {
        card.setBackgroundResource(ativo ? R.drawable.bg_selector_active : R.drawable.bg_selector_inactive);
        imgCheck.setVisibility(ativo ? View.VISIBLE : View.GONE);
    }

    private void atualizarSelecaoServico(String servico) {
        if ("Hospedagem".equalsIgnoreCase(servico)) {
            servico = "Cuidado";
        }
        servicoSelecionado = servico;
        aplicarEstiloServico(btnServicoPasseio, imgServicoPasseio, txtServicoPasseio, "Passeio".equals(servico));
        aplicarEstiloServico(btnServicoHospedagem, imgServicoHospedagem, txtServicoHospedagem, "Cuidado".equals(servico));
        aplicarEstiloServico(btnServicoCreche, imgServicoCreche, txtServicoCreche, "Creche Pet".equals(servico));
    }

    private void aplicarEstiloServico(LinearLayout card, ImageView icone, TextView texto, boolean ativo) {
        int cor = ContextCompat.getColor(this, ativo ? R.color.hot_pink : R.color.text_secondary);
        card.setBackgroundResource(ativo ? R.drawable.bg_service_active : R.drawable.bg_service_inactive);
        icone.setColorFilter(cor);
        texto.setTextColor(cor);
    }

    private void atualizarSelecaoTipoPreco(String tipoPreco) {
        tipoPrecoSelecionado = tipoPreco;
        boolean fixo = "FIXO".equals(tipoPreco);

        btnTipoPrecoFixo.setBackgroundResource(fixo ? R.drawable.bg_selector_active : R.drawable.bg_selector_inactive);
        btnTipoPrecoFixo.setTextColor(ContextCompat.getColor(this, fixo ? R.color.hot_pink : R.color.text_secondary));

        btnTipoPrecoCombinar.setBackgroundResource(!fixo ? R.drawable.bg_selector_active : R.drawable.bg_selector_inactive);
        btnTipoPrecoCombinar.setTextColor(ContextCompat.getColor(this, !fixo ? R.color.hot_pink : R.color.text_secondary));

        layoutValorAnuncioForm.setVisibility(fixo ? View.VISIBLE : View.GONE);
    }

    private void abrirDatePicker() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    dataSelecionada = String.format(
                            Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, month + 1, year);
                    txtDataAnuncioForm.setText(dataSelecionada);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000L);
        dialog.show();
    }

    private void abrirTimePicker() {
        Calendar cal = Calendar.getInstance();
        new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    horarioSelecionado = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                    txtHorarioAnuncioForm.setText(horarioSelecionado);
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                true
        ).show();
    }

    private void carregarAnuncioParaEdicao() {
        anuncioEdicao = anuncioDAO.buscarPorId(anuncioIdEdicao);
        if (anuncioEdicao == null) {
            Toast.makeText(this, "Anúncio não encontrado.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtTituloAdForm.setText(R.string.editar_anuncio_titulo);
        btnPublicarAnuncio.setText("Salvar alterações");

        atualizarSelecaoServico(anuncioEdicao.getTipoServico());
        edtTituloAnuncio.setText(anuncioEdicao.getTitulo());
        edtCidadeAnuncio.setText(anuncioEdicao.getCidade());
        edtBairroAnuncio.setText(anuncioEdicao.getBairro());

        dataSelecionada = anuncioEdicao.getData() != null ? anuncioEdicao.getData() : "";
        horarioSelecionado = anuncioEdicao.getHorario() != null ? anuncioEdicao.getHorario() : "";
        txtDataAnuncioForm.setText(dataSelecionada);
        txtHorarioAnuncioForm.setText(horarioSelecionado);

        atualizarSelecaoTipoPreco(anuncioEdicao.getTipoPreco());
        if ("FIXO".equalsIgnoreCase(anuncioEdicao.getTipoPreco())) {
            edtValorAnuncioForm.setText(anuncioEdicao.getValor());
        }

        edtDescricaoAnuncio.setText(anuncioEdicao.getDescricao());

        caminhoFotoAtual = anuncioEdicao.getFoto() != null ? anuncioEdicao.getFoto() : "";
        if (!TextUtils.isEmpty(caminhoFotoAtual)) {
            exibirPreviewFoto(caminhoFotoAtual);
        }

        petsSelecionadosIds.clear();
        petsSelecionadosIds.addAll(anuncioDAO.listarIdsPetsDoAnuncio(anuncioIdEdicao));
    }

    private void salvarAnuncio() {
        String titulo = edtTituloAnuncio.getText().toString().trim();
        String cidade = edtCidadeAnuncio.getText().toString().trim();
        String bairro = edtBairroAnuncio.getText().toString().trim();
        String descricao = edtDescricaoAnuncio.getText().toString().trim();

        if (!listaPetsUsuario.isEmpty() && petsSelecionadosIds.isEmpty()) {
            Toast.makeText(this, "Selecione pelo menos um pet para este anúncio.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(titulo)) {
            edtTituloAnuncio.setError("Informe o título do anúncio");
            edtTituloAnuncio.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(cidade)) {
            edtCidadeAnuncio.setError("Informe a cidade");
            edtCidadeAnuncio.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(bairro)) {
            edtBairroAnuncio.setError("Informe o bairro");
            edtBairroAnuncio.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(dataSelecionada)) {
            Toast.makeText(this, "Selecione a data do atendimento.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(horarioSelecionado)) {
            Toast.makeText(this, "Selecione o horário.", Toast.LENGTH_SHORT).show();
            return;
        }

        String valor = "";
        if ("FIXO".equals(tipoPrecoSelecionado)) {
            valor = edtValorAnuncioForm.getText().toString().trim();
            if (TextUtils.isEmpty(valor)) {
                edtValorAnuncioForm.setError("Informe o valor");
                edtValorAnuncioForm.requestFocus();
                return;
            }
        }

        if (TextUtils.isEmpty(caminhoFotoAtual)) {
            caminhoFotoAtual = "Cuidado".equals(servicoSelecionado) ? "foto_anuncio2"
                    : ("Creche Pet".equals(servicoSelecionado) ? "foto_anuncio3" : "foto_anuncio1");
        }

        Anuncio anuncio = anuncioEdicao != null ? anuncioEdicao : new Anuncio();
        anuncio.setUsuarioId(sessionManager.getUsuarioId());
        anuncio.setTitulo(titulo);
        anuncio.setDescricao(descricao);
        anuncio.setTipoServico(servicoSelecionado);
        anuncio.setCidade(cidade);
        anuncio.setBairro(bairro);
        anuncio.setData(dataSelecionada);
        anuncio.setHorario(horarioSelecionado);
        anuncio.setTipoPreco(tipoPrecoSelecionado);
        anuncio.setValor(valor);
        anuncio.setFoto(caminhoFotoAtual);

        List<Integer> petIds = new ArrayList<>(petsSelecionadosIds);
        boolean sucesso = (anuncioIdEdicao == -1)
                ? anuncioDAO.inserir(anuncio, petIds)
                : anuncioDAO.atualizar(anuncio, petIds);

        if (sucesso) {
            Toast.makeText(this,
                    anuncioIdEdicao == -1 ? "Anúncio publicado com sucesso!" : "Anúncio atualizado!",
                    Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Erro ao salvar anúncio.", Toast.LENGTH_SHORT).show();
        }
    }
}
