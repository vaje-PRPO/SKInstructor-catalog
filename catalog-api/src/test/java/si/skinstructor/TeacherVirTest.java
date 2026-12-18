package si.skinstructor;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class TeacherVirTest {

    private static final String BASE = "/api/v1/teachers";

    private static final String TELO = """
            {
              "name": "Janez",
              "surname": "Novak",
              "resort": "Vogel",
              "price_per_hour": 45.0,
              "languages": ["sl", "en"],
              "license_level": "ISIA",
              "bio": "Opis",
              "contact_email": "janez@skinstructor.si"
            }
            """;

    private int ustvariUcitelja() {
        return given()
                .contentType(ContentType.JSON)
                .body(TELO)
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
                .body(TELO)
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
        int id = ustvariUcitelja();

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
    void testDeleteTeacherEndpoint() {
        int id = ustvariUcitelja();

        given().when().delete(BASE + "/" + id)
                .then().statusCode(204);

        given().when().get(BASE + "/" + id)
                .then().statusCode(404);
    }
}