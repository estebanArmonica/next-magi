package com.nerv.magi.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.nerv.magi.models.Operator;

@Repository
public interface IOperatorRepository extends JpaRepository<Operator, Long> {
    
    // realizamos la busqueda del email si existe
    Optional<Operator> findByEmail(String email);

    // verificamos si existe el correo
    boolean existsByEmail(String email);
}
