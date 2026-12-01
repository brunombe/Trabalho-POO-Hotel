package com.poohotel.projeto;

import com.poohotel.projeto.annotation.Autowired;
import com.poohotel.projeto.exception.*;
import com.poohotel.projeto.model.Acomodacao;
import com.poohotel.projeto.model.Cliente;
import com.poohotel.projeto.model.Hospedagem;
import com.poohotel.projeto.service.AcomodacaoService;
import com.poohotel.projeto.service.ClienteService;
import com.poohotel.projeto.service.HospedagemService;
import com.poohotel.projeto.util.Util;
import corejava.Console;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PrincipalHospedagem {

    @Autowired
    private HospedagemService hospedagemService;
    @Autowired
    private ClienteService clienteService;
    @Autowired
    private AcomodacaoService acomodacaoService;

    public void principal() {
        String cpf;
        Cliente cliente;
        Hospedagem umaHospedagem;

        boolean continua = true;
        while (continua) {
            System.out.println('\n' + "========================================================");
            System.out.println('\n' + "O que você deseja fazer?");
            System.out.println('\n' + "1. Cadastrar uma hospedagem (Reserva)");
            System.out.println("2. Realizar check-in");
            System.out.println("3. Remover uma hospedagem");
            System.out.println("4. Listar relação de hospedagens");
            System.out.println("5. Listar todas as hospedagens de um cliente");
            System.out.println("6. Listar hospedagens em aberto de um cliente");
            System.out.println("7. Voltar");

            int opcao = Console.readInt('\n' + "Digite um número entre 1 e 7:");

            switch (opcao) {
                case 1 -> {
                    cpf = Console.readLine('\n' + "Digite o CPF do cliente: ");
                    try {
                        try {
                            cliente = clienteService.recuperarPorCpf(cpf);
                            System.out.println("Cliente encontrado: " + cliente.getNome());
                        } catch (EntidadeNaoEncontradaException e) {
                            System.out.println("Cliente não encontrado. Vamos cadastrá-lo primeiro:");
                            String nome = Console.readLine("Digite o nome do cliente: ");
                            String endereco = Console.readLine("Digite o endereço do cliente: ");
                            cliente = clienteService.cadastrar(new Cliente(nome, cpf, endereco));
                            System.out.println("Cliente cadastrado com id = " + cliente.getId());
                        }

                        LocalDateTime entradaPrevista = Util.lerDataHora("Digite a data e hora de entrada prevista");
                        LocalDateTime saidaPrevista = Util.lerDataHora("Digite a data e hora de saída prevista");

                        List<Acomodacao> disponiveis =
                            acomodacaoService.recuperarAcomodacoesDisponiveis(entradaPrevista, saidaPrevista);
                        if (disponiveis.isEmpty()) {
                            System.out.println('\n' + "Não há acomodações disponíveis para este período.");
                        } else {
                            System.out.println('\n' + "Acomodações disponíveis:");
                            for (Acomodacao a : disponiveis) {
                                System.out.println(a);
                            }
                            int numeroQuarto = Console.readInt('\n' + "Digite o número do quarto desejado: ");
                            Acomodacao acomodacao = acomodacaoService.recuperarPorNumeroQuarto(numeroQuarto);

                            umaHospedagem = new Hospedagem(entradaPrevista, saidaPrevista, cliente, acomodacao);
                            hospedagemService.cadastrar(umaHospedagem);
                            System.out.println('\n' + "Hospedagem (reserva) com id = " +
                                umaHospedagem.getId() + " cadastrada com sucesso!");
                        }
                    } catch (DataInvalidaException | EntidadeNaoEncontradaException |
                             AcomodacaoIndisponivelException | CpfDuplicadoException e) {
                        System.out.println('\n' + e.getMessage());
                    }
                }
                case 2 -> {
                    cpf = Console.readLine('\n' + "Digite o CPF do cliente: ");
                    try {
                        List<Hospedagem> aguardandoCheckIn = new ArrayList<>();
                        for (Hospedagem h : hospedagemService.recuperarHospedagensEmAbertoPorCliente(cpf)) {
                            if (h.getDataHoraEntradaReal() == null) {
                                aguardandoCheckIn.add(h);
                            }
                        }
                        if (aguardandoCheckIn.isEmpty()) {
                            System.out.println('\n' + "Este cliente não possui hospedagens aguardando check-in.");
                        } else {
                            System.out.println('\n' + "Hospedagens aguardando check-in:");
                            for (Hospedagem h : aguardandoCheckIn) {
                                System.out.println(h);
                            }
                            int idHospedagem = Console.readInt('\n' + "Informe o id da hospedagem para check-in: ");
                            Hospedagem escolhida = null;
                            for (Hospedagem h : aguardandoCheckIn) {
                                if (h.getId() == idHospedagem) {
                                    escolhida = h;
                                    break;
                                }
                            }
                            if (escolhida == null) {
                                System.out.println('\n' + "Hospedagem aguardando check-in não encontrada para este cliente.");
                            } else {
                                LocalDateTime dataHoraEntradaReal =
                                    Util.lerDataHoraOuAgora("Digite a data e hora de entrada real");
                                hospedagemService.fazerCheckIn(escolhida.getId(), dataHoraEntradaReal);
                                System.out.println('\n' + "Check-in realizado com sucesso!");
                            }
                        }
                    } catch (EntidadeNaoEncontradaException | HospedagemJaFechadaException |
                             CheckInJaRealizadoException e) {
                        System.out.println('\n' + e.getMessage());
                    }
                }
                case 3 -> {
                    int idHospedagem = Console.readInt('\n' + "Informe o id da hospedagem que deseja remover: ");
                    try {
                        hospedagemService.remover(idHospedagem);
                        System.out.println('\n' + "Hospedagem removida com sucesso!");
                    } catch (EntidadeNaoEncontradaException | HospedagemComConsumosOuFaturaException |
                             CheckInJaRealizadoException e) {
                        System.out.println('\n' + e.getMessage());
                    }
                }
                case 4 -> {
                    if (hospedagemService.vazio()) {
                        System.out.println('\n' + "Não há hospedagens cadastradas.");
                    } else {
                        for (Hospedagem hospedagem : hospedagemService.recuperarTodos()) {
                            System.out.println(hospedagem);
                        }
                    }
                }
                case 5 -> {
                    cpf = Console.readLine('\n' + "Digite o CPF do cliente: ");
                    try {
                        List<Hospedagem> hospedagens = hospedagemService.recuperarHospedagensPorCliente(cpf);
                        if (hospedagens.isEmpty()) {
                            System.out.println('\n' + "Este cliente não possui hospedagens.");
                        } else {
                            for (Hospedagem hospedagem : hospedagens) {
                                System.out.println(hospedagem);
                            }
                        }
                    } catch (EntidadeNaoEncontradaException e) {
                        System.out.println('\n' + e.getMessage());
                    }
                }
                case 6 -> {
                    cpf = Console.readLine('\n' + "Digite o CPF do cliente: ");
                    try {
                        List<Hospedagem> emAberto = hospedagemService.recuperarHospedagensEmAbertoPorCliente(cpf);
                        if (emAberto.isEmpty()) {
                            System.out.println('\n' + "Este cliente não possui hospedagens em aberto.");
                        } else {
                            for (Hospedagem hospedagem : emAberto) {
                                System.out.println(hospedagem);
                            }
                        }
                    } catch (EntidadeNaoEncontradaException e) {
                        System.out.println('\n' + e.getMessage());
                    }
                }
                case 7 -> continua = false;
                default -> System.out.println('\n' + "Opção inválida!");
            }
        }
    }
}
