package com.example.literalura.repository;

import com.example.literalura.domain.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AutorRepository extends JpaRepository<Autor, Long> {

    Optional<Autor> findByNombre(String nombre);

    // Autor vivo en un año: nacimiento <= year y (fallecimiento es null o fallecimiento > year)
    @Query("SELECT a FROM Autor a WHERE (a.nacimiento IS NULL OR a.nacimiento <= :year) " +
            "AND (a.fallecimiento IS NULL OR a.fallecimiento > :year)")
    List<Autor> findAutoresVivosEnAnio(int year);
}
