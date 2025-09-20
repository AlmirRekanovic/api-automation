package app.clients;

import app.core.ApiClient;
import app.models.Book;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class BooksClient extends ApiClient {

    private static final String BASE = "/api/v1/Books";

    @Step("List all books")
    public Response list() {
        return given()
                .spec(requestSpecification)
                .when()
                .get(BASE)
                .then()
                .extract().response();
    }

    @Step("Get book by id = {id}")
    public Response get(int id) {
        return given()
                .spec(requestSpecification)
                .when()
                .get(BASE + "/" + id)
                .then()
                .extract().response();
    }

    @Step("Create a new book")
    public Response create(Book book) {
        return given()
                .spec(requestSpecification)
                .body(book)
                .when()
                .post(BASE)
                .then()
                .extract().response();
    }

    @Step("Update book with id = {id}")
    public Response update(int id, Book book) {
        return given()
                .spec(requestSpecification)
                .body(book)
                .when()
                .put(BASE + "/" + id)
                .then()
                .extract().response();
    }

    @Step("Delete book with id = {id}")
    public Response delete(int id) {
        return given()
                .spec(requestSpecification)
                .when()
                .delete(BASE + "/" + id)
                .then()
                .extract().response();
    }
}
