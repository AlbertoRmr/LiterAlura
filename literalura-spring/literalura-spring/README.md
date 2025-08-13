# LiterAlura (CLI - Spring Boot)

Proyecto de consola para consultar la API **Gutendex** y construir un catálogo de **Libros** y **Autores** usando **Java 17**, **Spring Boot 3.2.3**, **Maven**, **JPA** y **PostgreSQL**.

## Requisitos
- Java 17+
- Maven
- PostgreSQL 16+ (DB sugerida: `literalura`, usuario/clave por defecto `postgres/postgres`)

## Configuración rápida
1. Crea la base de datos:
   ```sql
   CREATE DATABASE literalura;
   ```
2. Ajusta credenciales en `src/main/resources/application.properties` si es necesario.
3. Ejecuta:
   ```bash
   mvn spring-boot:run
   ```

## Funcionalidades
- **Buscar libro por título:** consulta Gutendex y guarda el primer resultado (primer autor/idioma).
- **Listar libros** guardados.
- **Listar autores** guardados.
- **Autores vivos en un año** dado.
- **Estadísticas**: cantidad de libros por idioma.

## Notas técnicas
- HTTP con `HttpClient`.
- JSON con **Jackson** (`ObjectMapper` y DTOs con `@JsonIgnoreProperties`/`@JsonAlias`).
- Persistencia JPA con entidades `Libro` y `Autor` (relación `ManyToOne` Libro→Autor).
- Repositorios con *derived queries* (`countByIdioma`, etc.).
- Menú en `CommandLineRunner` + `Scanner`.

## Endpoints externos
- Gutendex: https://gutendex.com/books/

---
© 2025
