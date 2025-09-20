package app.tests;

import app.base.BaseTest;
import app.clients.BooksClient;
import app.models.Book;
import io.qameta.allure.*;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.SkipException;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Bookstore API")
@Feature("Books")
public class BooksTest extends BaseTest {

    private final BooksClient booksClient = new BooksClient();
    private boolean writesSupported;

    private static int generateRandomId() {
        return ThreadLocalRandom.current().nextInt(10_000, 99_999);
    }

    @BeforeClass(alwaysRun = true)
    @Step("Probe whether the target API supports write operations (POST/PUT/DELETE)")
    public void detectWriteSupport() {
        Book probe = Book.builder()
                .id(generateRandomId())
                .title("Write-Probe")
                .description("probe")
                .pageCount(1)
                .excerpt("probe")
                .publishDate(OffsetDateTime.now().toString())
                .build();

        int code = booksClient.create(probe).statusCode();
        writesSupported = !(code == 404 || code == 405 || code == 501);
    }

    @Test(description = "GET /Books should return 200 and a non-empty list")
    @Story("GET /Books (List)")
    @Severity(SeverityLevel.NORMAL)
    public void shouldListBooksSuccessfully() {
        Response response = booksClient.list();
        response.then().statusCode(200);

        List<?> list = response.jsonPath().getList("$");
        assertThat(list)
                .as("Books list should not be empty")
                .isNotNull()
                .isNotEmpty();
    }

    @Test(description = "GET /Books/{id} should return 200 for a valid existing id")
    @Story("GET /Books/{id} (Fetch)")
    @Severity(SeverityLevel.NORMAL)
    public void shouldGetBookByValidId() {
        // Use first id from list as a known-good id
        Response listResponse = booksClient.list().then().statusCode(200).extract().response();
        JsonPath jp = listResponse.jsonPath();
        List<Map<String, Object>> items = jp.getList("$");
        assertThat(items).isNotEmpty();

        int validId = ((Number) items.get(0).get("id")).intValue();

        booksClient.get(validId)
                .then().statusCode(200);
    }

    @Test(description = "GET /Books/{id} should return 4xx for an invalid/nonexistent id")
    @Story("GET /Books/{id} (Fetch)")
    @Severity(SeverityLevel.MINOR)
    public void shouldReturn4xxForInvalidBookId() {
        int statusCode = booksClient.get(-1).statusCode();
        assertThat(statusCode).isIn(400, 404);
    }

    @Test(description = "POST /Books should create a new book (skips if writes unsupported)")
    @Story("POST /Books (Create)")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldCreateBookSuccessfully() {
        if (!writesSupported) throw new SkipException("Writes not supported on target BASE_URL");

        Book request = Book.builder()
                .id(generateRandomId())
                .title("API Test " + System.currentTimeMillis())
                .description("desc")
                .pageCount(111)
                .excerpt("excerpt")
                .publishDate(OffsetDateTime.now().toString())
                .build();

        Response createResponse = booksClient.create(request);
        createResponse.then().statusCode(200);
        Book created = createResponse.as(Book.class);

        assertThat(created.getId()).isEqualTo(request.getId());
        assertThat(created.getTitle()).isEqualTo(request.getTitle());
    }

    @Test(description = "POST /Books with an invalid body should return client error (skips if writes unsupported)")
    @Story("POST /Books (Create)")
    @Severity(SeverityLevel.NORMAL)
    public void shouldRejectInvalidCreateBody() {
        if (!writesSupported) throw new SkipException("Writes not supported on target BASE_URL");

        Book invalid = Book.builder()
                .id(generateRandomId())
                .title("")
                .description(null)
                .pageCount(-1)
                .excerpt("")
                .publishDate("not-a-date")
                .build();

        int code = booksClient.create(invalid).statusCode();
        assertThat(code).isIn(400, 415, 422);
    }

    @Test(description = "PUT /Books/{id} should update an existing book (skips if writes unsupported)")
    @Story("PUT /Books/{id} (Update)")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldUpdateBookSuccessfully() {
        if (!writesSupported) throw new SkipException("Writes not supported on target BASE_URL");

        // Create
        Book toCreate = Book.builder()
                .id(generateRandomId())
                .title("Updatable")
                .description("desc")
                .pageCount(50)
                .excerpt("ex")
                .publishDate(OffsetDateTime.now().toString())
                .build();
        booksClient.create(toCreate).then().statusCode(200);

        // Update
        Book toUpdate = Book.builder()
                .id(toCreate.getId())
                .title("Updatable (updated)")
                .description(toCreate.getDescription())
                .pageCount(toCreate.getPageCount() + 1)
                .excerpt(toCreate.getExcerpt())
                .publishDate(toCreate.getPublishDate())
                .build();

        booksClient.update(toCreate.getId(), toUpdate)
                .then().statusCode(200);
    }

    @Test(description = "PUT /Books/{id} on a nonexistent id should return 4xx (skips if writes unsupported)")
    @Story("PUT /Books/{id} (Update)")
    @Severity(SeverityLevel.NORMAL)
    public void shouldReturn4xxWhenUpdatingNonexistentBook() {
        if (!writesSupported) throw new SkipException("Writes not supported on target BASE_URL");

        Book payload = Book.builder()
                .id(generateRandomId())
                .title("Does Not Exist")
                .description("desc")
                .pageCount(1)
                .excerpt("ex")
                .publishDate(OffsetDateTime.now().toString())
                .build();

        int code = booksClient.update(999_999_999, payload).statusCode();
        assertThat(code).isIn(400, 404);
    }

    @Test(description = "DELETE /Books/{id} should delete an existing book (skips if writes unsupported)")
    @Story("DELETE /Books/{id} (Delete)")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldDeleteBookSuccessfully() {
        if (!writesSupported) throw new SkipException("Writes not supported on target BASE_URL");

        Book toCreate = Book.builder()
                .id(generateRandomId())
                .title("Deletable")
                .description("desc")
                .pageCount(10)
                .excerpt("ex")
                .publishDate(OffsetDateTime.now().toString())
                .build();

        booksClient.create(toCreate).then().statusCode(200);
        booksClient.delete(toCreate.getId()).then().statusCode(200);
    }

    @Test(description = "DELETE /Books/{id} on a nonexistent id should return 4xx (skips if writes unsupported)")
    @Story("DELETE /Books/{id} (Delete)")
    @Severity(SeverityLevel.MINOR)
    public void shouldReturn4xxWhenDeletingNonexistentBook() {
        if (!writesSupported) throw new SkipException("Writes not supported on target BASE_URL");

        int code = booksClient.delete(999_999_999).statusCode();
        assertThat(code).isIn(400, 404);
    }
}
