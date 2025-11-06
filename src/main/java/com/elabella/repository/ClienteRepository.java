/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.elabella.repository;
import com.elabella.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author Legiano
 */
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    public Cliente findByEmail(String name);
};
