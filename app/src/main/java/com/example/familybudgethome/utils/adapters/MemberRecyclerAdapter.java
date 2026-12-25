package com.example.familybudgethome.utils.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.familybudgethome.data.models.User;
import com.example.familybudgethome.databinding.FragmentFamilyMemberItemBinding;

import java.util.ArrayList;

public class MemberRecyclerAdapter extends RecyclerView.Adapter<MemberRecyclerAdapter.MemberViewHolder> {

    // A lista do que vai ser apresentado na RecyclerView
    // Neste caso, o modelo 'User'
    private ArrayList<User> members;

    // 'Interface' para atribuir um listener
    public interface OnMemberViewClickListener {
        void onMemberViewClick(User member);
    }

    // Esta variável é responsável por guardar o listener que é ativado quando um membro é clicado.
    private OnMemberViewClickListener listener;

    // Construtor (Sem configuração de Listener porque não é necessário para esta lista específica)
    public MemberRecyclerAdapter(ArrayList<User> members, OnMemberViewClickListener listener) {
        this.members = members;
        this.listener = listener;
    }

    // Criar um ViewHolder
    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        FragmentFamilyMemberItemBinding binding = FragmentFamilyMemberItemBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new MemberViewHolder(binding);
    }

    // Atribuir os dados do modelo à view
    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        User member = members.get(position);
        holder.bind(member);
    }

    // Retorna o número de membros
    @Override
    public int getItemCount() { return members.size(); }

    // Atualizar a lista
    public void updateList(ArrayList<User> members) {
        this.members = members;

        // Não usar esta função por nos informar que há melhores maneiras de fazer isto (ver abaixo)
        notifyDataSetChanged();

        // Utilizar 'null' para indicar que é uma mudança completa
        //notifyItemRangeChanged(0, members.size(), null);
    }

    // Função estática que permite a criação de uma instância do ViewHolder
    public static class MemberViewHolder extends RecyclerView.ViewHolder {
        private final FragmentFamilyMemberItemBinding binding;

        public MemberViewHolder(FragmentFamilyMemberItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        // Atribuir os dados do modelo à view
        public void bind(User member) {
            binding.tvUsername.setText(member.getUsername());
            binding.tvRoleName.setText(member.getRole().getDisplayName());
        }
    }
}
