package com.example.buddycare.model;

public class Usuario {
    private int id;
    private String nome;
    private String email;
    private String telefone;
    private String senhaHash;
    private String foto;
    private String localizacao;
    private String tipoAutenticacao;

    public Usuario() {
    }

    public Usuario(String nome, String email, String telefone, String senhaHash,
                   String foto, String localizacao, String tipoAutenticacao) {
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.senhaHash = senhaHash;
        this.foto = foto;
        this.localizacao = localizacao;
        this.tipoAutenticacao = tipoAutenticacao;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public void setLocalizacao(String localizacao) {
        this.localizacao = localizacao;
    }

    public String getTipoAutenticacao() {
        return tipoAutenticacao;
    }

    public void setTipoAutenticacao(String tipoAutenticacao) {
        this.tipoAutenticacao = tipoAutenticacao;
    }
}
