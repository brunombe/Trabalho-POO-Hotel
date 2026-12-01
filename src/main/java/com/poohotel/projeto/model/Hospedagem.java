package com.poohotel.projeto.model;

import com.poohotel.projeto.annotation.Id;
import com.poohotel.projeto.util.Util;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Hospedagem implements Serializable {
    @Id
    private int id;
    private LocalDateTime dataHoraEntradaPrevista;
    private LocalDateTime dataHoraSaidaPrevista;
    private double precoDaDiaria;
    private LocalDateTime dataHoraEntradaReal;
    private LocalDateTime dataHoraSaidaReal;
    private Cliente cliente;
    private Acomodacao acomodacao;
    private List<Consumo> consumos;
    private Fatura fatura;

    public Hospedagem(LocalDateTime dataHoraEntradaPrevista,
                      LocalDateTime dataHoraSaidaPrevista,
                      Cliente cliente,
                      Acomodacao acomodacao) {
        this.dataHoraEntradaPrevista = dataHoraEntradaPrevista;
        this.dataHoraSaidaPrevista = dataHoraSaidaPrevista;
        this.cliente = cliente;
        this.acomodacao = acomodacao;
        this.precoDaDiaria = acomodacao != null ? acomodacao.getPrecoDaDiaria() : 0;
        this.dataHoraEntradaReal = null;
        this.dataHoraSaidaReal = null;
        this.consumos = new ArrayList<>();
        this.fatura = null;
    }

    public int getId() {
        return id;
    }

    private void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getDataHoraEntradaPrevista() {
        return dataHoraEntradaPrevista;
    }

    public void setDataHoraEntradaPrevista(LocalDateTime dataHoraEntradaPrevista) {
        this.dataHoraEntradaPrevista = dataHoraEntradaPrevista;
    }

    public LocalDateTime getDataHoraSaidaPrevista() {
        return dataHoraSaidaPrevista;
    }

    public void setDataHoraSaidaPrevista(LocalDateTime dataHoraSaidaPrevista) {
        this.dataHoraSaidaPrevista = dataHoraSaidaPrevista;
    }

    public double getPrecoDaDiaria() {
        return precoDaDiaria;
    }

    public void setPrecoDaDiaria(double precoDaDiaria) {
        this.precoDaDiaria = precoDaDiaria;
    }

    public LocalDateTime getDataHoraEntradaReal() {
        return dataHoraEntradaReal;
    }

    public void setDataHoraEntradaReal(LocalDateTime dataHoraEntradaReal) {
        this.dataHoraEntradaReal = dataHoraEntradaReal;
    }

    public LocalDateTime getDataHoraSaidaReal() {
        return dataHoraSaidaReal;
    }

    public void setDataHoraSaidaReal(LocalDateTime dataHoraSaidaReal) {
        this.dataHoraSaidaReal = dataHoraSaidaReal;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Acomodacao getAcomodacao() {
        return acomodacao;
    }

    public void setAcomodacao(Acomodacao acomodacao) {
        this.acomodacao = acomodacao;
    }

    public List<Consumo> getConsumos() {
        return consumos;
    }

    public void setConsumos(List<Consumo> consumos) {
        this.consumos = consumos;
    }

    public Fatura getFatura() {
        return fatura;
    }

    public void setFatura(Fatura fatura) {
        this.fatura = fatura;
    }

    public boolean estaEmAberto() {
        return fatura == null && dataHoraSaidaReal == null;
    }

    @Override
    public String toString() {
        return "Id = " + id +
               "  Cliente = " + cliente.getNome() + " (CPF: " + cliente.getCpf() + ")" +
               "  Quarto = " + acomodacao.getNumeroQuarto() +
               "  Entrada prevista = " + Util.formatarDataHora(dataHoraEntradaPrevista) +
               "  Saída prevista = " + Util.formatarDataHora(dataHoraSaidaPrevista) +
               "  Entrada real = " + Util.formatarDataHora(dataHoraEntradaReal) +
               "  Saída real = " + Util.formatarDataHora(dataHoraSaidaReal) +
               "  Diária = " + Util.formatarMoeda(precoDaDiaria);
    }
}
