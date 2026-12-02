package com.poohotel.projeto.model;

import com.poohotel.projeto.annotation.Id;
import com.poohotel.projeto.util.Util;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Consumo implements Serializable {
    @Id
    private int id;
    private LocalDateTime dataHora;
    private double preco;
    private int quantidade;
    private Hospedagem hospedagem;
    private Produto produto;

    public Consumo(int quantidade, Hospedagem hospedagem, Produto produto) {
        this.quantidade = quantidade;
        this.hospedagem = hospedagem;
        this.produto = produto;
        // já puxa o preço e a hora atuais na criação
        this.dataHora = LocalDateTime.now();
        this.preco = produto != null ? produto.getPreco() : 0;
    }

    public int getId() {
        return id;
    }

    private void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public Hospedagem getHospedagem() {
        return hospedagem;
    }

    public void setHospedagem(Hospedagem hospedagem) {
        this.hospedagem = hospedagem;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    @Override
    public String toString() {
        return "Id = " + id +
               "  Produto = " + produto.getNome() +
               "  Quantidade = " + quantidade +
               "  Preço unitário = " + Util.formatarMoeda(preco) +
               "  Subtotal = " + Util.formatarMoeda(preco * quantidade) +
               "  Data/Hora = " + Util.formatarDataHora(dataHora);
    }
}
