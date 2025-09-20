package app.tests;

import app.base.BaseTest;
import app.clients.AuthorsClient;
import app.models.Author;
import io.qameta.allure.*;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.SkipException;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Bookstore API")
@Feature("Authors")
public class AuthorsTest extends BaseTest {

    private final AuthorsClient authorsClient = new AuthorsClient();
    private boolean writesSupported;

    private static int generateRandomId() {
        return ThreadLocalRandom.current().nextInt(10_000, 99_999);
    }

    @BeforeClass(alwaysRun = true)
    @Step("Probe whether the target API supports write operations (POST/PUT/DELETE)")
    public void detectWriteSupport() {
        Author probe = Author.builder()
                .id(generateRandomId())
                .firstName("Write")
                .lastName("Probe")
                .build();

        int code = authorsClient.create(probe).statusCode();
        writesSupported = !(code == 404 || code == 405 || code == 501);
    }

    @Test(description = "GET /Authors should return 200 and a non-empty list")
    @Story("GET /Authors (List)")
    @Severity(SeverityLevel.NORMAL)
    public void shouldListAuthorsSuccessfully() {
        Response response = authorsClient.list();
        response.then().statusCode(200);

        List<?> list = response.jsonPath().getList("$");
        assertThat(list)
                .as("Authors list should not be empty")
                .isNotNull()
                .isNotEmpty();
    }

    @Test(description = "GET /Authors/{id} should return 200 for a valid existing id")
    @Story("GET /Authors/{id} (Fetch)")
    @Severity(SeverityLevel.NORMAL)
    public void shouldGetAuthorByValidId() {
        Response listResponse = authorsClient.list().then().statusCode(200).extract().response();
        JsonPath jp = listResponse.jsonPath();
        List<Map<String, Object>> items = jp.getList("$");
        assertThat(items).isNotEmpty();

        int validId = ((Number) items.get(0).get("id")).intValue();

        authorsClient.get(validId)
                .then().statusCode(200);
    }

    @Test(description = "GET /Authors/{id} should return 4xx for an invalid/nonexistent id")
    @Story("GET /Authors/{id} (Fetch)")
    @Severity(SeverityLevel.MINOR)
    public void shouldReturn4xxForInvalidAuthorId() {
        int statusCode = authorsClient.get(-1).statusCode();
        assertThat(statusCode).isIn(400, 404);
    }

    @Test(description = "POST /Authors should create a new author (skips if writes unsupported)")
    @Story("POST /Authors (Create)")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldCreateAuthorSuccessfully() {
        if (!writesSupported) throw new SkipException("Writes not supported on target BASE_URL");

        Author author = Author.builder()
                .id(generateRandomId())
                .firstName("John")
                .lastName("Doe")
                .build();

        authorsClient.create(author).then().statusCode(200);
    }

    @Test(description = "POST /Authors with invalid body should return client error (skips if writes unsupported)")
    @Story("POST /Authors (Create)")
    @Severity(SeverityLevel.NORMAL)
    public void shouldRejectInvalidCreateBody() {
        if (!writesSupported) throw new SkipException("Writes not supported on target BASE_URL");

        Author invalid = Author.builder()
                .id(generateRandomId())
                .firstName("")      // empty
                .lastName(null)     // null
                .build();

        int code = authorsClient.create(invalid).statusCode();
        assertThat(code).isIn(400, 415, 422);
    }

    @Test(description = "PUT /Authors/{id} should update an existing author (skips if writes unsupported)")
    @Story("PUT /Authors/{id} (Update)")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldUpdateAuthorSuccessfully() {
        if (!writesSupported) throw new SkipException("Writes not supported on target BASE_URL");

        Author toCreate = Author.builder()
                .id(generateRandomId())
                .firstName("Jane")
                .lastName("Smith")
                .build();
        authorsClient.create(toCreate).then().statusCode(200);

        toCreate.setLastName("Smith Jr");
        authorsClient.update(toCreate.getId(), toCreate)
                .then().statusCode(200);
    }

    @Test(description = "PUT /Authors/{id} on a nonexistent id should return 4xx (skips if writes unsupported)")
    @Story("PUT /Authors/{id} (Update)")
    @Severity(SeverityLevel.NORMAL)
    public void shouldReturn4xxWhenUpdatingNonexistentAuthor() {
        if (!writesSupported) throw new SkipException("Writes not supported on target BASE_URL");

        Author payload = Author.builder()
                .id(generateRandomId())
                .firstName("Ghost")
                .lastName("User")
                .build();

        int code = authorsClient.update(999999999, payload).statusCode();
        assertThat(code).isIn(400, 404);
    }

    @Test(description = "DELETE /Authors/{id} should delete an existing author (skips if writes unsupported)")
    @Story("DELETE /Authors/{id} (Delete)")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldDeleteAuthorSuccessfully() {
        if (!writesSupported) throw new SkipException("Writes not supported on target BASE_URL");

        Author toCreate = Author.builder()
                .id(generateRandomId())
                .firstName("To")
                .lastName("Delete")
                .build();

        authorsClient.create(toCreate).then().statusCode(200);
        authorsClient.delete(toCreate.getId()).then().statusCode(200);
    }

    @Test(description = "DELETE /Authors/{id} on a nonexistent id should return 4xx (skips if writes unsupported)")
    @Story("DELETE /Authors/{id} (Delete)")
    @Severity(SeverityLevel.MINOR)
    public void shouldReturn4xxWhenDeletingNonexistentAuthor() {
        if (!writesSupported) throw new SkipException("Writes not supported on target BASE_URL");

        int code = authorsClient.delete(-1).statusCode();
        assertThat(code).isIn(400, 404);
    }
}
