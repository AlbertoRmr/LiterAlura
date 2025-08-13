package com.example.literalura.service;

import com.example.literalura.domain.Autor;
import com.example.literalura.domain.Libro;
import com.example.literalura.dto.AuthorDTO;
import com.example.literalura.dto.BookDTO;
import com.example.literalura.dto.RootResponse;
import com.example.literalura.repository.AutorRepository;
import com.example.literalura.repository.LibroRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

@Service
public class GutendexService {

    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    private final AutorRepository autorRepo;
    private final LibroRepository libroRepo;

    public GutendexService(AutorRepository autorRepo, LibroRepository libroRepo) {
        this.autorRepo = autorRepo;
        this.libroRepo = libroRepo;
    }

    public Optional<Libro> buscarYGuardarPorTitulo(String titulo) throws IOException, InterruptedException {
        String q = URLEncoder.encode(titulo, StandardCharsets.UTF_8);
        String url = "https://gutendex.com/books/?search=" + q;
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).GET().build();
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) {
            throw new IOException("Gutendex respondió con estado " + resp.statusCode());
        }

        RootResponse root = mapper.readValue(resp.body(), RootResponse.class);
        if (root.getResults() == null || root.getResults().isEmpty()) {
            return Optional.empty();
        }

        BookDTO first = root.getResults().get(0);

        String idioma = (first.getLanguages() != null && !first.getLanguages().isEmpty())
                ? first.getLanguages().get(0) : "unknown";
        Integer descargas = first.getDownloadCount() != null ? first.getDownloadCount() : 0;

        AuthorDTO aDto = (first.getAuthors() != null && !first.getAuthors().isEmpty())
                ? first.getAuthors().get(0) : null;

        Autor autor;
        if (aDto != null) {
            String nombre = aDto.getName();
            Integer nac = aDto.getBirth_year();
            Integer def = aDto.getDeath_year();
            autor = autorRepo.findByNombre(nombre).orElseGet(() -> autorRepo.save(new Autor(nombre, nac, def)));
        } else {
            autor = autorRepo.findByNombre("Autor Desconocido")
                    .orElseGet(() -> autorRepo.save(new Autor("Autor Desconocido", null, null)));
        }

        // Si ya existe un libro con ese título, actualizamos campos básicos y autor
        Optional<Libro> existente = libroRepo.findByTituloIgnoreCase(first.getTitle());
        Libro libro = existente.orElseGet(() -> new Libro(first.getTitle(), idioma, descargas, autor));
        libro.setIdioma(idioma);
        libro.setDescargas(descargas);
        libro.setAutor(autor);

        libro = libroRepo.save(libro);
        return Optional.of(libro);
    }
}
