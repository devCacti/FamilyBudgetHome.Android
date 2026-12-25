package com.example.familybudgethome.fragments;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.familybudgethome.R;
import com.example.familybudgethome.data.models.Rendimento;
import com.example.familybudgethome.databinding.FragmentFamilyRendimentoBinding;
import com.example.familybudgethome.databinding.FragmentFamilyRendimentoItemBinding;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

public class FamilyRendimentoFragment extends Fragment {
    private static final String ARG_RENDIMENTOS = "arg_rendimentos";

    public FragmentFamilyRendimentoBinding binding;

    // Array de Rendimentos
    private List<Rendimento> rendimentos;

    // Gerador de instância
    public static FamilyRendimentoFragment newInstance(List<Rendimento> rendimentos) {
        FamilyRendimentoFragment fragment = new FamilyRendimentoFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_RENDIMENTOS, (Serializable) rendimentos);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            Serializable serializable = getArguments().getSerializable(ARG_RENDIMENTOS);

            if (serializable instanceof List) {
                rendimentos = (List<Rendimento>) serializable;
            } else if (serializable instanceof Rendimento) {
                rendimentos = Collections.singletonList((Rendimento) serializable);
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFamilyRendimentoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Se houver rendimentos, popular o slot
        if (rendimentos != null && !rendimentos.isEmpty()) {
            populateRendimentoSlot();
        }
    }

    // Função para popular o slot com os rendimentos
    private void populateRendimentoSlot() {
        if (binding == null) return;

        // Remover todos os rendimentos do container
        binding.rendimentosContainer.removeAllViews();

        // Preparar o inflater
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        // Iterar pela lista de rendimentos e adicionar os itens ao container
        for (Rendimento rendimento : rendimentos) {
            FragmentFamilyRendimentoItemBinding itemBinding = FragmentFamilyRendimentoItemBinding
                    .inflate(inflater, binding.rendimentosContainer, false);

            // Dar o nome e valor ao ‘item’
            itemBinding.tvOrcamentoTitle.setText(rendimento.getNome());

            // Criar uma string com o valor do rendimento (Dá erro se for dentro dos parâmetros de setText())
            String _value = rendimento.getValor() + " €";
            itemBinding.tvOrcamentoValue.setText(_value);

            // Configurar o ícone de
            itemBinding.ivRecurring.setVisibility(rendimento.getRecorrente() ? View.VISIBLE : View.INVISIBLE);

            // Adicionar uma view com o item ao container vertical
            binding.rendimentosContainer.addView(itemBinding.getRoot());
        }

    }

}
