package com.example.familybudgethome.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.familybudgethome.data.models.Bolsa;
import com.example.familybudgethome.data.models.Despesa;
import com.example.familybudgethome.databinding.FragmentFamilyBolsaBinding;
import com.example.familybudgethome.utils.adapters.BolsaRecyclerAdapter;
import com.example.familybudgethome.utils.listeners.BolsasListener;

import java.util.ArrayList;

public class FamilyBolsaFragment extends Fragment implements BolsasListener {
    private static final String EXTRA_BOLSAS = "bolsas";

    // Binding para o layout do fragment
    private FragmentFamilyBolsaBinding binding;

    // Adaptador para a RecyclerView
    private BolsaRecyclerAdapter adapter;

    // Lista de Bolsas a ser utilizadas pelo fragment
    private ArrayList<Bolsa> bolsas = new ArrayList<>();

    public FamilyBolsaFragment() {
        // Construtor Vazio, para se puder criar um fragment: `new FamilyBolsaFragment()`
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Dar 'inflate' do layout do fragment
        binding = FragmentFamilyBolsaBinding.inflate(inflater, container, false);

        // Obter as bolsas da família
        // Temporariamente: Declarar uma lista de bolsas
        Bolsa bolsa1 = new Bolsa(1, "Bolsa 1", 100.0);
        Bolsa bolsa2 = new Bolsa(2, "Bolsa 2", 200.0);
        Bolsa bolsa3 = new Bolsa(3, "Bolsa 3", 300.0);
        Bolsa bolsa4 = new Bolsa(4, "Bolsa 4", 400.0);

        bolsa1.addDespesa(new Despesa(1, "Despesa 1", 67.0, 1));
        bolsa2.addDespesa(new Despesa(2, "Despesa 2", 200.0, 1));
        bolsa3.addDespesa(new Despesa(3, "Despesa 3", 30.0, 1));
        bolsa4.addDespesa(new Despesa(4, "Despesa 4", 600.0, 1));

        bolsas.add(bolsa1);
        bolsas.add(bolsa2);
        bolsas.add(bolsa3);
        bolsas.add(bolsa4);


        // Atualizar a lista de bolsas na RecyclerView
        onRefreshBolsasList(bolsas);

        return binding.getRoot();
    }

    private void setupRecyclerView() {
        // Configurar o Listener
        //Todo: Implementar o que deve acontecer quando o utilizador pressiona o botão de "ver" bolsa
        BolsaRecyclerAdapter.OnBolsaEditClickListener bolsaEditActionListener = new BolsaRecyclerAdapter.OnBolsaEditClickListener() {
            @Override
            public void onBolsaEditClick(Bolsa bolsa) {
                //Todo: Implementar o que deve acontecer quando o utilizador pressiona o botão de "editar" bolsa
            }
        };

        adapter = new BolsaRecyclerAdapter(bolsas, bolsaEditActionListener);

        binding.bolsasRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        binding.bolsasRecyclerView.setAdapter(adapter);
    }

    @Override
    public void onRefreshBolsasList(ArrayList<Bolsa> bolsas) {
        if (bolsas != null) {
            this.bolsas = bolsas;
            if (adapter == null) {
                setupRecyclerView();
            } else {
                adapter.updateList(bolsas);
            }
        }
    }
}
