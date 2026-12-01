package com.poohotel.projeto.service;

import com.poohotel.projeto.annotation.Autowired;
import com.poohotel.projeto.dao.AcomodacaoDao;
import com.poohotel.projeto.exception.AcomodacaoComHospedagensException;
import com.poohotel.projeto.exception.DataInvalidaException;
import com.poohotel.projeto.exception.EntidadeNaoEncontradaException;
import com.poohotel.projeto.exception.NumeroDeQuartoDuplicadoException;
import com.poohotel.projeto.model.Acomodacao;
import com.poohotel.projeto.model.Hospedagem;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AcomodacaoService {

    @Autowired
    private AcomodacaoDao acomodacaoDao;

    public Acomodacao cadastrar(Acomodacao acomodacao) {
        Optional<Acomodacao> existente = acomodacaoDao.recuperarPorNumeroQuarto(acomodacao.getNumeroQuarto());
        if (existente.isPresent()) {
            throw new NumeroDeQuartoDuplicadoException(
                "Já existe uma acomodação cadastrada com o quarto nº " +
                    acomodacao.getNumeroQuarto() + ".");
        }
        return acomodacaoDao.cadastrar(acomodacao);
    }

    public Acomodacao alterarNumeroQuarto(int id, int novoNumeroQuarto) {
        Acomodacao acomodacao = recuperar(id);
        Optional<Acomodacao> existente = acomodacaoDao.recuperarPorNumeroQuarto(novoNumeroQuarto);
        if (existente.isPresent() && existente.get().getId() != id) {
            throw new NumeroDeQuartoDuplicadoException(
                "Já existe outra acomodação com o quarto nº " + novoNumeroQuarto + ".");
        }
        acomodacao.setNumeroQuarto(novoNumeroQuarto);
        return acomodacao;
    }

    public Acomodacao remover(int id) {
        Acomodacao acomodacao = recuperar(id);
        if (acomodacao.getHospedagens().isEmpty()) {
            return acomodacaoDao.remover(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException(
                    "Acomodação com id = " + id + " não encontrada."));
        } else {
            throw new AcomodacaoComHospedagensException(
                "A acomodação com id = " + id +
                    " não pode ser removida pois possui hospedagens.");
        }
    }

    public Acomodacao recuperar(int id) {
        return acomodacaoDao.recuperar(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Acomodação com id = " + id + " não encontrada."));
    }

    public Acomodacao recuperarPorNumeroQuarto(int numeroQuarto) {
        return acomodacaoDao.recuperarPorNumeroQuarto(numeroQuarto)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Acomodação com quarto nº " + numeroQuarto + " não encontrada."));
    }

    public List<Acomodacao> recuperarAcomodacoesDisponiveis(LocalDateTime entradaPrevista,
                                                           LocalDateTime saidaPrevista) {
        if (!saidaPrevista.isAfter(entradaPrevista)) {
            throw new DataInvalidaException(
                "A data/hora de saída prevista deve ser posterior à entrada prevista.");
        }
        List<Acomodacao> disponiveis = new ArrayList<>();
        for (Acomodacao acomodacao : acomodacaoDao.recuperarAcomodacoesOrdenadasPorNumeroQuarto()) {
            if (estaDisponivel(acomodacao, entradaPrevista, saidaPrevista)) {
                disponiveis.add(acomodacao);
            }
        }
        return disponiveis;
    }

    public boolean estaDisponivel(Acomodacao acomodacao,
                                  LocalDateTime entradaPrevista,
                                  LocalDateTime saidaPrevista) {
        for (Hospedagem h : acomodacao.getHospedagens()) {
            LocalDateTime entradaExistente = h.getDataHoraEntradaPrevista();
            LocalDateTime saidaEfetiva = h.getDataHoraSaidaReal() != null
                ? h.getDataHoraSaidaReal()
                : h.getDataHoraSaidaPrevista();

            if (!saidaEfetiva.isAfter(entradaExistente)) {
                continue;
            }
            if (entradaPrevista.isBefore(saidaEfetiva) && saidaPrevista.isAfter(entradaExistente)) {
                return false;
            }
        }
        return true;
    }

    public List<Acomodacao> recuperarTodos() {
        return acomodacaoDao.recuperarTodos();
    }

    public List<Acomodacao> recuperarAcomodacoesOrdenadasPorNumeroQuarto() {
        return acomodacaoDao.recuperarAcomodacoesOrdenadasPorNumeroQuarto();
    }

    public boolean vazio() {
        return acomodacaoDao.vazio();
    }
}
