package com.example.familybudgethome.data.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Bolsa implements Serializable {
    private int id;
    private String nome;
    private double valor;
    private List<Despesa> despesas = new ArrayList<>();
    private List<User> atribuidos = new ArrayList<>();
    private Integer created_at;
    private Integer updated_at;
    private Integer deleted_at;

    public Bolsa() {
        // Construtor vazio
    }

    public Bolsa(int id, String nome, Double valor) {
        this.id = id;
        this.nome = nome;
        this.valor = valor;
    }

    // Id
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // Valor
    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }

    // Despesas
    public List<Despesa> getDespesas() {
        if (despesas == null) {
            despesas = new ArrayList<>();
        }
        return despesas;
    }
    public void setDespesas(List<Despesa> despesas) {
        this.despesas = despesas != null ? despesas : new ArrayList<>();
    }

    public void addDespesa(Despesa despesa) {
        if (this.despesas == null) {
            this.despesas = new ArrayList<>();
        }
        this.despesas.add(despesa);
    }
    public void removeDespesa(Despesa despesa) {
        if (this.despesas != null) {
            this.despesas.remove(despesa);
        }
    }

    // Cálculos
    public double getValorTotalDespesas() {
        double total = 0.0;
        if (despesas != null) {
            for (Despesa despesa : despesas) {
                if (despesa != null) {
                    total += despesa.getValor();
                }
            }
        }
        return total;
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
        if (atribuidos == null) {
            atribuidos = new ArrayList<>();
        }
        return atribuidos;
    }

    public List<User> setUsers(List<User> users) {
        this.atribuidos = users != null ? users : new ArrayList<>();
        return atribuidos;
    }

    public void addUser(User user) {
        if (this.atribuidos == null) {
            this.atribuidos = new ArrayList<>();
        }
        this.atribuidos.add(user);
    }

    public void removeUser(User user) {
        if (this.atribuidos != null) {
            this.atribuidos.remove(user);
        }
    }

    // Created_at
    public Integer getCreated_at() {
        return created_at;
    }

    public void setCreated_at(Integer created_at) {
        this.created_at = created_at;
    }

    // Updated_at
    public Integer getUpdated_at() {
        return updated_at;
    }

    public void setUpdated_at(Integer updated_at) {
        this.updated_at = updated_at;
    }

    // Deleted_at
    public Integer getDeleted_at() {
        return deleted_at;
    }

    public void setDeleted_at(Integer deleted_at) { this.deleted_at = deleted_at; }
}
