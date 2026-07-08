package com.fiscorp.qa;

import org.junit.jupiter.api.Test;
// Imports estáticos obligatorios de REST Assured y Hamcrest (para validaciones)
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class PrimerTestAPI {

    @Test
    public void validarConsultaDeUsuario() {
        System.out.println("Iniciando prueba de QA para FISCorp: GET Usuario #1 en JSONPlaceholder");

        given()
                // given() sigue limpio porque esta API es 100% abierta
                .baseUri("https://jsonplaceholder.typicode.com")
                .when()
                .get("/users/1")
                .then()
                .log().all()
                .statusCode(200)
                // Validamos que el nombre del primer usuario sea Leanne Graham
                .body("name", equalTo("Leanne Graham"));
    }
}