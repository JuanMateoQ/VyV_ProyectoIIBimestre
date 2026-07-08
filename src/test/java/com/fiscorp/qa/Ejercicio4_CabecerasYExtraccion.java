package com.fiscorp.qa;

import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * EJERCICIO 4 – Capacitación REST Assured | FISCorp  [NIVEL AVANZADO]
 *
 * Objetivo: Validar cabeceras (headers) de la respuesta, extraer valores
 * del JSON para reutilizarlos en aserciones Java, y encadenar requests.
 *
 * Conceptos nuevos:
 *   - header(String, Matcher)     → validar cabeceras HTTP
 *   - extract().response()        → capturar toda la respuesta
 *   - response.jsonPath().get()   → extraer valores del JSON
 *   - assertEquals (JUnit 5)      → combinar REST Assured con JUnit
 */
public class Ejercicio4_CabecerasYExtraccion {

    @BeforeAll
    static void configuracion() {
        baseURI = "https://jsonplaceholder.typicode.com";
    }

    @Test
    @DisplayName("Verificar Content-Type y cabecera del servidor en la respuesta")
    void validarCabeceras() {
        given()
            .log().uri()
        .when()
            .get("/posts/1")
        .then()
            .log().headers()
            .statusCode(200)
            // El Content-Type debe indicar JSON
            .header("Content-Type", containsString("application/json"))
            // Verificamos que existe la cabecera de caché
            .header("Cache-Control", notNullValue());
    }

    @Test
    @DisplayName("Extraer el ID del post creado y usarlo en una consulta posterior")
    void extraerYReutilizarDatos() {
        String nuevoPost = """
                {
                    "title": "Post para extraccion",
                    "body":  "Extrayendo datos con REST Assured",
                    "userId": 3
                }
                """;

        // PASO 1: Crear el post y extraer su id de la respuesta
        Response respuestaCreacion = given()
                .contentType("application/json")
                .body(nuevoPost)
            .when()
                .post("/posts")
            .then()
                .statusCode(201)
                .extract().response();

        int idCreado = respuestaCreacion.jsonPath().getInt("id");
        String tituloCreado = respuestaCreacion.jsonPath().getString("title");

        System.out.println("==> Post creado con ID: " + idCreado);
        System.out.println("==> Título: " + tituloCreado);

        // PASO 2: Verificar con JUnit que el id es válido
        assertTrue(idCreado > 0, "El ID debe ser un entero positivo");
        assertEquals("Post para extraccion", tituloCreado);
    }

    @Test
    @DisplayName("Medir tiempo de respuesta: debe responder en menos de 3 segundos")
    void validarTiempoDeRespuesta() {
        given()
            .log().uri()
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            // El servidor debe responder antes de 3 000 ms
            .time(lessThan(3000L));
    }
}
