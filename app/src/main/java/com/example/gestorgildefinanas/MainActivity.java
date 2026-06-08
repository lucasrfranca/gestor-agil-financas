package com.example.gestorgildefinanas;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import android.graphics.drawable.Drawable;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private Calendar dataExibicao;
    private TextView tvMesAtual;
    private TextView tvTotalMes;
    private RecyclerView rvDespesas;
    private LinearLayout layoutEstadoVazio;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);

        tvMesAtual = findViewById(R.id.tvMesAtual);
        tvTotalMes = findViewById(R.id.tvTotalMes);
        rvDespesas = findViewById(R.id.rvDespesas);
        layoutEstadoVazio = findViewById(R.id.layoutEstadoVazio);
        ImageButton btnMesAnterior = findViewById(R.id.btnMesAnterior);
        ImageButton btnMesProximo = findViewById(R.id.btnMesProximo);
        ExtendedFloatingActionButton fabAdicionar = findViewById(R.id.fabAdicionar);

        rvDespesas.setLayoutManager(new LinearLayoutManager(this));

        rvDespesas.setLayoutManager(new LinearLayoutManager(this));

        configurarSwipeToDelete();

        dataExibicao = Calendar.getInstance();
        atualizarTextoMes();

        btnMesAnterior.setOnClickListener(v -> {
            dataExibicao.add(Calendar.MONTH, -1);
            atualizarTextoMes();
        });

        btnMesProximo.setOnClickListener(v -> {
            dataExibicao.add(Calendar.MONTH, 1);
            atualizarTextoMes();
        });

        fabAdicionar.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CadastroDespesaActivity.class);
            intent.putExtra("MES_RESTRITO", dataExibicao.get(Calendar.MONTH));
            intent.putExtra("ANO_RESTRITO", dataExibicao.get(Calendar.YEAR));
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarDespesasDoMes();
    }

    private void atualizarTextoMes() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", new Locale("pt", "BR"));
        String mesFormatado = sdf.format(dataExibicao.getTime());

        mesFormatado = mesFormatado.substring(0, 1).toUpperCase() + mesFormatado.substring(1);
        tvMesAtual.setText(mesFormatado);

        carregarDespesasDoMes();
    }

    private void carregarDespesasDoMes() {
        SimpleDateFormat sdfBusca = new SimpleDateFormat("MM/yyyy", new Locale("pt", "BR"));
        String mesAnoBusca = sdfBusca.format(dataExibicao.getTime());

        List<Despesa> listaDoMes = dbHelper.listarDespesasPorMes(mesAnoBusca);

        double totalMes = 0;
        for (Despesa d : listaDoMes) {
            totalMes += d.getValor();
        }

        String totalFormatado = NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(totalMes);
        tvTotalMes.setText(totalFormatado);

        if (listaDoMes.isEmpty()) {
            rvDespesas.setVisibility(View.GONE);
            layoutEstadoVazio.setVisibility(View.VISIBLE);
        } else {
            layoutEstadoVazio.setVisibility(View.GONE);
            rvDespesas.setVisibility(View.VISIBLE);

            DespesaAdapter adapter = new DespesaAdapter(listaDoMes, despesaClicada -> {
                Intent intent = new Intent(MainActivity.this, CadastroDespesaActivity.class);

                intent.putExtra("ID_DESPESA", despesaClicada.getId());
                intent.putExtra("TIPO_DESPESA", despesaClicada.getTipo());
                intent.putExtra("VALOR_DESPESA", despesaClicada.getValor());
                intent.putExtra("DATA_DESPESA", despesaClicada.getData());
                intent.putExtra("DESCRICAO_DESPESA", despesaClicada.getDescricao());
                intent.putExtra("MES_RESTRITO", dataExibicao.get(Calendar.MONTH));
                intent.putExtra("ANO_RESTRITO", dataExibicao.get(Calendar.YEAR));

                startActivity(intent);
            });
            rvDespesas.setAdapter(adapter);
        }
    }

    private void configurarSwipeToDelete() {
        ItemTouchHelper.SimpleCallback swipeCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int posicao = viewHolder.getAdapterPosition();
                DespesaAdapter adapter = (DespesaAdapter) rvDespesas.getAdapter();

                if (adapter != null) {
                    Despesa despesaParaDeletar = adapter.getDespesa(posicao);

                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("Excluir Despesa")
                            .setMessage("Deseja mesmo excluir o gasto '" + despesaParaDeletar.getTipo() + "'?")
                            .setCancelable(false)
                            .setPositiveButton("Sim, Excluir", (dialog, which) -> {
                                dbHelper.deletarDespesa(despesaParaDeletar.getId());
                                carregarDespesasDoMes();
                                Toast.makeText(MainActivity.this, "Despesa excluída!", Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton("Cancelar", (dialog, which) -> {
                                adapter.notifyItemChanged(posicao);
                            })
                            .show();
                }
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);

                View itemView = viewHolder.itemView;
                ColorDrawable fundoVermelho = new ColorDrawable(Color.parseColor("#F44336"));
                Drawable iconeLixeira = ContextCompat.getDrawable(MainActivity.this, R.drawable.ic_delete);

                if (dX > 0) {
                    fundoVermelho.setBounds(itemView.getLeft(), itemView.getTop(), itemView.getLeft() + (int) dX, itemView.getBottom());
                    fundoVermelho.draw(c);

                    if (iconeLixeira != null) {
                        int margem = (itemView.getHeight() - iconeLixeira.getIntrinsicHeight()) / 2;
                        int topoIcone = itemView.getTop() + margem;
                        int baseIcone = topoIcone + iconeLixeira.getIntrinsicHeight();
                        int esquerdaIcone = itemView.getLeft() + margem;
                        int direitaIcone = esquerdaIcone + iconeLixeira.getIntrinsicWidth();
                        iconeLixeira.setBounds(esquerdaIcone, topoIcone, direitaIcone, baseIcone);
                        iconeLixeira.draw(c);
                    }
                } else if (dX < 0) {
                    fundoVermelho.setBounds(itemView.getRight() + (int) dX, itemView.getTop(), itemView.getRight(), itemView.getBottom());
                    fundoVermelho.draw(c);

                    if (iconeLixeira != null) {
                        int margem = (itemView.getHeight() - iconeLixeira.getIntrinsicHeight()) / 2;
                        int topoIcone = itemView.getTop() + margem;
                        int baseIcone = topoIcone + iconeLixeira.getIntrinsicHeight();
                        int direitaIcone = itemView.getRight() - margem;
                        int esquerdaIcone = direitaIcone - iconeLixeira.getIntrinsicWidth();
                        iconeLixeira.setBounds(esquerdaIcone, topoIcone, direitaIcone, baseIcone);
                        iconeLixeira.draw(c);
                    }
                } else {
                    fundoVermelho.setBounds(0, 0, 0, 0);
                    fundoVermelho.draw(c);
                }
            }
        };

        new ItemTouchHelper(swipeCallback).attachToRecyclerView(rvDespesas);
    }
}