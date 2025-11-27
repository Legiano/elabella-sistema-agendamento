/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.elabella.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 *
 * @author Legiano
 */
/**
 * Entidade que representa um usuário do sistema.
 *
 * Esta classe é utilizada principalmente para autenticação via Spring Security.
 * O usuário pode possuir dois perfis:
 *  - ADMIN   → acessa área administrativa completa
 *  - CLIENTE → usado apenas se houver login separado para clientes
 *
 * O email funciona como "nome de usuário" (username),
 * e a senha é armazenada já criptografada.
 */
@Entity
@Table(name = "usuario")
public class Usuario {

    // ==============================================================
    // 🔹 PERFIL DO USUÁRIO (enum interno)
    // ==============================================================

    /**
     * Enum que define os tipos de perfis disponíveis no sistema.
     *
     * ADMIN   → possui acesso total às áreas restritas
     * CLIENTE → pode ser usado para login de clientes caso desejado
     *
     * O sistema atual usa principalmente o ADMIN, pois clientes
     * fazem login pela entidade Cliente.
     */
    public enum Perfil {
        ADMIN, 
        CLIENTE
    }

    // ==============================================================
    // 🔹 IDENTIFICADOR (PRIMARY KEY)
    // ==============================================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ==============================================================
    // 🔹 EMAIL DO USUÁRIO (LOGIN)
    // ==============================================================

    /**
     * O email é usado como "login" do usuário.
     * 
     * Regras:
     * - Não pode ser vazio (@NotBlank)
     * - Deve ser um formato de email válido (@Email)
     * - Deve ser único no banco de dados
     */
    @NotBlank(message = "O email é obrigatório")
    @Email(message = "Email inválido")
    @Column(nullable = false, unique = true)
    private String email;

    // ==============================================================
    // 🔹 SENHA (ARMAZENADA DE FORMA CRIPTOGRAFADA)
    // ==============================================================

    /**
     * A senha é obrigatória e deve ser armazenada criptografada.
     * 
     * IMPORTANTE:
     * A criptografia é feita no momento do cadastro/edição,
     * geralmente no controller ou no serviço (PasswordEncoder).
     */
    @NotBlank(message = "A senha é obrigatória")
    @Column(nullable = false)
    private String senha;

    // ==============================================================
    // 🔹 PERFIL DO USUÁRIO (ADMIN/CLIENTE)
    // ==============================================================

    /**
     * O perfil determina os privilégios de acesso do usuário.
     * É salvo como texto (EnumType.STRING) para manter legibilidade.
     */
    @Enumerated(EnumType.STRING)
    private Perfil perfil;

    // ==============================================================
    // 🔹 CONSTRUTOR PADRÃO (necessário pelo JPA/Hibernate)
    // ==============================================================

    public Usuario() {}

    // ==============================================================
    // 🔹 GETTERS E SETTERS
    // ==============================================================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }
}



