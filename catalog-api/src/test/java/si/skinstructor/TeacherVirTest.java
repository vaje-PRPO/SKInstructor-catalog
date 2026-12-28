package si.skinstructor;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class TeacherVirTest {

    private static final String BASE = "/api/v1/teachers";

    private String telo(String resort) {
        return """
                {
                  "name": "Janez",
                  "surname": "Novak",
                  "resort": "%s",
                  "price_per_hour": 45.0,
                  "languages": ["sl", "en"],
                  "license_level": "ISIA",
                  "bio": "Opis",
                  "contact_email": "%s@skinstructor.si"
                }
                """.formatted(resort, UUID.randomUUID());
    }

    private int ustvariUcitelja(String resort) {
        return given()
                .contentType(ContentType.JSON)
                .body(telo(resort))
                .when().post(BASE)
                .then()
                .statusCode(201)
                .header("Location", containsString(BASE))
                .extract().path("id");
    }

    @Test
    void testGetTeachersEndpoint() {
        given().when().get(BASE)
                .then().statusCode(200)
                .contentType(ContentType.JSON);
    }

    @Test
    void testCreateTeacherEndpoint() {
        given()
                .contentType(ContentType.JSON)
                .body(telo("Vogel"))
                .when().post(BASE)
                .then()
                .statusCode(201)
                .header("Location", notNullValue())
                .body("id", notNullValue())
                .body("name", equalTo("Janez"))
                .body("resort", equalTo("Vogel"));
    }

    @Test
    void testGetTeacherByIdEndpoint() {
        int id = ustvariUcitelja("Vogel");

        given().when().get(BASE + "/" + id)
                .then().statusCode(200)
                .body("id", equalTo(id))
                .body("surname", equalTo("Novak"));
    }

    @Test
    void testGetTeacherByIdNotFound() {
        given().when().get(BASE + "/999999")
                .then().statusCode(404)
                .contentType("application/problem+json");
    }

    @Test
    void testUpdateTeacherEndpoint() {
        int id = ustvariUcitelja("Vogel");

        given()
                .contentType(ContentType.JSON)
                .body(telo("Krvavec"))
                .when().put(BASE + "/" + id)
                .then()
                .statusCode(200)
                .body("id", equalTo(id))
                .body("resort", equalTo("Krvavec"));
    }

    @Test
    void testDeleteTeacherEndpoint() {
        int id = ustvariUcitelja("Vogel");

        given().when().delete(BASE + "/" + id)
                .then().statusCode(204);

        given().when().get(BASE + "/" + id)
                .then().statusCode(404);
    }

    @Test
    void testFiltriranjePoSmuciscuJezikuInCeni() {
        String resort = "Resort-" + UUID.randomUUID();
        ustvariUcitelja(resort);

        given().queryParam("resort", resort)
                .queryParam("language", "sl")
                .queryParam("maxPrice", 50)
                .when().get(BASE)
                .then().statusCode(200)
                .body("size()", equalTo(1));

        given().queryParam("resort", resort)
                .queryParam("maxPrice", 10)
                .when().get(BASE)
                .then().statusCode(200)
                .body("size()", equalTo(0));

        given().queryParam("resort", resort)
                .queryParam("language", "de")
                .when().get(BASE)
                .then().statusCode(200)
                .body("size()", equalTo(0));
    }
}