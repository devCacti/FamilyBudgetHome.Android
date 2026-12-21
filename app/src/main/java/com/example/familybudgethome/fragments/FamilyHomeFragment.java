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
    private List<Orcamento> orcamentos;
    private List<Rendimento> rendimentos;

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
            // Criar um objeto orcamento temporário
            Orcamento orcamento = new Orcamento();

            // Substituir o FrameLayout pelo fragment de orçamento
            getChildFragmentManager()
                    .beginTransaction()
                    // substituir o container pelo fragment de orçamento
                    .replace(R.id.orcamentoFragmentContainer, FamilyOrcamentoFragment.newInstance(orcamento))
                    .commit();

            // Criar um objeto rendimento temporário
            List<Rendimento> rendimentos = new ArrayList<>();
            Rendimento dummy = new Rendimento(1, 920, "Salário", false, 1, 2023, 1, 1);
            // Adicionar dummy data
            rendimentos.add(dummy);

            // Substituir o FrameLayout pelo fragment de rendimentos
            getChildFragmentManager()
                    .beginTransaction()
                    .replace(R.id.rendimentoFragmentContainer, FamilyRendimentoFragment.newInstance(rendimentos))
                    .commit();
        }

        displayFamilyData();
    }

    private void displayFamilyData() {
        if (familia != null) {
            binding.tvFamilyName.setText(familia.getNome() != null ? familia.getNome() : "Sem nome");
            binding.tvFamilyId.setText("ID: #" + familia.getId());

            if (familia.getOwner() != null) {
                binding.tvOwner.setText(familia.getOwner().getUsername());
            } else {
                binding.tvOwner.setText("N/A");
            }

            int memberCount = (familia.getMembros() != null) ? familia.getMembros().size() : 0;
            binding.tvMembersCount.setText(memberCount + " membro(s)");
        } else {
            binding.tvFamilyName.setText(R.string.family_not_loaded);
            binding.tvFamilyId.setText("-");
            binding.tvOwner.setText("-");
            binding.tvMembersCount.setText("-");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
