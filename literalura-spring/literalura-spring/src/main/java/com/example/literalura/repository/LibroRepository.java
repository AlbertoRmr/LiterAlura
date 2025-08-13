package com.example.literalura.repository;

import com.example.literalura.domain.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {
    long countByIdioma(String idioma);

    Optional<Libro> findByTituloIgnoreCase(String titulo);
}
