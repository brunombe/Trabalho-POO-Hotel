package com.poohotel.projeto.service;

import com.poohotel.projeto.annotation.Autowired;
import com.poohotel.projeto.dao.ConsumoDao;
import com.poohotel.projeto.dao.HospedagemDao;
import com.poohotel.projeto.exception.CheckInNaoRealizadoException;
import com.poohotel.projeto.exception.EntidadeNaoEncontradaException;
import com.poohotel.projeto.exception.HospedagemJaFechadaException;
import com.poohotel.projeto.exception.QuantidadeInvalidaException;
import com.poohotel.projeto.model.Consumo;
import com.poohotel.projeto.model.Hospedagem;

import java.time.LocalDateTime;
import java.util.List;

public class ConsumoService {

    @Autowired
    private ConsumoDao consumoDao;
    @Autowired
    private HospedagemDao hospedagemDao;

    public Consumo cadastrar(Consumo consumo) {
        if (consumo.getQuantidade() < 1) {
            throw new QuantidadeInvalidaException(
                "A quantidade consumida deve ser maior ou igual a 1.");
        }
        Hospedagem hospedagem = consumo.getHospedagem();
        if (!hospedagem.estaEmAberto()) {
            throw new HospedagemJaFechadaException(
                "Não é possível registrar consumo em uma hospedagem já fechada.");
        }
        if (hospedagem.getDataHoraEntradaReal() == null) {
            throw new CheckInNaoRealizadoException(
                "Não é possível registrar consumo antes do check-in da hospedagem.");
        }

        consumo.setDataHora(LocalDateTime.now());
        consumo.setPreco(consumo.getProduto().getPreco());
        consumoDao.cadastrar(consumo);

        hospedagem.getConsumos().add(consumo);
        consumo.getProduto().getConsumos().add(consumo);

        return consumo;
    }

    public Consumo remover(int id) {
        Consumo consumo = recuperar(id);
        if (!consumo.getHospedagem().estaEmAberto()) {
            throw new HospedagemJaFechadaException(
                "Não é possível remover consumo de uma hospedagem já fechada.");
        }
        consumo.getHospedagem().getConsumos().remove(consumo);
        consumo.getProduto().getConsumos().remove(consumo);
        return consumoDao.remover(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Consumo com id = " + id + " não encontrado."));
    }

    public Consumo recuperar(int id) {
        return consumoDao.recuperar(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Consumo com id = " + id + " não encontrado."));
    }

    public List<Consumo> recuperarConsumosDeUmaHospedagem(int idHospedagem) {
        Hospedagem hospedagem = hospedagemDao.recuperar(idHospedagem)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Hospedagem com id = " + idHospedagem + " não encontrada."));
        return hospedagem.getConsumos();
    }

    public List<Consumo> recuperarTodos() {
        return consumoDao.recuperarTodos();
    }

    public boolean vazio() {
        return consumoDao.vazio();
    }
}
