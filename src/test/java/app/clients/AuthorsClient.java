package app.clients;

import app.core.ApiClient;
import app.models.Author;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class AuthorsClient extends ApiClient {

    private static final String BASE = "/api/v1/Authors";

    @Step("List all authors")
    public Response list() {
        return given()
                .spec(requestSpecification)
                .when()
                .get(BASE)
                .then()
                .extract().response();
    }

    @Step("Get author by id = {id}")
    public Response get(int id) {
        return given()
                .spec(requestSpecification)
                .when()
                .get(BASE + "/" + id)
                .then()
                .extract().response();
    }

    @Step("Create a new author")
    public Response create(Author author) {
        return given()
                .spec(requestSpecification)
                .body(author)
                .when()
                .post(BASE)
                .then()
                .extract().response();
    }

    @Step("Update author with id = {id}")
    public Response update(int id, Author author) {
        return given()
                .spec(requestSpecification)
                .body(author)
                .when()
                .put(BASE + "/" + id)
                .then()
                .extract().response();
    }

    @Step("Delete author with id = {id}")
    public Response delete(int id) {
        return given()
                .spec(requestSpecification)
                .when()
                .delete(BASE + "/" + id)
                .then()
                .extract().response();
    }
}
