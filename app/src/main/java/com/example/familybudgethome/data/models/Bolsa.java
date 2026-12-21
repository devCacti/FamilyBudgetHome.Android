package com.example.familybudgethome.data.models;

import java.io.Serializable;
import java.util.List;

public class Bolsa implements Serializable {
    private int id;
    private String nome;
    private List<Despesa> despesas;
    private List<User> atribuidos;
    private int created_at;
    private int updated_at;
    private int deleted_at;

    public Bolsa() {
        // Construtor vazio
    }

    public Bolsa(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    // Id
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // Nome
    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    // Users
    public List<User> getUsers() {
        return atribuidos;
    }

    public List<User> setUsers(List<User> users) {
        this.atribuidos = users;
        return atribuidos;
    }

    public void addUser(User user) {
        this.atribuidos.add(user);
    }

    public void removeUser(User user) {
        this.atribuidos.remove(user);
    }

    // Created_at
    public int getCreated_at() {
        return created_at;
    }

    public void setCreated_at(int created_at) {
        this.created_at = created_at;
    }

    // Updated_at
    public int getUpdated_at() {
        return updated_at;
    }

    public void setUpdated_at(int updated_at) {
        this.updated_at = updated_at;
    }

    // Deleted_at
    public int getDeleted_at() {
        return deleted_at;
    }

    public void setDeleted_at(int deleted_at) { this.deleted_at = deleted_at; }
}
