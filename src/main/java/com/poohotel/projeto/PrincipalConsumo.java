package com.poohotel.projeto;

import com.poohotel.projeto.annotation.Autowired;
import com.poohotel.projeto.exception.CheckInNaoRealizadoException;
import com.poohotel.projeto.exception.EntidadeNaoEncontradaException;
import com.poohotel.projeto.exception.HospedagemJaFechadaException;
import com.poohotel.projeto.exception.QuantidadeInvalidaException;
import com.poohotel.projeto.model.Consumo;
import com.poohotel.projeto.model.Hospedagem;
import com.poohotel.projeto.model.Produto;
import com.poohotel.projeto.service.ConsumoService;
import com.poohotel.projeto.service.HospedagemService;
import com.poohotel.projeto.service.ProdutoService;
import corejava.Console;

import java.util.ArrayList;
import java.util.List;

public class PrincipalConsumo {

    @Autowired
    private ConsumoService consumoService;
    @Autowired
    private HospedagemService hospedagemService;
    @Autowired
    private ProdutoService produtoService;

    public void principal() {
        boolean continua = true;
        while (continua) {
            System.out.println('\n' + "========================================================");
            System.out.println('\n' + "O que você deseja fazer?");
            System.out.println('\n' + "1. Cadastrar um consumo");
            System.out.println("2. Remover um consumo");
            System.out.println("3. Listar relação de consumos");
            System.out.println("4. Listar todos os consumos de uma hospedagem");
            System.out.println("5. Voltar");

            int opcao = Console.readInt('\n' + "Digite um número entre 1 e 5:");

            switch (opcao) {
                case 1 -> {
                    String cpf = Console.readLine('\n' + "Digite o CPF do cliente: ");
                    try {
                        // filtra só as hospedagens em aberto que já fizeram check-in
                        List<Hospedagem> emAberto = new ArrayList<>();
                        for (Hospedagem h : hospedagemService.recuperarHospedagensEmAbertoPorCliente(cpf)) {
                            if (h.getDataHoraEntradaReal() != null) {
                                emAberto.add(h);
                            }
                        }
                        if (emAberto.isEmpty()) {
                            System.out.println('\n' + "Este cliente não possui hospedagens em aberto com check-in realizado.");
                        } else if (produtoService.vazio()) {
                            System.out.println('\n' + "Não há produtos cadastrados.");
                        } else {
                            System.out.println('\n' + "Hospedagens em aberto:");
                            for (Hospedagem h : emAberto) {
                                System.out.println(h);
                            }
                            int idHospedagem = Console.readInt('\n' + "Informe o id da hospedagem: ");
                            Hospedagem hospedagem = null;
                            for (Hospedagem h : emAberto) {
                                if (h.getId() == idHospedagem) {
                                    hospedagem = h;
                                    break;
                                }
                            }
                            if (hospedagem == null) {
                                System.out.println('\n' + "Hospedagem em aberto não encontrada para este cliente.");
                            } else {
                                System.out.println('\n' + "Produtos disponíveis:");
                                for (Produto p : produtoService.recuperarTodos()) {
                                    System.out.println(p);
                                }
                                int idProduto = Console.readInt('\n' + "Informe o id do produto consumido: ");
                                Produto produto = produtoService.recuperar(idProduto);

                                int quantidade = lerQuantidade();

                                Consumo consumo = new Consumo(quantidade, hospedagem, produto);
                                Consumo umConsumo = consumoService.cadastrar(consumo);
                                System.out.println('\n' + "Consumo com id = " + umConsumo.getId() +
                                    " cadastrado com sucesso!");
                            }
                        }
                    } catch (EntidadeNaoEncontradaException | HospedagemJaFechadaException |
                             QuantidadeInvalidaException | CheckInNaoRealizadoException e) {
                        System.out.println('\n' + e.getMessage());
                    }
                }
                case 2 -> {
                    int idConsumo = Console.readInt('\n' + "Informe o id do consumo: ");
                    try {
                        consumoService.remover(idConsumo);
                        System.out.println('\n' + "Consumo com id = " + idConsumo + " removido com sucesso.");
                    } catch (EntidadeNaoEncontradaException | HospedagemJaFechadaException e) {
                        System.out.println('\n' + e.getMessage());
                    }
                }
                case 3 -> {
                    if (consumoService.vazio()) {
                        System.out.println('\n' + "Não há consumos cadastrados.");
                    } else {
                        for (Consumo consumo : consumoService.recuperarTodos()) {
                            System.out.println(consumo);
                        }
                    }
                }
                case 4 -> {
                    int idHospedagem = Console.readInt('\n' + "Informe o id da hospedagem: ");
                    try {
                        List<Consumo> consumos = consumoService.recuperarConsumosDeUmaHospedagem(idHospedagem);
                        if (consumos.isEmpty()) {
                            System.out.println('\n' + "Esta hospedagem não possui consumos.");
                        } else {
                            for (Consumo consumo : consumos) {
                                System.out.println(consumo);
                            }
                        }
                    } catch (EntidadeNaoEncontradaException e) {
                        System.out.println('\n' + e.getMessage());
                    }
                }
                case 5 -> continua = false;
                default -> System.out.println('\n' + "Opção inválida!");
            }
        }
    }

    // Enter direto usa 1 como quantidade padrão
    private int lerQuantidade() {
        while (true) {
            String texto = Console.readLine("Digite a quantidade consumida (Enter para 1): ");
            if (texto == null || texto.trim().isEmpty()) {
                return 1;
            }
            try {
                return Integer.parseInt(texto.trim());
            } catch (NumberFormatException e) {
                System.out.println("Quantidade inválida. Digite um número inteiro.");
            }
        }
    }
}
