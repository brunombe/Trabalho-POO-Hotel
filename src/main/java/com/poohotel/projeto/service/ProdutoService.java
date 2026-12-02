package com.poohotel.projeto.service;

import com.poohotel.projeto.annotation.Autowired;
import com.poohotel.projeto.dao.ProdutoDao;
import com.poohotel.projeto.exception.EntidadeNaoEncontradaException;
import com.poohotel.projeto.exception.ProdutoComConsumosException;
import com.poohotel.projeto.model.Produto;

import java.util.List;

public class ProdutoService {

    @Autowired
    private ProdutoDao produtoDao;

    public Produto cadastrar(Produto produto) {
        return produtoDao.cadastrar(produto);
    }

    public Produto remover(int id) {
        Produto produto = recuperar(id);
        // só deixa apagar se nenhum consumo estiver usando esse produto
        if (produto.getConsumos().isEmpty()) {
            return produtoDao.remover(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException(
                    "Produto com id = " + id + " não encontrado."));
        } else {
            throw new ProdutoComConsumosException(
                "O produto com id = " + id +
                    " não pode ser removido pois possui consumos.");
        }
    }

    public Produto recuperar(int id) {
        return produtoDao.recuperar(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Produto com id = " + id + " não encontrado."));
    }

    public List<Produto> recuperarTodos() {
        return produtoDao.recuperarTodos();
    }

    public List<Produto> recuperarProdutosOrdenadosPorNome() {
        return produtoDao.recuperarProdutosOrdenadosPorNome();
    }

    public boolean vazio() {
        return produtoDao.vazio();
    }
}
