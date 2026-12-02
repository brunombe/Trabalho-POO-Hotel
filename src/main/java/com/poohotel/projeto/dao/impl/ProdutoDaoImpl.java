package com.poohotel.projeto.dao.impl;

import com.poohotel.projeto.dao.ProdutoDao;
import com.poohotel.projeto.model.Produto;

import java.util.Comparator;
import java.util.List;

public class ProdutoDaoImpl extends DaoGenericoImpl<Produto> implements ProdutoDao {

    // ordena sem alterar a ordem original do map
    @Override
    public List<Produto> recuperarProdutosOrdenadosPorNome() {
        return map.values()
                  .stream()
                  .sorted(Comparator.comparing(Produto::getNome))
                  .toList();
    }
}
