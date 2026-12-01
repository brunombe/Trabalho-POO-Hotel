package com.poohotel.projeto.dao;

import com.poohotel.projeto.model.Acomodacao;

import java.util.List;
import java.util.Optional;

public interface AcomodacaoDao extends DaoGenerico<Acomodacao> {
    Optional<Acomodacao> recuperarPorNumeroQuarto(int numeroQuarto);
    List<Acomodacao> recuperarAcomodacoesOrdenadasPorNumeroQuarto();
}
