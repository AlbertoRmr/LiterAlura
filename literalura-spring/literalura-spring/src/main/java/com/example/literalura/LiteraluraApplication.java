package com.example.literalura;

import com.example.literalura.domain.Autor;
import com.example.literalura.domain.Libro;
import com.example.literalura.repository.AutorRepository;
import com.example.literalura.repository.LibroRepository;
import com.example.literalura.service.GutendexService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@SpringBootApplication
public class LiteraluraApplication {

    public static void main(String[] args) {
        SpringApplication.run(LiteraluraApplication.class, args);
    }

    @Bean
    CommandLineRunner run(GutendexService gutendexService,
                          LibroRepository libroRepo,
                          AutorRepository autorRepo) {
        return args -> {
            Scanner sc = new Scanner(System.in);
            boolean running = true;
            while (running) {
                System.out.println("\n=== LiterAlura CLI ===");
                System.out.println("1) Buscar libro por título (API Gutendex)");
                System.out.println("2) Listar todos los libros");
                System.out.println("3) Listar autores");
                System.out.println("4) Listar autores vivos en un año");
                System.out.println("5) Mostrar cantidad de libros por idioma");
                System.out.println("0) Salir");
                System.out.print("Elige una opción: ");
                String option = sc.nextLine().trim();

                switch (option) {
                    case "1" -> {
                        System.out.print("Ingresa el título del libro a buscar: ");
                        String titulo = sc.nextLine().trim();
                        try {
                            Optional<Libro> opt = gutendexService.buscarYGuardarPorTitulo(titulo);
                            if (opt.isPresent()) {
                                Libro libro = opt.get();
                                System.out.println("\nGuardado/actualizado:\n" + libro);
                            } else {
                                System.out.println("No se encontraron resultados en Gutendex para: " + titulo);
                            }
                        } catch (Exception e) {
                            System.out.println("Error al consultar/guardar: " + e.getMessage());
                        }
                    }
                    case "2" -> {
                        List<Libro> libros = libroRepo.findAll();
                        if (libros.isEmpty()) {
                            System.out.println("No hay libros registrados.");
                        } else {
                            libros.forEach(l -> System.out.println(l.toPrettyString()));
                        }
                    }
                    case "3" -> {
                        List<Autor> autores = autorRepo.findAll();
                        if (autores.isEmpty()) {
                            System.out.println("No hay autores registrados.");
                        } else {
                            autores.forEach(a -> System.out.println(a.toPrettyString()));
                        }
                    }
                    case "4" -> {
                        try {
                            System.out.print("Ingresa el año (YYYY): ");
                            int year = Integer.parseInt(sc.nextLine().trim());
                            List<Autor> vivos = autorRepo.findAutoresVivosEnAnio(year);
                            if (vivos.isEmpty()) {
                                System.out.println("No hay autores vivos en " + year + " según los datos registrados.");
                            } else {
                                System.out.println("Autores vivos en " + year + ":");
                                vivos.forEach(a -> System.out.println(" - " + a.getNombre() + " (" + a.getNacimiento() +
                                        (a.getFallecimiento() != null ? " - " + a.getFallecimiento() : " - )")));
                            }
                        } catch (NumberFormatException ex) {
                            System.out.println("Entrada inválida. Debe ser un número de año.");
                        }
                    }
                    case "5" -> {
                        System.out.print("Ingresa el código de idioma (ej: 'en', 'es', 'fr'): ");
                        String idioma = sc.nextLine().trim().toLowerCase();
                        long count = libroRepo.countByIdioma(idioma);
                        System.out.printf("Hay %d libro(s) en idioma '%s'%n", count, idioma);
                    }
                    case "0" -> {
                        running = false;
                        System.out.println("¡Hasta luego!");
                    }
                    default -> System.out.println("Opción inválida. Intenta nuevamente.");
                }
            }
        };
    }
}
