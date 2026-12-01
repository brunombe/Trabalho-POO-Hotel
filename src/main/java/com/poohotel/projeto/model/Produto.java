package com.poohotel.projeto.model;

import com.poohotel.projeto.annotation.Id;
import com.poohotel.projeto.util.Util;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Produto implements Serializable {
    @Id
    private int id;
    private String nome;
    private double preco;
    private List<Consumo> consumos;

    public Produto(String nome, double preco) {
        this.nome = nome;
        this.preco = preco;
        this.consumos = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    private void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public List<Consumo> getConsumos() {
        return consumos;
    }

    public void setConsumos(List<Consumo> consumos) {
        this.consumos = consumos;
    }

    @Override
    public String toString() {
        return "Id = " + id +
               "  Nome = " + nome +
               "  Preço = " + Util.formatarMoeda(preco);
    }
}
