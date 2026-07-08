# HOJA GUÍA DE PRÁCTICA
## Capacitación en Pruebas de APIs con REST Assured
### FISCorp – Área de Control de Calidad (QA)

---

| Campo              | Detalle                                      |
|--------------------|----------------------------------------------|
| **Herramienta**    | REST Assured 5.4.0                           |
| **Lenguaje**       | Java 17                                      |
| **Framework**      | JUnit 5 (JUnit Jupiter)                      |
| **API de práctica**| https://jsonplaceholder.typicode.com         |
| **Duración**       | 30 minutos                                   |
| **Fecha**          | 30 de junio de 2026                          |

---

## ¿QUÉ ES REST ASSURED?

REST Assured es una **librería Java de código abierto** diseñada específicamente para **probar y validar servicios REST y HTTP**. Permite escribir pruebas expresivas y legibles usando una sintaxis fluida (fluent API) tipo BDD (Given / When / Then):

```
given()   → configuración del request (headers, parámetros, body)
  .when() → acción HTTP a ejecutar (GET, POST, PUT, DELETE)
  .then() → validaciones sobre la respuesta (status, body, headers)
```

**¿Por qué usar REST Assured?**
- Sintaxis legible similar a lenguaje natural.
- Integración nativa con JUnit 5 y TestNG.
- Valida JSON/XML de forma declarativa con Hamcrest matchers.
- Sin necesidad de parsear manualmente la respuesta.
- Usado ampliamente en el sector en equipos de QA/SDET.

---

## PRERREQUISITOS

- [ ] Java 17+ instalado (`java -version`)
- [ ] Maven 3.8+ instalado (`mvn -version`)
- [ ] IntelliJ IDEA (o VS Code con extensión Java)
- [ ] Conexión a Internet (para consumir la API pública)
- [ ] Proyecto FISCorp clonado/importado en el IDE

---

## ESTRUCTURA DEL PROYECTO

```
FISCorp/
├── pom.xml                          ← Dependencias Maven
└── src/
    ├── main/java/org/example/
    │   └── Main.java
    └── test/java/com/fiscorp/qa/
        ├── PrimerTestAPI.java            ← Ejercicio 1 (base)
        ├── Ejercicio2_ValidacionCampos.java
        ├── Ejercicio3_PostYDelete.java
        └── Ejercicio4_CabecerasYExtraccion.java
```

---

## DEPENDENCIAS CLAVE (pom.xml)

```xml
<!-- REST Assured -->
<dependency>
    <groupId>io.rest-assured</groupId>
    <artifactId>rest-assured</artifactId>
    <version>5.4.0</version>
    <scope>test</scope>
</dependency>

<!-- JUnit 5 -->
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter-api</artifactId>
    <version>5.10.0</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter-engine</artifactId>
    <version>5.10.0</version>
    <scope>test</scope>
</dependency>
```

**Import estático obligatorio** en cada clase de prueba:
```java
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
```

---

## PARTE 1 – TEORÍA (5 minutos)

### Arquitectura de un Request REST Assured

```
┌─────────────────────────────────────────────────────────────┐
│                    FLUJO given/when/then                     │
├─────────────────┬───────────────────┬───────────────────────┤
│   given()       │   .when()         │   .then()             │
│                 │                   │                       │
│  baseUri(...)   │  .get("/ruta")    │  .statusCode(200)     │
│  header(...)    │  .post("/ruta")   │  .body("campo",       │
│  queryParam(..) │  .put("/ruta")    │      equalTo("val"))  │
│  body(...)      │  .delete("/ruta") │  .header("k", val)    │
│  contentType(..)│                   │  .time(lessThan(..))  │
└─────────────────┴───────────────────┴───────────────────────┘
```

### Matchers Hamcrest más utilizados

| Matcher                    | Descripción                            |
|----------------------------|----------------------------------------|
| `equalTo(valor)`           | Igualdad exacta                        |
| `not(valor)`               | Negación                               |
| `containsString("texto")`  | Contiene subcadena                     |
| `hasSize(n)`               | Tamaño de lista                        |
| `notNullValue()`           | Campo no nulo                          |
| `greaterThan(n)`           | Mayor que n                            |
| `lessThan(n)`              | Menor que n                            |
| `everyItem(matcher)`       | Aplica matcher a cada elemento         |
| `emptyOrNullString()`      | Cadena vacía o nula                    |

### Códigos HTTP importantes en pruebas

| Código | Significado                  | Cuándo aparece                    |
|--------|------------------------------|-----------------------------------|
| 200    | OK                           | GET / PUT / DELETE exitosos       |
| 201    | Created                      | POST que crea un recurso          |
| 400    | Bad Request                  | Request mal formado               |
| 401    | Unauthorized                 | Falta autenticación               |
| 404    | Not Found                    | Recurso no existe                 |
| 500    | Internal Server Error        | Error del servidor                |

---

## PARTE 2 – EJERCICIO 1: PRIMER TEST GET (5 minutos)

**Archivo:** `PrimerTestAPI.java`

**Objetivo:** Verificar que la API devuelve el usuario #1 con nombre correcto.

```java
@Test
public void validarConsultaDeUsuario() {
    given()
        .baseUri("https://jsonplaceholder.typicode.com")
    .when()
        .get("/users/1")
    .then()
        .log().all()
        .statusCode(200)
        .body("name", equalTo("Leanne Graham"));
}
```

**Cómo ejecutar:**
```bash
# Ejecutar todos los tests
mvn test

# Ejecutar solo esta clase
mvn test -Dtest=PrimerTestAPI
```

**Resultado esperado:** `BUILD SUCCESS` y log de la respuesta JSON en consola.

### Verificación rápida:
- [ ] ¿El test pasa con `BUILD SUCCESS`?
- [ ] ¿Se imprime el JSON de respuesta en la consola?
- [ ] ¿Aparece `status code: 200`?

---

## PARTE 3 – EJERCICIO 2: MÚLTIPLES VALIDACIONES (7 minutos)

**Archivo:** `Ejercicio2_ValidacionCampos.java`

**Objetivo:** Aprender a validar múltiples campos a la vez y usar `queryParam`.

### Test 1: Validar campos del primer post
```java
given().log().uri()
.when()
    .get("/posts/1")
.then()
    .statusCode(200)
    .body("userId", equalTo(1))
    .body("id", equalTo(1))
    .body("title", not(emptyOrNullString()))
    .body("body", not(emptyOrNullString()));
```

### Test 2: Validar lista de usuarios
```java
given().log().uri()
.when()
    .get("/users")
.then()
    .statusCode(200)
    .body("", hasSize(10))
    .body("name", everyItem(not(emptyOrNullString())))
    .body("[0].email", containsString("@"));
```

### Test 3: Filtrar con queryParam
```java
given()
    .queryParam("userId", 1)
.when()
    .get("/posts")
.then()
    .statusCode(200)
    .body("", hasSize(10))
    .body("userId", everyItem(equalTo(1)));
```

**Ejecutar:**
```bash
mvn test -Dtest=Ejercicio2_ValidacionCampos
```

---

## PARTE 4 – EJERCICIO 3: POST, PUT y DELETE (8 minutos)

**Archivo:** `Ejercicio3_PostYDelete.java`

**Objetivo:** Enviar requests con cuerpo JSON y validar creación y eliminación.

### POST – Crear recurso
```java
String nuevoPost = """
        {
            "title": "Capacitacion REST Assured FISCorp",
            "body":  "Aprendiendo a probar APIs con REST Assured",
            "userId": 1
        }
        """;

given()
    .contentType(ContentType.JSON)
    .body(nuevoPost)
.when()
    .post("/posts")
.then()
    .statusCode(201)                            // 201 = Creado
    .body("id", notNullValue())
    .body("title", equalTo("Capacitacion REST Assured FISCorp"));
```

### DELETE – Eliminar recurso
```java
given()
.when()
    .delete("/posts/1")
.then()
    .statusCode(200);
```

**Ejecutar:**
```bash
mvn test -Dtest=Ejercicio3_PostYDelete
```

---

## PARTE 5 – EJERCICIO 4: EXTRACCIÓN Y CABECERAS (5 minutos)

**Archivo:** `Ejercicio4_CabecerasYExtraccion.java`

**Objetivo:** Extraer valores de la respuesta para reutilizarlos.

### Validar cabeceras HTTP
```java
.then()
    .header("Content-Type", containsString("application/json"))
    .header("Cache-Control", notNullValue());
```

### Extraer valor del JSON
```java
Response respuesta = given()
    .contentType("application/json")
    .body(cuerpo)
.when()
    .post("/posts")
.then()
    .statusCode(201)
    .extract().response();

int id = respuesta.jsonPath().getInt("id");
assertTrue(id > 0);
```

**Ejecutar todos los ejercicios:**
```bash
mvn test
```

---

## EVALUACIÓN (10 preguntas – 1 punto c/u)

> Responder individualmente sin consultar apuntes.

**Pregunta 1.** ¿Qué método HTTP se usa para **consultar o leer** información de una API?
- a) DELETE  
- b) POST  
- c) PUT  
- **d) GET**  

**Pregunta 2.** ¿Qué código HTTP indica que la solicitud fue **exitosa**?
- a) 404  
- b) 500  
- **c) 200**  
- d) 301  

**Pregunta 3.** En REST Assured, ¿qué palabra inicia la escritura de un test?
- a) `start()`  
- **b) `given()`**  
- c) `test()`  
- d) `begin()`  

**Pregunta 4.** ¿En qué sección del flujo `given / when / then` se escriben las **validaciones** de la respuesta?
- a) `given()`  
- b) `when()`  
- **c) `then()`**  
- d) `verify()`  

**Pregunta 5.** ¿Qué método HTTP se usa para **crear** un nuevo recurso en el servidor?
- a) GET  
- b) PUT  
- **c) POST**  
- d) DELETE  

**Pregunta 6.** ¿Qué código HTTP indica que un recurso **no fue encontrado**?
- a) 200  
- b) 201  
- c) 500  
- **d) 404**  

**Pregunta 7.** ¿Qué matcher verifica que un campo es **igual** a un valor específico?
- a) `contains("valor")`  
- b) `hasSize("valor")`  
- **c) `equalTo("valor")`**  
- d) `notNull("valor")`  

**Pregunta 8.** ¿Qué método HTTP se usa para **eliminar** un recurso?
- a) GET  
- b) POST  
- c) PUT  
- **d) DELETE**  

**Pregunta 9.** ¿Qué anotación de JUnit 5 indica que un método es un **caso de prueba**?
- a) `@Prueba`  
- b) `@Metodo`  
- **c) `@Test`**  
- d) `@Ejecutar`  

**Pregunta 10.** ¿Para qué sirve REST Assured?
- a) Para diseñar bases de datos  
- b) Para crear interfaces gráficas  
- **c) Para probar y validar servicios REST (APIs)**  
- d) Para compilar código Java  

---

## TABLA DE CALIFICACIONES

| # | Estudiante | Respuestas correctas (/10) | Calificación | ¿Aprobó? |
|---|------------|:--------------------------:|:------------:|:--------:|
| 1 |            |                            |              |          |
| 2 |            |                            |              |          |
| 3 |            |                            |              |          |
| 4 |            |                            |              |          |
| 5 |            |                            |              |          |
| 6 |            |                            |              |          |
| 7 |            |                            |              |          |
| 8 |            |                            |              |          |
| 9 |            |                            |              |          |
|10 |            |                            |              |          |

> **Criterio de aprobación:** 7 o más respuestas correctas (7/10)

---

## RESUMEN DEL TIEMPO

| Segmento                             | Tiempo   |
|--------------------------------------|----------|
| Introducción teórica + conceptos     | 5 min    |
| Ejercicio 1: Primer test GET         | 5 min    |
| Ejercicio 2: Múltiples validaciones  | 7 min    |
| Ejercicio 3: POST, PUT y DELETE      | 8 min    |
| Ejercicio 4: Extracción y cabeceras  | 5 min    |
| **TOTAL**                            | **30 min** |

---

*FISCorp – Área de Verificación y Control de Calidad | 2026*
