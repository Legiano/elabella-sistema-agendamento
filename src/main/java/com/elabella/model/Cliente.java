/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.elabella.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 *
 * @author Legiano
 */
/**
 * Entidade que representa um Cliente no sistema.
 *
 * Cada cliente possui:
 * - nome
 * - telefone
 * - email (único)
 * - senha (criptografada)
 * - status de ativo/inativo
 *
 * Essa entidade é utilizada tanto para autenticação (login do cliente),
 * quanto para exibir informações nos agendamentos.
 */
@Entity
public class Cliente {

    // ==============================================================
    // 🔹 Identificador Único (Primary Key)
    // ==============================================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ==============================================================
    // 🔹 Nome do Cliente
    // ==============================================================

    /**
     * O nome é obrigatório e limitado a 100 caracteres.
     * A anotação @NotBlank garante que não pode ser vazio.
     */
    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    @Column(nullable = false)
    private String nome;

    // ==============================================================
    // 🔹 Telefone
    // ==============================================================

    /**
     * O telefone segue um padrão brasileiro:
     * Formato: (99) 99999-9999
     * 
     * A validação é feita por regex via @Pattern.
     */
    @NotBlank(message = "O telefone é obrigatório")
    @Pattern(
        regexp = "\\(\\d{2}\\) \\d{4,5}-\\d{4}",
        message = "Telefone inválido. Use o formato (99) 99999-9999"
    )
    @Column(nullable = false)
    private String telefone;

    // ==============================================================
    // 🔹 Email do Cliente (Único)
    // ==============================================================

    /**
     * O email é obrigatório, deve ser válido e único no banco de dados.
     * 
     * A anotação unique = true na coluna impede duplicação.
     */
    @NotBlank(message = "O email é obrigatório")
    @Email(message = "Email inválido")
    @Size(max = 100, message = "O email deve ter no máximo 100 caracteres")
    @Column(nullable = false, unique = true)
    private String email;

    // ==============================================================
    // 🔹 Senha (criptografada no momento do cadastro)
    // ==============================================================

    /**
     * A senha é armazenada já criptografada pelo PasswordEncoder.
     * O tamanho mínimo de 6 caracteres melhora a segurança.
     */
    @NotBlank(message = "A senha é obrigatória")
    @Size(min = 6, max = 100, message = "A senha deve ter entre 6 e 100 caracteres")
    @Column(nullable = false)
    private String senha;

    // ==============================================================
    // 🔹 Status do Cliente (Ativo / Inativo)
    // ==============================================================

    /**
     * Indica se o cliente está ativo no sistema.
     * Útil para futuras funcionalidades de desativação.
     */
    @Column(nullable = false)
    private boolean ativo = true;

    // ==============================================================
    // 🔹 Construtores
    // ==============================================================

    /**
     * Construtor padrão obrigatório para o Hibernate.
     */
    public Cliente() {}

    /**
     * Construtor auxiliar utilizado para facilitar criação manual
     * ou testes.
     */
    public Cliente(String nome, String telefone, String email, String senha) {
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
        this.senha = senha;
        this.ativo = true;
    }

    // ==============================================================
    // 🔹 Getters e Setters
    // ==============================================================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}

