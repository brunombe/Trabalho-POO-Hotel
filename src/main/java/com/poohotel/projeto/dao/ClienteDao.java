package com.poohotel.projeto.dao;

import com.poohotel.projeto.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteDao extends DaoGenerico<Cliente> {
    Optional<Cliente> recuperarPorCpf(String cpf);
    List<Cliente> recuperarClientesOrdenadosPorNome();
}
