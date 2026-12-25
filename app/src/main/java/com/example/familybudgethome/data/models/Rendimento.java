package com.example.familybudgethome.data.models;

import java.io.Serializable;

public class Rendimento implements Serializable {
    private int id;
    private double valor;
    private String nome;
    private boolean recorrente;
    private int familia_id;
    private int user_id;

    public Rendimento() {
        // Construtor vazio
    }

    public Rendimento(int id, double valor, String nome, boolean recorrente, int familia_id, int user_id) {
        this.id = id;
        this.valor = valor;
        this.nome = nome;
        this.recorrente = recorrente;
        this.familia_id = familia_id;
    }

    // Id
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // Valor
    public double getValor() {
        return valor;
    }

    public void setValor(double valor) { this.valor = valor; }

    // Nome
    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    // Recorrente
    public boolean getRecorrente() {
        return recorrente;
    }

    public void setRecorrente(boolean recorrente) {
        this.recorrente = recorrente;
    }

    // Familia_id
    public int getFamilia_id() {
        return familia_id;
    }

    public void setFamilia_id(int familia_id) {
        this.familia_id = familia_id;
    }

    // User_id
    public int getUser_id() {
        return user_id;
    }

    public void setUser_id(int user_id) {
        this.user_id = user_id;
    }
}
