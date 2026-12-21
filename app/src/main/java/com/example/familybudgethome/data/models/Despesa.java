package com.example.familybudgethome.data.models;

import java.io.Serializable;

public class Despesa implements Serializable {
    private int id;
    private String nome;
    private double valor;
    private int id_bolsa;
    private int created_at;
    private int updated_at;
    private int deleted_at;

    public Despesa() {
        // Construtor vazio
    }

    public Despesa(int id, String nome, double valor, int id_bolsa) {
        this.id = id;
        this.nome = nome;
        this.valor = valor;
        this.id_bolsa = id_bolsa;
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

    // Valor
    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    // Bolsa_id
    public int getBolsa_id() {
        return id_bolsa;
    }

    public void setBolsa_id(int bolsa_id) {
        this.id_bolsa = bolsa_id;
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

    public void setDeleted_at(int deleted_at) {
        this.deleted_at = deleted_at;
    }
}
