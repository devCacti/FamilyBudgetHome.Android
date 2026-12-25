package com.example.familybudgethome.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.familybudgethome.R;
import com.example.familybudgethome.data.models.Familia;
import com.example.familybudgethome.data.models.Orcamento;
import com.example.familybudgethome.data.models.Rendimento;
import com.example.familybudgethome.databinding.FragmentFamilyHomeBinding;

import java.util.ArrayList;
import java.util.List;

public class FamilyHomeFragment extends Fragment {

    private static final String ARG_FAMILIA = "arg_familia";

    private FragmentFamilyHomeBinding binding;
    private Familia familia;

    public static FamilyHomeFragment newInstance(Familia familia) {
        FamilyHomeFragment fragment = new FamilyHomeFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_FAMILIA, familia);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            familia = (Familia) getArguments().getSerializable(ARG_FAMILIA);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFamilyHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (familia != null) {
            // Atualizar a informação da família
            updateMainFamilyInformation();

            // Criar um objeto orcamento temporário
            Orcamento orcamento = new Orcamento(1, "Salário", 10, 2026, 1, 1, 1);

            // Criar um objeto rendimento temporário
            Rendimento dummy1 = new Rendimento(1, 920, "Salário", true, 1, 1);
            Rendimento dummy2 = new Rendimento(1, 650, "Transferência", false, 1, 1);

            // Adicionar dummy data
            orcamento.addRendimento(dummy1);
            orcamento.addRendimento(dummy2);

            // Substituir o FrameLayout pelo fragment de orçamento
            // Todo: Abandonar ".newInstance()"
            replaceFrameLayoutWithFragment(R.id.orcamentoFragmentContainer, FamilyOrcamentoFragment.newInstance(orcamento));

            // Substituir o FrameLayout pelo fragment de rendimentos
            // Todo: Abandonar ".newInstance()"
            replaceFrameLayoutWithFragment(R.id.rendimentoFragmentContainer, FamilyRendimentoFragment.newInstance(orcamento.getRendimentos()));

            // Substituir o FrameLayout pelo fragment de bolsas
            // To-do: Abandonar ".newInstance()"
            //replaceFrameLayoutWithFragment(R.id.bolsasFragmentContainer, FamilyBolsaFragment.newInstance(orcamento.getRendimentos()));

            // Substituir o FrameLayout pelo fragment de membros
            replaceFrameLayoutWithFragment(R.id.membrosFragmentContainer, new FamilyMemberFragment());
        }
    }

    public void updateMainFamilyInformation() {
        if (familia != null) {
            // Atualizar o nome da família
            binding.tvFamilyName.setText(familia.getNome());

            String familyId = "ID: #" + familia.getId();
            // Atualizar o ID da família
            binding.tvFamilyId.setText(familyId);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void replaceFrameLayoutWithFragment(int containerId, Fragment fragment) {
        getChildFragmentManager()
                .beginTransaction()
                .replace(containerId, fragment)
                .commit();
    }
}
