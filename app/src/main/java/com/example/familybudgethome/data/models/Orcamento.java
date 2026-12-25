package com.example.familybudgethome.data.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Orcamento implements Serializable {
    private int id;
    private String nome;
    private int mes;
    private int ano;
    private List<Rendimento> rendimentos = new ArrayList<>();
    private List<Bolsa> bolsas = new ArrayList<>();
    private int id_familia;
    private int created_at;
    private int updated_at;
    private int deleted_at;

    public Orcamento() {
        // Construtor vazio
    }

    public Orcamento(int id, String nome, int mes, int ano, int id_familia, int created_at, int updated_at) {
        this.id = id;
        this.nome = nome;
        this.mes = mes;
        this.ano = ano;
        this.id_familia = id_familia;
        this.created_at = created_at;
        this.updated_at = updated_at;
    }

    // ID
    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    // Nome
    public String getNome() { return nome; }

    public void setNome(String nome) { this.nome = nome; }

    // Rendimentos
    public List<Rendimento> getRendimentos() { 
        if (rendimentos == null) {
            rendimentos = new ArrayList<>();
        }
        return rendimentos; 
    }
    public void setRendimentos(List<Rendimento> rendimentos) { 
        this.rendimentos = rendimentos != null ? rendimentos : new ArrayList<>(); 
    }

    public void addRendimento(Rendimento rendimento) { 
        if (this.rendimentos == null) {
            this.rendimentos = new ArrayList<>();
        }
        this.rendimentos.add(rendimento); 
    }
    public void removeRendimento(Rendimento rendimento) { 
        if (this.rendimentos != null) {
            this.rendimentos.remove(rendimento); 
        }
    }

    // Bolsas
    public List<Bolsa> getBolsas() { 
        if (bolsas == null) {
            bolsas = new ArrayList<>();
        }
        return bolsas; 
    }
    public void setBolsas(List<Bolsa> bolsas) { 
        this.bolsas = bolsas != null ? bolsas : new ArrayList<>(); 
    }

    public void addBolsa(Bolsa bolsa) { 
        if (this.bolsas == null) {
            this.bolsas = new ArrayList<>();
        }
        this.bolsas.add(bolsa); 
    }
    public void removeBolsa(Bolsa bolsa) { 
        if (this.bolsas != null) {
            this.bolsas.remove(bolsa); 
        }
    }

    // Cálculos
    public double getValorTotalRendimentos() {
        double total = 0.0;
        if (rendimentos != null) {
            for (Rendimento rendimento : rendimentos) {
                if (rendimento != null) {
                    total += rendimento.getValor();
                }
            }
        }
        return total;
    }

    public double getValorAlocadoBolsas() {
        double total = 0.0;
        if (bolsas != null) {
            for (Bolsa bolsa : bolsas) {
                if (bolsa != null) {
                    total += bolsa.getValor();
                }
            }
        }
        return total;
    }

    public double getValorGastoBolsas() {
        double total = 0.0;
        if (bolsas != null) {
            for (Bolsa bolsa : bolsas) {
                if (bolsa != null) {
                    total += bolsa.getValorTotalDespesas();
                }
            }
        }
        return total;
    }

    public double getValorRestante() {
        return getValorTotalRendimentos() - getValorGastoBolsas();
    }

    public double getValorRestantePercentagem() {
        return (getValorRestante() / getValorTotalRendimentos()) * 100;
    }

    // Mês
    public int getMes() { return mes; }

    public void setMes(int mes) {
        if (mes >= 1 && mes <= 12) {
            this.mes = mes;
        } else {
            throw new IllegalArgumentException("O mês deve estar entre 1 e 12.");
        }
    }

    // Ano
    public int getAno() { return ano;}

    public void setAno(int ano) { this.ano = ano; }

    // Familia_id
    public int getFamilia_id() { return id_familia; }

    public void setFamilia_id(int familia_id) { this.id_familia = familia_id; }

    // Created_at
    public int getCreated_at() { return created_at; }
    public void setCreated_at(int created_at) { this.created_at = created_at; }

    // Updated_at
    public int getUpdated_at() { return updated_at; }
    public void setUpdated_at(int updated_at) { this.updated_at = updated_at; }

    // Deleted_at
    public int getDeleted_at() { return deleted_at; }
    public void setDeleted_at(int deleted_at) { this.deleted_at = deleted_at; }
}
