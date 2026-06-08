package com.example.gestorgildefinanas;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.NumberFormat;
import java.util.Calendar;
import java.util.Locale;

public class CadastroDespesaActivity extends AppCompatActivity {

    private EditText etValor;
    private EditText etData;
    private EditText etDescricao;
    private Spinner spTipoDespesa;
    private Button btnSalvar;
    private DBHelper dbHelper;
    private int mesRestrito;
    private int anoRestrito;
    private int idDespesaEditada = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_despesa);

        dbHelper = new DBHelper(this);

        ImageButton btnVoltar = findViewById(R.id.btnVoltar);
        etValor = findViewById(R.id.etValor);
        etData = findViewById(R.id.etData);
        etDescricao = findViewById(R.id.etDescricao);
        spTipoDespesa = findViewById(R.id.spTipoDespesa);
        btnSalvar = findViewById(R.id.btnSalvar);
        TextView tvTituloToolbar = findViewById(R.id.toolbarCadastro).findViewById(R.id.tvTituloToolbar);

        Calendar calHoje = Calendar.getInstance();
        mesRestrito = getIntent().getIntExtra("MES_RESTRITO", calHoje.get(Calendar.MONTH));
        anoRestrito = getIntent().getIntExtra("ANO_RESTRITO", calHoje.get(Calendar.YEAR));

        btnVoltar.setOnClickListener(v -> finish());
        configurarMascaraMoeda();
        etData.setOnClickListener(v -> abrirCalendario());
        configurarSpinnerCategorias();

        btnSalvar.setOnClickListener(v -> executarSalvamento());
        idDespesaEditada = getIntent().getIntExtra("ID_DESPESA", -1);

        if (idDespesaEditada != -1) {

            tvTituloToolbar.setText("Editar Despesa");

            btnSalvar.setText("Alterar Despesa");
            etData.setText(getIntent().getStringExtra("DATA_DESPESA"));
            etDescricao.setText(getIntent().getStringExtra("DESCRICAO_DESPESA"));

            double valorAntigo = getIntent().getDoubleExtra("VALOR_DESPESA", 0);
            etValor.setText(String.valueOf((int)(valorAntigo * 100)));

            String tipoAntigo = getIntent().getStringExtra("TIPO_DESPESA");
            for (int i = 0; i < spTipoDespesa.getCount(); i++) {
                if (spTipoDespesa.getItemAtPosition(i).toString().equals(tipoAntigo)) {
                    spTipoDespesa.setSelection(i);
                    break;
                }
            }
        }
    }

    private void executarSalvamento() {
        String valorTexto = etValor.getText().toString().replaceAll("[^\\d]", "");
        if (valorTexto.isEmpty() || valorTexto.equals("000")) {
            Toast.makeText(this, "Por favor, insira um valor válido!", Toast.LENGTH_SHORT).show();
            return;
        }
        double valorFinal = Double.parseDouble(valorTexto) / 100;

        String tipoSelecionado = spTipoDespesa.getSelectedItem().toString();
        if (tipoSelecionado.equals("Selecione um tipo...")) {
            Toast.makeText(this, "Por favor, selecione um tipo de despesa!", Toast.LENGTH_SHORT).show();
            return;
        }

        String dataSelecionada = etData.getText().toString().trim();
        if (dataSelecionada.isEmpty()) {
            Toast.makeText(this, "Por favor, selecione a data do gasto!", Toast.LENGTH_SHORT).show();
            return;
        }

        String descricaoFinal = etDescricao.getText().toString().trim();
        Despesa despesaProcessada = new Despesa(tipoSelecionado, valorFinal, dataSelecionada, descricaoFinal);

        if (idDespesaEditada != -1) {
            despesaProcessada.setId(idDespesaEditada);

            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Confirmar Alteração")
                    .setMessage("Deseja salvar as alterações feitas nesta despesa?")
                    .setPositiveButton("Sim, Alterar", (dialog, which) -> {
                        dbHelper.atualizarDespesa(despesaProcessada);
                        Toast.makeText(this, "Despesa atualizada!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        } else {
            long resultadoId = dbHelper.adicionarDespesa(despesaProcessada);
            if (resultadoId != -1) {
                Toast.makeText(this, "Despesa cadastrada!", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    private void configurarMascaraMoeda() {
        etValor.addTextChangedListener(new TextWatcher() {
            private String valorAtual = "";

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!s.toString().equals(valorAtual)) {
                    etValor.removeTextChangedListener(this);
                    String textoLimpo = s.toString().replaceAll("[^\\d]", "");
                    try {
                        double valorAnalisado = Double.parseDouble(textoLimpo) / 100;
                        String textoFormatado = NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(valorAnalisado);
                        valorAtual = textoFormatado;
                        etValor.setText(textoFormatado);
                        etValor.setSelection(textoFormatado.length());
                    } catch (NumberFormatException e) {}
                    etValor.addTextChangedListener(this);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void configurarSpinnerCategorias() {
        String[] categorias = {
                "Selecione um tipo...",
                "Alimentação",
                "Educação",
                "Transporte/Combustível",
                "Saúde",
                "Lazer",
                "Moradia",
                "Compras",
                "Outros"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categorias
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTipoDespesa.setAdapter(adapter);
    }

    private void abrirCalendario() {
        DatePickerDialog dialogCalendario = new DatePickerDialog(
                this,
                (view, anoSelecionado, mesSelecionado, diaSelecionado) -> {
                    mesSelecionado = mesSelecionado + 1;
                    String dataFormatada = String.format(Locale.getDefault(), "%02d/%02d/%04d", diaSelecionado, mesSelecionado, anoSelecionado);
                    etData.setText(dataFormatada);
                },
                anoRestrito, mesRestrito, 1);

        Calendar dataMinima = Calendar.getInstance();
        dataMinima.set(anoRestrito, mesRestrito, 1, 0, 0, 0);

        Calendar dataMaxima = Calendar.getInstance();
        int ultimoDia = dataMaxima.getActualMaximum(Calendar.DAY_OF_MONTH);
        dataMaxima.set(anoRestrito, mesRestrito, ultimoDia, 23, 59, 59);

        dialogCalendario.getDatePicker().setMinDate(dataMinima.getTimeInMillis());
        dialogCalendario.getDatePicker().setMaxDate(dataMaxima.getTimeInMillis());

        dialogCalendario.show();
    }
}