package com.example.gestorgildefinanas;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class DespesaAdapter extends RecyclerView.Adapter<DespesaAdapter.DespesaViewHolder> {

    private List<Despesa> listaDespesas;
    private OnDespesaClickListener listener;

    public interface OnDespesaClickListener {
        void onItemClick(Despesa despesa);
    }

    public DespesaAdapter(List<Despesa> listaDespesas, OnDespesaClickListener listener) {
        this.listaDespesas = listaDespesas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DespesaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_despesa, parent, false);
        return new DespesaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DespesaViewHolder holder, int position) {
        Despesa despesa = listaDespesas.get(position);

        holder.tvItemTipo.setText(despesa.getTipo());
        holder.tvItemData.setText(despesa.getData());

        String valorFormatado = NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(despesa.getValor());
        holder.tvItemValor.setText(valorFormatado);

        if (despesa.getDescricao() == null || despesa.getDescricao().trim().isEmpty()) {
            holder.tvItemDescricao.setVisibility(View.GONE);
        } else {
            holder.tvItemDescricao.setVisibility(View.VISIBLE);
            holder.tvItemDescricao.setText(despesa.getDescricao());
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(despesa);
            }
        });

        switch (despesa.getTipo()) {
            case "Alimentação":
                holder.viewIndicadorCor.setBackgroundColor(Color.parseColor("#FF9800"));
                break;
            case "Educação":
                holder.viewIndicadorCor.setBackgroundColor(Color.parseColor("#2196F3"));
                break;
            case "Transporte/Combustível":
                holder.viewIndicadorCor.setBackgroundColor(Color.parseColor("#F44336"));
                break;
            case "Saúde":
                holder.viewIndicadorCor.setBackgroundColor(Color.parseColor("#4CAF50"));
                break;
            case "Lazer":
                holder.viewIndicadorCor.setBackgroundColor(Color.parseColor("#9C27B0"));
                break;
            case "Moradia":
                holder.viewIndicadorCor.setBackgroundColor(Color.parseColor("#795548"));
                break;
            case "Compras":
                holder.viewIndicadorCor.setBackgroundColor(Color.parseColor("#E91E63"));
                break;
            default:
                holder.viewIndicadorCor.setBackgroundColor(Color.parseColor("#9E9E9E"));
                break;
        }
    }

    @Override
    public int getItemCount() {
        return listaDespesas.size();
    }

    static class DespesaViewHolder extends RecyclerView.ViewHolder {
        View viewIndicadorCor;
        TextView tvItemTipo, tvItemDescricao, tvItemData, tvItemValor;

        public DespesaViewHolder(@NonNull View itemView) {
            super(itemView);
            viewIndicadorCor = itemView.findViewById(R.id.viewIndicadorCor);
            tvItemTipo = itemView.findViewById(R.id.tvItemTipo);
            tvItemDescricao = itemView.findViewById(R.id.tvItemDescricao);
            tvItemData = itemView.findViewById(R.id.tvItemData);
            tvItemValor = itemView.findViewById(R.id.tvItemValor);
        }
    }

    public Despesa getDespesa(int position) {
        return listaDespesas.get(position);
    }
}