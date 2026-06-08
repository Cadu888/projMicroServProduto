package com.gamestore.produto.service;

import com.gamestore.produto.dto.FuncionarioValidacaoDTO;
import com.gamestore.produto.model.Produto;
import com.gamestore.produto.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;

@Service
public class ProdutoService {

    @Autowired
    private ProdutoRepository repository;

    @Autowired
    private RestTemplate restTemplate;

    // Endereço do serviço de Funcionário (porta 8083)
    private final String FUNCIONARIO_SERVICE_URL = "http://localhost:8083/funcionarios";

    public Produto adicionarProduto(Produto produto) {
        return repository.save(produto);
    }

    public List<Produto> listarTodos() {
        return repository.findAll();
    }

    public Optional<Produto> buscarPorId(Long id) {
        return repository.findById(id);
    }

    public Produto atualizarProduto(Long id, Produto produtoAtualizado) {
        Produto existente = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
        existente.setNome(produtoAtualizado.getNome());
        existente.setDescricao(produtoAtualizado.getDescricao());
        existente.setPreco(produtoAtualizado.getPreco());
        existente.setQuantidadeEstoque(produtoAtualizado.getQuantidadeEstoque());
        return repository.save(existente);
    }

    // Remover produto - CONSOME o serviço de Funcionário para validar permissão
    public void removerProduto(Long id, Long funcionarioId) {
        // Chamada ao microsserviço Funcionário
        String url = FUNCIONARIO_SERVICE_URL + "/" + funcionarioId + "/autorizacao";
        FuncionarioValidacaoDTO validacao;
        try {
            validacao = restTemplate.getForObject(url, FuncionarioValidacaoDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Serviço de funcionários indisponível: " + e.getMessage());
        }

        if (validacao == null || !validacao.isAutorizado()) {
            throw new RuntimeException("Funcionário não autorizado a remover produtos.");
        }

        repository.deleteById(id);
    }
}
