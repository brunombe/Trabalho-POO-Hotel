package com.poohotel.projeto.service;

import com.poohotel.projeto.annotation.Autowired;
import com.poohotel.projeto.dao.FaturaDao;
import com.poohotel.projeto.dao.HospedagemDao;
import com.poohotel.projeto.exception.CheckInNaoRealizadoException;
import com.poohotel.projeto.exception.DataInvalidaException;
import com.poohotel.projeto.exception.EntidadeNaoEncontradaException;
import com.poohotel.projeto.exception.HospedagemJaFechadaException;
import com.poohotel.projeto.model.Consumo;
import com.poohotel.projeto.model.Fatura;
import com.poohotel.projeto.model.Hospedagem;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class FaturaService {

    @Autowired
    private FaturaDao faturaDao;
    @Autowired
    private HospedagemDao hospedagemDao;

    public Fatura fecharConta(int idHospedagem, LocalDateTime dataHoraSaidaReal) {
        Hospedagem hospedagem = hospedagemDao.recuperar(idHospedagem)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Hospedagem com id = " + idHospedagem + " não encontrada."));

        if (!hospedagem.estaEmAberto()) {
            throw new HospedagemJaFechadaException(
                "A hospedagem com id = " + idHospedagem + " já possui conta fechada.");
        }
        if (hospedagem.getDataHoraEntradaReal() == null) {
            throw new CheckInNaoRealizadoException(
                "Não é possível fechar a conta antes de realizar o check-in.");
        }
        if (dataHoraSaidaReal.isBefore(hospedagem.getDataHoraEntradaReal())) {
            throw new DataInvalidaException(
                "A data/hora de saída real não pode ser anterior à entrada real.");
        }

        hospedagem.setDataHoraSaidaReal(dataHoraSaidaReal);

        long dias = ChronoUnit.DAYS.between(
            hospedagem.getDataHoraEntradaPrevista().toLocalDate(),
            hospedagem.getDataHoraSaidaPrevista().toLocalDate()
        );
        if (dias < 1) {
            dias = 1;
        }

        double valorHospedagem = dias * hospedagem.getPrecoDaDiaria();

        double valorConsumos = 0;
        for (Consumo consumo : hospedagem.getConsumos()) {
            valorConsumos += consumo.getPreco() * consumo.getQuantidade();
        }

        double valorTotal = valorHospedagem + valorConsumos;

        Fatura fatura = new Fatura(valorTotal, dataHoraSaidaReal, hospedagem);
        faturaDao.cadastrar(fatura);
        hospedagem.setFatura(fatura);

        return fatura;
    }

    public Fatura recuperar(int id) {
        return faturaDao.recuperar(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Fatura com id = " + id + " não encontrada."));
    }

    public List<Fatura> recuperarTodos() {
        return faturaDao.recuperarTodos();
    }

    public boolean vazio() {
        return faturaDao.vazio();
    }
}
