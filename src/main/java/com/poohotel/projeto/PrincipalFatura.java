package com.poohotel.projeto;

import com.poohotel.projeto.annotation.Autowired;
import com.poohotel.projeto.exception.CheckInNaoRealizadoException;
import com.poohotel.projeto.exception.DataInvalidaException;
import com.poohotel.projeto.exception.EntidadeNaoEncontradaException;
import com.poohotel.projeto.exception.HospedagemJaFechadaException;
import com.poohotel.projeto.model.Cliente;
import com.poohotel.projeto.model.Fatura;
import com.poohotel.projeto.model.Hospedagem;
import com.poohotel.projeto.service.ClienteService;
import com.poohotel.projeto.service.FaturaService;
import com.poohotel.projeto.util.Util;
import corejava.Console;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PrincipalFatura {

    @Autowired
    private FaturaService faturaService;
    @Autowired
    private ClienteService clienteService;

    public void principal() {
        boolean continua = true;
        while (continua) {
            System.out.println('\n' + "========================================================");
            System.out.println('\n' + "O que você deseja fazer?");
            System.out.println('\n' + "1. Fechar conta (emitir fatura)");
            System.out.println("2. Listar relação de faturas");
            System.out.println("3. Voltar");

            int opcao = Console.readInt('\n' + "Digite um número entre 1 e 3:");

            switch (opcao) {
                case 1 -> {
                    String cpf = Console.readLine('\n' + "Digite o CPF do cliente: ");
                    try {
                        Cliente cliente = clienteService.recuperarPorCpf(cpf);
                        System.out.println("Cliente: " + cliente.getNome());

                        List<Hospedagem> emAberto = new ArrayList<>();
                        for (Hospedagem h : cliente.getHospedagens()) {
                            if (h.estaEmAberto() && h.getDataHoraEntradaReal() != null) {
                                emAberto.add(h);
                            }
                        }
                        if (emAberto.isEmpty()) {
                            System.out.println('\n' + "Este cliente não possui hospedagens em aberto com check-in realizado.");
                        } else {
                            System.out.println('\n' + "Hospedagens em aberto:");
                            for (Hospedagem h : emAberto) {
                                System.out.println(h);
                            }
                            int idHospedagem = Console.readInt('\n' +
                                "Digite o id da hospedagem que deseja fechar a conta: ");

                            Hospedagem escolhida = null;
                            for (Hospedagem h : emAberto) {
                                if (h.getId() == idHospedagem) {
                                    escolhida = h;
                                    break;
                                }
                            }
                            if (escolhida == null) {
                                System.out.println('\n' + "Hospedagem em aberto não encontrada para este cliente.");
                            } else {
                                LocalDateTime dataHoraSaidaReal =
                                    Util.lerDataHoraOuAgora("Digite a data e hora de saída real");
                                Fatura fatura = faturaService.fecharConta(escolhida.getId(), dataHoraSaidaReal);
                                System.out.println('\n' + "Conta fechada com sucesso! Fatura gerada:");
                                System.out.println(fatura);
                            }
                        }
                    } catch (EntidadeNaoEncontradaException | HospedagemJaFechadaException |
                             CheckInNaoRealizadoException | DataInvalidaException e) {
                        System.out.println('\n' + e.getMessage());
                    }
                }
                case 2 -> {
                    if (faturaService.vazio()) {
                        System.out.println('\n' + "Não há faturas emitidas.");
                    } else {
                        for (Fatura fatura : faturaService.recuperarTodos()) {
                            System.out.println(fatura);
                        }
                    }
                }
                case 3 -> continua = false;
                default -> System.out.println('\n' + "Opção inválida!");
            }
        }
    }
}
