/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.elabella.repository;
import com.elabella.model.Servico;
import org.springframework.data.jpa.repository.JpaRepository;

 /**
  * * @author Legiano
  */
/**
 * Repositório responsável por acessar os dados da entidade Servico.
 *
 * Como estende JpaRepository<Servico, Long>, essa interface recebe
 * automaticamente todas as operações básicas necessárias:
 *
 *  - save()        → inserir ou atualizar serviços
 *  - findById()    → buscar serviço específico
 *  - findAll()     → listar todos os serviços
 *  - deleteById()  → remover serviço
 *
 * A simplicidade desse repositório mostra que o Spring Data JPA
 * já cobre todas as funcionalidades necessárias para a entidade Servico.
 *
 * Caso o sistema evolua, podem ser adicionadas consultas personalizadas,
 * usando o padrão findByNome, findByTipo, etc.
 */
public interface ServicoRepository extends JpaRepository<Servico, Long> {
}

