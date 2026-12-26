package com.example.familybudgethome.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.familybudgethome.data.models.Role;
import com.example.familybudgethome.data.models.User;
import com.example.familybudgethome.databinding.FragmentFamilyMemberBinding;
import com.example.familybudgethome.utils.adapters.MemberRecyclerAdapter;
import com.example.familybudgethome.utils.listeners.MembersListener;

import java.io.Serializable;
import java.util.ArrayList;

public class FamilyMemberFragment extends Fragment implements MembersListener {
    private static final String EXTRA_MEMBERS = "members";

    private FragmentFamilyMemberBinding binding;

    private MemberRecyclerAdapter adapter;

    private ArrayList<User> members = new ArrayList<>();

    public FamilyMemberFragment() {
        // Construtor vazio?
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Dar 'inflate' do layout do fragment
        binding = FragmentFamilyMemberBinding.inflate(inflater, container, false);

        // Permitir que o fragment apresente no actionbar o menu de opções
        //Todo: Verificar o que isto realmente faz (Código vindo das aulas práticas)
        //setHasOptionsMenu(true);

        // Obter os membros da família
        // Temporariamente: Declarar uma lista de membros
        // Todo: Criar um Singleton para membros ou para a familia de forma a obter os membros da familia atual
        members.add(new User(1, "username", "email", Role.MEMBER, null));
        members.add(new User(2, "username2", "email2", Role.MEMBER, null));

        onRefreshMembersList(members);

        return binding.getRoot();
    }

    private void setupRecyclerView() {
        // Configurar o Listener
        //Todo: Implementar o que deve acontecer quando o utilizador pressiona o botão de "ver" membro
        MemberRecyclerAdapter.OnMemberViewClickListener memberViewActionListener = new MemberRecyclerAdapter.OnMemberViewClickListener() {
            @Override
            public void onMemberViewClick(User member) {
                //Todo: Implementar o que deve acontecer quando o utilizador pressiona o botão de "ver" membro
            }
        };

        // Inicializar o adaptador
        adapter = new MemberRecyclerAdapter(members, memberViewActionListener);

        // Definir como os membros são apresentados na RecyclerView
        binding.membrosRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        // Associar o adaptador à RecyclerView -> membrosRecyclerView
        binding.membrosRecyclerView.setAdapter(adapter);
    }

    @Override
    public void onRefreshMembersList(ArrayList<User> members) {
        // Lógica para lidar com a atualização da lista de membros
        if (members != null) {
            // Atualizar a lista de membros
            this.members = members;

            if (adapter == null) {
                // Configurar a RecyclerView (Caso não exista adaptador)
                setupRecyclerView();
            } else {
                // Atualizar a lista na RecyclerView
                adapter.updateList(members);
            }
        }
    }
}
