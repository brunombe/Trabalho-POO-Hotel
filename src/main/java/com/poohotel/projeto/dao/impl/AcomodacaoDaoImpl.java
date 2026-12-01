package com.poohotel.projeto.dao.impl;

import com.poohotel.projeto.dao.AcomodacaoDao;
import com.poohotel.projeto.model.Acomodacao;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class AcomodacaoDaoImpl extends DaoGenericoImpl<Acomodacao> implements AcomodacaoDao {

    @Override
    public Optional<Acomodacao> recuperarPorNumeroQuarto(int numeroQuarto) {
        return map.values()
                  .stream()
                  .filter(acomodacao -> acomodacao.getNumeroQuarto() == numeroQuarto)
                  .findFirst();
    }

    @Override
    public List<Acomodacao> recuperarAcomodacoesOrdenadasPorNumeroQuarto() {
        return map.values()
                  .stream()
                  .sorted(Comparator.comparingInt(Acomodacao::getNumeroQuarto))
                  .toList();
    }
}
