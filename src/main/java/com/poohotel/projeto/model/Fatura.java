package com.poohotel.projeto.model;

import com.poohotel.projeto.annotation.Id;
import com.poohotel.projeto.util.Util;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Fatura implements Serializable {
    @Id
    private int id;
    private double valorPago;
    private LocalDateTime dataPagto;
    private Hospedagem hospedagem;

    public Fatura(double valorPago, LocalDateTime dataPagto, Hospedagem hospedagem) {
        this.valorPago = valorPago;
        this.dataPagto = dataPagto;
        this.hospedagem = hospedagem;
    }

    public int getId() {
        return id;
    }

    private void setId(int id) {
        this.id = id;
    }

    public double getValorPago() {
        return valorPago;
    }

    public void setValorPago(double valorPago) {
        this.valorPago = valorPago;
    }

    public LocalDateTime getDataPagto() {
        return dataPagto;
    }

    public void setDataPagto(LocalDateTime dataPagto) {
        this.dataPagto = dataPagto;
    }

    public Hospedagem getHospedagem() {
        return hospedagem;
    }

    public void setHospedagem(Hospedagem hospedagem) {
        this.hospedagem = hospedagem;
    }

    @Override
    public String toString() {
        return "Id = " + id +
               "  Hospedagem = " + hospedagem.getId() +
               "  Quarto = " + hospedagem.getAcomodacao().getNumeroQuarto() +
               "  Cliente = " + hospedagem.getCliente().getNome() +
               "  Valor pago = " + Util.formatarMoeda(valorPago) +
               "  Data pagamento = " + Util.formatarDataHora(dataPagto);
    }
}
