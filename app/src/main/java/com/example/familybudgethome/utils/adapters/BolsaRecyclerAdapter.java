package com.example.familybudgethome.utils.adapters;

import static java.lang.String.*;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.familybudgethome.data.models.Bolsa;
import com.example.familybudgethome.databinding.FragmentFamilyBolsaItemBinding;

import java.util.ArrayList;
import java.util.Locale;

public class BolsaRecyclerAdapter extends RecyclerView.Adapter<BolsaRecyclerAdapter.BolsaViewHolder> {

    // Lista de bolsas a ser apresentada na RecyclerView
    private ArrayList<Bolsa> bolsas;

    // 'Interface' para atribuir um listener
    public interface OnBolsaEditClickListener {
        void onBolsaEditClick(Bolsa bolsa);
    }

    // Variável utilizada para chamar o listener
    private OnBolsaEditClickListener listener;

    // Construtor
    public BolsaRecyclerAdapter(ArrayList<Bolsa> bolsas, OnBolsaEditClickListener listener) {
        this.bolsas = bolsas;
        this.listener = listener;
    }

    // Criar um ViewHolder
    @NonNull
    @Override
    public BolsaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        FragmentFamilyBolsaItemBinding binding = FragmentFamilyBolsaItemBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new BolsaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BolsaViewHolder holder, int position) {
        Bolsa bolsa = bolsas.get(position);
        holder.bind(bolsa);
    }

    @Override
    public int getItemCount() {
        return bolsas.size();
    }

    public void updateList(ArrayList<Bolsa> bolsas) {
        this.bolsas = bolsas;

        notifyItemRangeChanged(0, bolsas.size(), null);
    }

    public static class BolsaViewHolder extends RecyclerView.ViewHolder {
        private final FragmentFamilyBolsaItemBinding binding;

        public BolsaViewHolder(FragmentFamilyBolsaItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Bolsa bolsa) {
            // Configurar o nome da bolsa
            binding.tvNome.setText(bolsa.getNome());

            // Configurar o texto do valor da bolsa
            String _valor = String.format(Locale.getDefault(),"€ %.2f", bolsa.getValor());
            binding.tvValue.setText(_valor);

            // Configurar a 'progressbar' da bolsa
            double progress = bolsa.getValorTotalDespesas() / bolsa.getValor() * 100;
            binding.progressIndicator.setProgress((int) progress);
        }
    }
}
