package com.fiscorp.qa;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

/**
 * EJERCICIO 2 – Capacitación REST Assured | FISCorp
 *
 * Objetivo: Validar múltiples campos del cuerpo de la respuesta (body) en un
 * GET request, y verificar que el código HTTP sea el esperado.
 *
 * API utilizada: https://jsonplaceholder.typicode.com  (API pública gratuita)
 */
public class Ejercicio2_ValidacionCampos {

    @BeforeAll
    static void configuracion() {
        // baseURI aplica a todos los tests de esta clase
        baseURI = "https://jsonplaceholder.typicode.com";
    }

    @Test
    @DisplayName("GET /posts/1 → validar userId, id y title del primer post")
    void validarCamposDelPrimerPost() {
        given()
            .log().uri()
        .when()
            .get("/posts/1")
        .then()
            .log().body()
            .statusCode(200)
            // Verificamos que el campo userId sea exactamente 1
            .body("userId", equalTo(1))
            // Verificamos que el campo id sea exactamente 1
            .body("id", equalTo(1))
            // El título no debe estar vacío
            .body("title", not(emptyOrNullString()))
            // El body del post no debe estar vacío
            .body("body", not(emptyOrNullString()));
    }

    @Test
    @DisplayName("GET /users → lista no vacía y primer usuario con email válido")
    void validarListaDeUsuarios() {
        given()
            .log().uri()
        .when()
            .get("/users")
        .then()
            .log().body()
            .statusCode(200)
            // La lista debe tener exactamente 10 usuarios
            .body("", hasSize(10))
            // Cada usuario debe tener un campo 'name' no nulo
            .body("name", everyItem(not(emptyOrNullString())))
            // El email del primer usuario debe contener '@'
            .body("[0].email", containsString("@"));
    }

    @Test
    @DisplayName("GET /posts?userId=1 → filtrar posts por parámetro de consulta")
    void filtrarPostsPorUsuario() {
        given()
            .log().uri()
            // Enviamos el query param: /posts?userId=1
            .queryParam("userId", 1)
        .when()
            .get("/posts")
        .then()
            .log().body()
            .statusCode(200)
            // Deben existir 10 posts del usuario 1
            .body("", hasSize(10))
            // Todos deben pertenecer al usuario 1
            .body("userId", everyItem(equalTo(1)));
    }
}
