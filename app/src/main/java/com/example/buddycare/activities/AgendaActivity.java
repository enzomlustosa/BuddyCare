package com.example.buddycare.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

import com.example.buddycare.R;
import com.example.buddycare.dao.CompromissoDAO;
import com.example.buddycare.model.Compromisso;
import com.example.buddycare.utils.NavigationUtils;
import com.example.buddycare.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Tela de Agenda semanal e compromissos de cuidado dos pets.
 */
public class AgendaActivity extends AppCompatActivity {

    private static final String[] CATEGORIAS = {"Passeio", "Cuidado", "Creche Pet"};
    private static final String[] NOMES_DIAS = {"DOM", "SEG", "TER", "QUA", "QUI", "SEX", "SÁB"};
    private static final String[] NOMES_MESES = {
            "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
            "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
    };

    private AppCompatButton btnNovoCompromisso;
    private ImageButton btnSemanaAnterior;
    private ImageButton btnSemanaProxima;
    private TextView txtMesAnoAgenda;
    private LinearLayout containerDiasSemana;

    private TextView btnFiltroTodos;
    private TextView btnFiltroPasseio;
    private TextView btnFiltroCuidado;
    private TextView btnFiltroOutros;
    private TextView txtLimparDiaAgenda;

    private TextView txtSemCompromissos;
    private LinearLayout containerCompromissos;

    private SessionManager sessionManager;
    private CompromissoDAO compromissoDAO;

    private final Calendar inicioSemana = Calendar.getInstance();
    private String categoriaFiltro = "Todos";
    private String dataDiaFiltro = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agenda);

        sessionManager = new SessionManager(this);
        compromissoDAO = new CompromissoDAO(this);

        // Posiciona no domingo da semana atual
        inicioSemana.set(Calendar.DAY_OF_WEEK, inicioSemana.getFirstDayOfWeek());

        inicializarComponentes();
        configurarEventos();
        NavigationUtils.configurarBarraInferior(this, NavigationUtils.ABA_AGENDA);
        renderizarCalendarioSemanal();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarCompromissos();
    }

    private void inicializarComponentes() {
        btnNovoCompromisso = findViewById(R.id.btnNovoCompromisso);
        btnSemanaAnterior = findViewById(R.id.btnSemanaAnterior);
        btnSemanaProxima = findViewById(R.id.btnSemanaProxima);
        txtMesAnoAgenda = findViewById(R.id.txtMesAnoAgenda);
        containerDiasSemana = findViewById(R.id.containerDiasSemana);

        btnFiltroTodos = findViewById(R.id.btnFiltroTodos);
        btnFiltroPasseio = findViewById(R.id.btnFiltroPasseio);
        btnFiltroCuidado = findViewById(R.id.btnFiltroCuidado);
        btnFiltroOutros = findViewById(R.id.btnFiltroOutros);
        txtLimparDiaAgenda = findViewById(R.id.txtLimparDiaAgenda);

        txtSemCompromissos = findViewById(R.id.txtSemCompromissos);
        containerCompromissos = findViewById(R.id.containerCompromissos);
    }

    private void configurarEventos() {
        btnNovoCompromisso.setOnClickListener(v -> abrirDialogoCompromisso(null));

        btnSemanaAnterior.setOnClickListener(v -> {
            inicioSemana.add(Calendar.DAY_OF_MONTH, -7);
            renderizarCalendarioSemanal();
        });

        btnSemanaProxima.setOnClickListener(v -> {
            inicioSemana.add(Calendar.DAY_OF_MONTH, 7);
            renderizarCalendarioSemanal();
        });

        btnFiltroTodos.setOnClickListener(v -> selecionarFiltroCategoria("Todos"));
        btnFiltroPasseio.setOnClickListener(v -> selecionarFiltroCategoria("Passeio"));
        btnFiltroCuidado.setOnClickListener(v -> selecionarFiltroCategoria("Cuidado"));
        btnFiltroOutros.setOnClickListener(v -> selecionarFiltroCategoria("Creche Pet"));

        txtLimparDiaAgenda.setOnClickListener(v -> {
            dataDiaFiltro = "";
            txtLimparDiaAgenda.setVisibility(View.GONE);
            renderizarCalendarioSemanal();
            carregarCompromissos();
        });
    }

    private void selecionarFiltroCategoria(String categoria) {
        categoriaFiltro = categoria;
        aplicarEstiloFiltro(btnFiltroTodos, "Todos".equals(categoria));
        aplicarEstiloFiltro(btnFiltroPasseio, "Passeio".equals(categoria));
        aplicarEstiloFiltro(btnFiltroCuidado, "Cuidado".equals(categoria));
        aplicarEstiloFiltro(btnFiltroOutros, "Creche Pet".equals(categoria));
        carregarCompromissos();
    }

    private void aplicarEstiloFiltro(TextView botao, boolean ativo) {
        botao.setBackgroundResource(ativo ? R.drawable.bg_filter_active : R.drawable.bg_filter_inactive);
        botao.setTextColor(ContextCompat.getColor(
                this, ativo ? R.color.white : R.color.text_secondary));
    }

    private void renderizarCalendarioSemanal() {
        containerDiasSemana.removeAllViews();
        Calendar cursorCal = (Calendar) inicioSemana.clone();

        int mesIndex = cursorCal.get(Calendar.MONTH);
        int ano = cursorCal.get(Calendar.YEAR);
        txtMesAnoAgenda.setText(NOMES_MESES[mesIndex] + " " + ano);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        String hojeStr = sdf.format(Calendar.getInstance().getTime());

        for (int i = 0; i < 7; i++) {
            final String dataDia = sdf.format(cursorCal.getTime());
            int diaSemana = cursorCal.get(Calendar.DAY_OF_WEEK) - 1;
            int diaNumero = cursorCal.get(Calendar.DAY_OF_MONTH);

            boolean selecionado = dataDia.equals(dataDiaFiltro)
                    || (TextUtils.isEmpty(dataDiaFiltro) && dataDia.equals(hojeStr));

            LinearLayout coluna = new LinearLayout(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            params.setMargins(3, 0, 3, 0);
            coluna.setLayoutParams(params);
            coluna.setOrientation(LinearLayout.VERTICAL);
            coluna.setGravity(Gravity.CENTER);
            coluna.setPadding(4, 10, 4, 10);

            if (selecionado) {
                coluna.setBackgroundResource(R.drawable.bg_day_selected);
            }

            TextView txtDiaSemana = new TextView(this);
            txtDiaSemana.setText(NOMES_DIAS[diaSemana]);
            txtDiaSemana.setTextSize(10f);
            txtDiaSemana.setGravity(Gravity.CENTER);
            txtDiaSemana.setTextColor(ContextCompat.getColor(
                    this, selecionado ? R.color.white : R.color.text_hint));

            TextView txtDiaNum = new TextView(this);
            txtDiaNum.setText(String.valueOf(diaNumero));
            txtDiaNum.setTextSize(14f);
            txtDiaNum.setGravity(Gravity.CENTER);
            txtDiaNum.setPadding(0, 4, 0, 0);
            txtDiaNum.setTextColor(ContextCompat.getColor(
                    this, selecionado ? R.color.white : R.color.text_primary));

            coluna.addView(txtDiaSemana);
            coluna.addView(txtDiaNum);

            coluna.setOnClickListener(v -> {
                if (dataDia.equals(dataDiaFiltro)) {
                    dataDiaFiltro = "";
                    txtLimparDiaAgenda.setVisibility(View.GONE);
                } else {
                    dataDiaFiltro = dataDia;
                    txtLimparDiaAgenda.setVisibility(View.VISIBLE);
                }
                renderizarCalendarioSemanal();
                carregarCompromissos();
            });

            containerDiasSemana.addView(coluna);
            cursorCal.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    private void carregarCompromissos() {
        containerCompromissos.removeAllViews();
        List<Compromisso> lista = compromissoDAO.listarPorUsuario(
                sessionManager.getUsuarioId(), categoriaFiltro);

        LayoutInflater inflater = LayoutInflater.from(this);
        int exibidos = 0;

        for (Compromisso comp : lista) {
            if (!TextUtils.isEmpty(dataDiaFiltro) && !dataDiaFiltro.equals(comp.getData())) {
                continue;
            }
            exibidos++;

            View card = inflater.inflate(R.layout.item_compromisso_card, containerCompromissos, false);
            ImageView imgFoto = card.findViewById(R.id.imgCompromissoFoto);
            TextView txtCategoria = card.findViewById(R.id.txtCompromissoCategoria);
            TextView txtDataHora = card.findViewById(R.id.txtCompromissoDataHora);
            TextView txtTitulo = card.findViewById(R.id.txtCompromissoTitulo);
            TextView txtDesc = card.findViewById(R.id.txtCompromissoDesc);
            ImageButton btnEditar = card.findViewById(R.id.btnEditarCompromisso);
            ImageButton btnExcluir = card.findViewById(R.id.btnExcluirCompromisso);

            String tituloLower = comp.getTitulo() != null ? comp.getTitulo().toLowerCase() : "";
            if (tituloLower.contains("luna") || "Cuidado".equalsIgnoreCase(comp.getCategoria())) {
                imgFoto.setImageResource(R.drawable.foto_pet2);
            } else if (tituloLower.contains("bento") || "Creche Pet".equalsIgnoreCase(comp.getCategoria())) {
                imgFoto.setImageResource(R.drawable.foto_pet3);
            } else {
                imgFoto.setImageResource(R.drawable.foto_pet1);
            }

            txtCategoria.setText(comp.getCategoria());
            txtDataHora.setText(comp.getData() + " • " + comp.getHorario());
            txtTitulo.setText(comp.getTitulo());

            String desc = comp.getDescricao() != null ? comp.getDescricao().trim() : "";
            txtDesc.setText(desc.isEmpty() ? "Sem observações." : desc);

            View.OnClickListener abrirEdicao = v -> abrirDialogoCompromisso(comp);
            card.setOnClickListener(abrirEdicao);
            btnEditar.setOnClickListener(abrirEdicao);
            btnExcluir.setOnClickListener(v -> confirmarExclusao(comp));

            containerCompromissos.addView(card);
        }

        txtSemCompromissos.setVisibility(exibidos == 0 ? View.VISIBLE : View.GONE);
    }

    private void abrirDialogoCompromisso(Compromisso existente) {
        View viewDialog = LayoutInflater.from(this).inflate(R.layout.dialog_compromisso_form, null);
        EditText edtTitulo = viewDialog.findViewById(R.id.edtDialogCompromissoTitulo);
        Spinner spnCategoria = viewDialog.findViewById(R.id.spnDialogCompromissoCategoria);
        TextView txtData = viewDialog.findViewById(R.id.txtDialogCompromissoData);
        TextView txtHorario = viewDialog.findViewById(R.id.txtDialogCompromissoHorario);
        EditText edtDesc = viewDialog.findViewById(R.id.edtDialogCompromissoDesc);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, CATEGORIAS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCategoria.setAdapter(adapter);

        if (existente != null) {
            edtTitulo.setText(existente.getTitulo());
            txtData.setText(existente.getData());
            txtHorario.setText(existente.getHorario());
            edtDesc.setText(existente.getDescricao());
            for (int i = 0; i < CATEGORIAS.length; i++) {
                if (CATEGORIAS[i].equalsIgnoreCase(existente.getCategoria())) {
                    spnCategoria.setSelection(i);
                    break;
                }
            }
        } else if (!TextUtils.isEmpty(dataDiaFiltro)) {
            txtData.setText(dataDiaFiltro);
        }

        txtData.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> txtData.setText(
                            String.format(Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, month + 1, year)),
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        txtHorario.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new TimePickerDialog(
                    this,
                    (view, hourOfDay, minute) -> txtHorario.setText(
                            String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute)),
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE),
                    true
            ).show();
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existente == null ? "Novo agendamento" : "Editar agendamento")
                .setView(viewDialog)
                .setPositiveButton("Salvar", null)
                .setNegativeButton("Cancelar", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(btn -> {
            String titulo = edtTitulo.getText().toString().trim();
            String categoria = spnCategoria.getSelectedItem().toString();
            String data = txtData.getText().toString().trim();
            String horario = txtHorario.getText().toString().trim();
            String desc = edtDesc.getText().toString().trim();

            if (TextUtils.isEmpty(titulo)) {
                edtTitulo.setError("Informe o título");
                return;
            }
            if (TextUtils.isEmpty(data)) {
                Toast.makeText(this, "Selecione a data.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(horario)) {
                Toast.makeText(this, "Selecione o horário.", Toast.LENGTH_SHORT).show();
                return;
            }

            Compromisso comp = existente != null ? existente : new Compromisso();
            comp.setUsuarioId(sessionManager.getUsuarioId());
            comp.setTitulo(titulo);
            comp.setCategoria(categoria);
            comp.setData(data);
            comp.setHorario(horario);
            comp.setDescricao(desc);

            boolean ok = (existente == null)
                    ? compromissoDAO.inserir(comp)
                    : compromissoDAO.atualizar(comp);

            if (ok) {
                Toast.makeText(this,
                        existente == null ? "Agendamento criado!" : "Agendamento atualizado!",
                        Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                carregarCompromissos();
            } else {
                Toast.makeText(this, "Erro ao salvar agendamento.", Toast.LENGTH_SHORT).show();
            }
        }));

        dialog.show();
    }

    private void confirmarExclusao(Compromisso comp) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir agendamento")
                .setMessage("Deseja excluir \"" + comp.getTitulo() + "\"?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    if (compromissoDAO.excluir(comp.getId())) {
                        Toast.makeText(this, "Agendamento excluído.", Toast.LENGTH_SHORT).show();
                        carregarCompromissos();
                    } else {
                        Toast.makeText(this, "Erro ao excluir agendamento.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
