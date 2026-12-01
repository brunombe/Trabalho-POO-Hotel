package com.poohotel.projeto.dao;

import com.poohotel.projeto.model.Produto;

import java.util.List;

public interface ProdutoDao extends DaoGenerico<Produto> {
    List<Produto> recuperarProdutosOrdenadosPorNome();
}
