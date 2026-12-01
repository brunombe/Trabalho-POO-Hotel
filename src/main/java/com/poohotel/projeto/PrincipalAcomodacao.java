package com.poohotel.projeto;

import com.poohotel.projeto.annotation.Autowired;
import com.poohotel.projeto.exception.AcomodacaoComHospedagensException;
import com.poohotel.projeto.exception.DataInvalidaException;
import com.poohotel.projeto.exception.EntidadeNaoEncontradaException;
import com.poohotel.projeto.exception.NumeroDeQuartoDuplicadoException;
import com.poohotel.projeto.model.Acomodacao;
import com.poohotel.projeto.service.AcomodacaoService;
import com.poohotel.projeto.util.Util;
import corejava.Console;

import java.time.LocalDateTime;
import java.util.List;

public class PrincipalAcomodacao {

    @Autowired
    private AcomodacaoService acomodacaoService;

    public void principal() {
        int numeroQuarto;
        double precoDaDiaria;
        Acomodacao umaAcomodacao;

        boolean continua = true;
        while (continua) {
            System.out.println('\n' + "========================================================");
            System.out.println('\n' + "O que você deseja fazer?");
            System.out.println('\n' + "1. Cadastrar uma acomodação");
            System.out.println("2. Alterar uma acomodação");
            System.out.println("3. Remover uma acomodação");
            System.out.println("4. Listar relação de acomodações");
            System.out.println("5. Listar acomodações disponíveis em um período");
            System.out.println("6. Voltar");

            int opcao = Console.readInt('\n' + "Digite um número entre 1 e 6:");

            switch (opcao) {
                case 1 -> {
                    numeroQuarto = Console.readInt('\n' + "Digite o número do quarto: ");
                    precoDaDiaria = Console.readDouble("Digite o preço da diária: ");

                    Acomodacao acomodacao = new Acomodacao(numeroQuarto, precoDaDiaria);
                    try {
                        acomodacaoService.cadastrar(acomodacao);
                        System.out.println('\n' + "Acomodação cadastrada com sucesso! Id = " + acomodacao.getId());
                    } catch (NumeroDeQuartoDuplicadoException e) {
                        System.out.println('\n' + e.getMessage());
                    }
                }
                case 2 -> {
                    int id = Console.readInt('\n' + "Digite o id da acomodação que você deseja alterar: ");
                    try {
                        umaAcomodacao = acomodacaoService.recuperar(id);

                        System.out.println('\n' + "O que você deseja alterar?");
                        System.out.println('\n' + "1. Número do quarto");
                        System.out.println("2. Preço da diária");

                        int opcaoAlteracao = Console.readInt('\n' + "Digite 1 ou 2:");

                        switch (opcaoAlteracao) {
                            case 1 -> {
                                int novoNumeroQuarto = Console.readInt("Digite o novo número do quarto: ");
                                try {
                                    acomodacaoService.alterarNumeroQuarto(id, novoNumeroQuarto);
                                    System.out.println('\n' + "Alteração de número do quarto efetuada com sucesso!");
                                } catch (NumeroDeQuartoDuplicadoException e) {
                                    System.out.println('\n' + e.getMessage());
                                }
                            }
                            case 2 -> {
                                double novoPreco = Console.readDouble("Digite o novo preço da diária: ");
                                umaAcomodacao.setPrecoDaDiaria(novoPreco);
                                System.out.println('\n' + "Alteração de preço da diária efetuada com sucesso!");
                            }
                            default -> System.out.println('\n' + "Opção inválida!");
                        }
                    } catch (EntidadeNaoEncontradaException e) {
                        System.out.println('\n' + e.getMessage());
                    }
                }
                case 3 -> {
                    int id = Console.readInt('\n' + "Digite o id da acomodação que você deseja remover: ");
                    try {
                        acomodacaoService.remover(id);
                        System.out.println('\n' + "Acomodação removida com sucesso!");
                    } catch (EntidadeNaoEncontradaException | AcomodacaoComHospedagensException e) {
                        System.out.println('\n' + e.getMessage());
                    }
                }
                case 4 -> {
                    if (acomodacaoService.vazio()) {
                        System.out.println('\n' + "Não há acomodações cadastradas.");
                    } else {
                        for (Acomodacao acomodacao : acomodacaoService.recuperarAcomodacoesOrdenadasPorNumeroQuarto()) {
                            System.out.println(acomodacao);
                        }
                    }
                }
                case 5 -> {
                    LocalDateTime entrada = Util.lerDataHora('\n' + "Digite a data e hora de entrada prevista");
                    LocalDateTime saida = Util.lerDataHora("Digite a data e hora de saída prevista");
                    try {
                        List<Acomodacao> disponiveis =
                            acomodacaoService.recuperarAcomodacoesDisponiveis(entrada, saida);
                        if (disponiveis.isEmpty()) {
                            System.out.println('\n' + "Não há acomodações disponíveis neste período.");
                        } else {
                            System.out.println('\n' + "Acomodações disponíveis:");
                            for (Acomodacao acomodacao : disponiveis) {
                                System.out.println(acomodacao);
                            }
                        }
                    } catch (DataInvalidaException e) {
                        System.out.println('\n' + e.getMessage());
                    }
                }
                case 6 -> continua = false;
                default -> System.out.println('\n' + "Opção inválida!");
            }
        }
    }
}
