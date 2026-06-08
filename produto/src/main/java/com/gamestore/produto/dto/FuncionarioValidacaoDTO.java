package com.gamestore.produto.dto;

public class FuncionarioValidacaoDTO {
    private Long id;
    private String nome;
    private boolean autorizado;

    // getters e setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public boolean isAutorizado() { return autorizado; }
    public void setAutorizado(boolean autorizado) { this.autorizado = autorizado; }
}
