package com.poohotel.projeto.service;

import com.poohotel.projeto.annotation.Autowired;
import com.poohotel.projeto.dao.ClienteDao;
import com.poohotel.projeto.exception.ClienteComHospedagensException;
import com.poohotel.projeto.exception.CpfDuplicadoException;
import com.poohotel.projeto.exception.EntidadeNaoEncontradaException;
import com.poohotel.projeto.model.Cliente;

import java.util.List;
import java.util.Optional;

public class ClienteService {

    @Autowired
    private ClienteDao clienteDao;

    public Cliente cadastrar(Cliente cliente) {
        Optional<Cliente> existente = clienteDao.recuperarPorCpf(cliente.getCpf());
        if (existente.isPresent()) {
            throw new CpfDuplicadoException(
                "Já existe um cliente cadastrado com o CPF " + cliente.getCpf() + ".");
        }
        return clienteDao.cadastrar(cliente);
    }

    public Cliente alterarCpf(int id, String novoCpf) {
        Cliente cliente = recuperar(id);
        Optional<Cliente> existente = clienteDao.recuperarPorCpf(novoCpf);
        if (existente.isPresent() && existente.get().getId() != id) {
            throw new CpfDuplicadoException(
                "Já existe outro cliente cadastrado com o CPF " + novoCpf + ".");
        }
        cliente.setCpf(novoCpf);
        return cliente;
    }

    public Cliente remover(int id) {
        Cliente cliente = recuperar(id);
        if (cliente.getHospedagens().isEmpty()) {
            return clienteDao.remover(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException(
                    "Cliente com id = " + id + " não encontrado."));
        } else {
            throw new ClienteComHospedagensException(
                "O cliente com id = " + id +
                    " não pode ser removido pois possui hospedagens.");
        }
    }

    public Cliente recuperar(int id) {
        return clienteDao.recuperar(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Cliente com id = " + id + " não encontrado."));
    }

    public Cliente recuperarPorCpf(String cpf) {
        return clienteDao.recuperarPorCpf(cpf)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Cliente com CPF = " + cpf + " não encontrado."));
    }

    public List<Cliente> recuperarTodos() {
        return clienteDao.recuperarTodos();
    }

    public List<Cliente> recuperarClientesOrdenadosPorNome() {
        return clienteDao.recuperarClientesOrdenadosPorNome();
    }

    public boolean vazio() {
        return clienteDao.vazio();
    }
}
