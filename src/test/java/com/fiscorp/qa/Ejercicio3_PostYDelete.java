package com.fiscorp.qa;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

/**
 * EJERCICIO 3 – Capacitación REST Assured | FISCorp
 *
 * Objetivo: Enviar requests de tipo POST y DELETE, pasando cuerpo JSON
 * y validando la respuesta del servidor.
 *
 * Conceptos nuevos en este ejercicio:
 *   - contentType(ContentType.JSON)  → indicamos que enviamos JSON
 *   - body(String)                   → cuerpo del request
 *   - statusCode(201)                → POST exitoso devuelve 201 Created
 *   - statusCode(200)                → DELETE en esta API devuelve 200
 */
public class Ejercicio3_PostYDelete {

    @BeforeAll
    static void configuracion() {
        baseURI = "https://jsonplaceholder.typicode.com";
    }

    @Test
    @DisplayName("POST /posts → crear un nuevo post y verificar respuesta 201")
    void crearNuevoPost() {
        String nuevoPost = """
                {
                    "title": "Capacitacion REST Assured FISCorp",
                    "body":  "Aprendiendo a probar APIs con REST Assured y JUnit 5",
                    "userId": 1
                }
                """;

        given()
            .log().body()
            .contentType(ContentType.JSON)
            .body(nuevoPost)
        .when()
            .post("/posts")
        .then()
            .log().body()
            // JSONPlaceholder responde 201 Created al crear un recurso
            .statusCode(201)
            // El servidor debe devolver el id asignado al nuevo recurso
            .body("id", notNullValue())
            // Los campos enviados deben estar en la respuesta
            .body("title", equalTo("Capacitacion REST Assured FISCorp"))
            .body("userId", equalTo(1));
    }

    @Test
    @DisplayName("PUT /posts/1 → actualizar un post completo y verificar respuesta 200")
    void actualizarPostCompleto() {
        String postActualizado = """
                {
                    "id": 1,
                    "title": "Post actualizado por FISCorp QA",
                    "body":  "Verificacion de metodo PUT con REST Assured",
                    "userId": 1
                }
                """;

        given()
            .log().body()
            .contentType(ContentType.JSON)
            .body(postActualizado)
        .when()
            .put("/posts/1")
        .then()
            .log().body()
            .statusCode(200)
            .body("title", equalTo("Post actualizado por FISCorp QA"))
            .body("id", equalTo(1));
    }

    @Test
    @DisplayName("DELETE /posts/1 → eliminar recurso y verificar respuesta 200")
    void eliminarPost() {
        given()
            .log().uri()
        .when()
            .delete("/posts/1")
        .then()
            .log().status()
            // JSONPlaceholder devuelve 200 para indicar que aceptó el DELETE
            .statusCode(200);
    }
}
