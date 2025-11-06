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

public interface ServicoRepository extends JpaRepository<Servico, Long> {
}
