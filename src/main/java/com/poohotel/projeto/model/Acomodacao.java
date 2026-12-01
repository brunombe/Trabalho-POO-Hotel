package com.poohotel.projeto.model;

import com.poohotel.projeto.annotation.Id;
import com.poohotel.projeto.util.Util;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Acomodacao implements Serializable {
    @Id
    private int id;
    private int numeroQuarto;
    private double precoDaDiaria;
    private List<Hospedagem> hospedagens;

    public Acomodacao(int numeroQuarto, double precoDaDiaria) {
        this.numeroQuarto = numeroQuarto;
        this.precoDaDiaria = precoDaDiaria;
        this.hospedagens = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    private void setId(int id) {
        this.id = id;
    }

    public int getNumeroQuarto() {
        return numeroQuarto;
    }

    public void setNumeroQuarto(int numeroQuarto) {
        this.numeroQuarto = numeroQuarto;
    }

    public double getPrecoDaDiaria() {
        return precoDaDiaria;
    }

    public void setPrecoDaDiaria(double precoDaDiaria) {
        this.precoDaDiaria = precoDaDiaria;
    }

    public List<Hospedagem> getHospedagens() {
        return hospedagens;
    }

    public void setHospedagens(List<Hospedagem> hospedagens) {
        this.hospedagens = hospedagens;
    }

    @Override
    public String toString() {
        return "Id = " + id +
               "  Nº Quarto = " + numeroQuarto +
               "  Preço da diária = " + Util.formatarMoeda(precoDaDiaria);
    }
}
