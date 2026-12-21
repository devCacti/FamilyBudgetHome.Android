package com.example.familybudgethome.data.models;

import java.io.Serializable;

public class Rendimento implements Serializable {
    private int id;
    private int valor;
    private String nome;
    private boolean recorrente;
    private int mes;
    private int ano;
    private int familia_id;
    private int user_id;

    public Rendimento() {
        // Construtor vazio
    }

    public Rendimento(int id, int valor, String nome, boolean recorrente, int mes, int ano, int familia_id, int user_id) {
        this.id = id;
        this.valor = valor;
        this.nome = nome;
        this.recorrente = recorrente;
        this.mes = mes;
        this.ano = ano;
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
    public int getValor() {
        return valor;
    }

    public void setValor(int valor) {
        this.valor = valor;
    }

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

    // Mês
    public int getMes() {
        return mes;
    }

    public void setMes(int mes) {
        this.mes = mes;
    }

    // Ano
    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        this.ano = ano;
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
