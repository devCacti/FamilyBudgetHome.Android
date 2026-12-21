package com.example.familybudgethome.data.models;

import java.io.Serializable;
import java.util.List;

public class Familia implements Serializable {
    private int id;
    private String nome;
    private User owner;

    // Listas
    private List<Orcamento> orcamentos;

    private List<User> membros;

    // Time related
    private Integer created_at;
    private Integer updated_at;
    private Integer deleted_at = null;


    // Getters e setters para o id
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // Getters e setters para o nome
    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    // Getters e setters para o owner
    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    // Getters e setters para os membros
    public List<User> getMembros() {
        return membros;
    }

    public void setMembros(List<User> membros) {
        this.membros = membros;
    }

    // Getters e setters para valores de tempo
    public Integer getCreated_at() {
        return created_at;
    }

    public void setCreated_at(Integer created_at) {
        this.created_at = created_at;
    }

    public Integer getUpdated_at() {
        return updated_at;
    }

    public void setUpdated_at(Integer updated_at) {
        this.updated_at = updated_at;
    }

    public Integer getDeleted_at() {
        return deleted_at;
    }

    public void setDeleted_at(Integer deleted_at) {
        this.deleted_at = deleted_at;
    }
}
