package com.poohotel.projeto.service;

import com.poohotel.projeto.annotation.Autowired;
import com.poohotel.projeto.dao.ClienteDao;
import com.poohotel.projeto.dao.HospedagemDao;
import com.poohotel.projeto.exception.*;
import com.poohotel.projeto.model.Acomodacao;
import com.poohotel.projeto.model.Cliente;
import com.poohotel.projeto.model.Hospedagem;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HospedagemService {

    @Autowired
    private HospedagemDao hospedagemDao;
    @Autowired
    private ClienteDao clienteDao;
    @Autowired
    private AcomodacaoService acomodacaoService;

    public Hospedagem cadastrar(Hospedagem hospedagem) {
        LocalDateTime entrada = hospedagem.getDataHoraEntradaPrevista();
        LocalDateTime saida = hospedagem.getDataHoraSaidaPrevista();

        if (!saida.isAfter(entrada)) {
            throw new DataInvalidaException(
                "A data/hora de saída prevista deve ser posterior à entrada prevista.");
        }

        Acomodacao acomodacao = hospedagem.getAcomodacao();
        if (!acomodacaoService.estaDisponivel(acomodacao, entrada, saida)) {
            throw new AcomodacaoIndisponivelException(
                "O quarto nº " + acomodacao.getNumeroQuarto() +
                    " não está disponível no período informado.");
        }

        hospedagem.setPrecoDaDiaria(acomodacao.getPrecoDaDiaria());
        hospedagemDao.cadastrar(hospedagem);

        hospedagem.getCliente().getHospedagens().add(hospedagem);
        acomodacao.getHospedagens().add(hospedagem);

        return hospedagem;
    }

    public Hospedagem fazerCheckIn(int idHospedagem, LocalDateTime dataHoraEntradaReal) {
        Hospedagem hospedagem = recuperar(idHospedagem);
        if (!hospedagem.estaEmAberto()) {
            throw new HospedagemJaFechadaException(
                "A hospedagem com id = " + idHospedagem + " já foi fechada.");
        }
        if (hospedagem.getDataHoraEntradaReal() != null) {
            throw new CheckInJaRealizadoException(
                "O check-in da hospedagem com id = " + idHospedagem + " já foi realizado.");
        }
        hospedagem.setDataHoraEntradaReal(dataHoraEntradaReal);
        return hospedagem;
    }

    public Hospedagem remover(int id) {
        Hospedagem hospedagem = recuperar(id);
        if (!hospedagem.getConsumos().isEmpty() || hospedagem.getFatura() != null) {
            throw new HospedagemComConsumosOuFaturaException(
                "A hospedagem com id = " + id +
                    " não pode ser removida pois possui consumos ou fatura.");
        }
        if (hospedagem.getDataHoraEntradaReal() != null) {
            throw new CheckInJaRealizadoException(
                "A hospedagem com id = " + id +
                    " não pode ser removida pois o check-in já foi realizado.");
        }
        hospedagem.getCliente().getHospedagens().remove(hospedagem);
        hospedagem.getAcomodacao().getHospedagens().remove(hospedagem);
        return hospedagemDao.remover(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Hospedagem com id = " + id + " não encontrada."));
    }

    public Hospedagem recuperar(int id) {
        return hospedagemDao.recuperar(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Hospedagem com id = " + id + " não encontrada."));
    }

    public List<Hospedagem> recuperarHospedagensPorCliente(String cpf) {
        Cliente cliente = clienteDao.recuperarPorCpf(cpf)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Cliente com CPF = " + cpf + " não encontrado."));
        return cliente.getHospedagens();
    }

    public List<Hospedagem> recuperarHospedagensEmAbertoPorCliente(String cpf) {
        List<Hospedagem> emAberto = new ArrayList<>();
        for (Hospedagem h : recuperarHospedagensPorCliente(cpf)) {
            if (h.estaEmAberto()) {
                emAberto.add(h);
            }
        }
        return emAberto;
    }

    public List<Hospedagem> recuperarTodos() {
        return hospedagemDao.recuperarTodos();
    }

    public boolean vazio() {
        return hospedagemDao.vazio();
    }
}
