package com.poohotel.projeto.dao.impl;

import com.poohotel.projeto.dao.ClienteDao;
import com.poohotel.projeto.model.Cliente;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class ClienteDaoImpl extends DaoGenericoImpl<Cliente> implements ClienteDao {

    @Override
    public Optional<Cliente> recuperarPorCpf(String cpf) {
        return map.values()
                  .stream()
                  .filter(cliente -> Objects.equals(cliente.getCpf(), cpf))
                  .findFirst();
    }

    @Override
    public List<Cliente> recuperarClientesOrdenadosPorNome() {
        return map.values()
                  .stream()
                  .sorted(Comparator.comparing(Cliente::getNome))
                  .toList();
    }
}
