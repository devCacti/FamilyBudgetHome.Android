package com.example.familybudgethome.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.familybudgethome.data.models.Orcamento;
import com.example.familybudgethome.databinding.FragmentFamilyOrcamentoBinding;


public class FamilyOrcamentoFragment extends Fragment {
    private static final String ARG_ORCAMENTO = "arg_orcamento";

    private FragmentFamilyOrcamentoBinding binding;

    private Orcamento orcamento = null;

    // Gerador de instância
    public static FamilyOrcamentoFragment newInstance(Orcamento orcamento) {
        FamilyOrcamentoFragment fragment = new FamilyOrcamentoFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_ORCAMENTO, orcamento);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            orcamento = (Orcamento) getArguments().getSerializable(ARG_ORCAMENTO);
        }

        // Alterar as 'strings' do orçamento para corresponder com os valores do modelo passado como argumento

    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFamilyOrcamentoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    public void updateOrcamentoValues(Orcamento orcamento) {
        binding.tvOrcamentoRestante.setText("€ 0");

        String orcamentoTotal = "restante de " + orcamento.getValor() + "€";
        binding.tvOrcamentoTotal.setText(orcamentoTotal);
    }
}
