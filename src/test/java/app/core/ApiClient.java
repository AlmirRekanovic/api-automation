package app.core;

import app.config.Config;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public class ApiClient {

    protected final RequestSpecification requestSpecification;

    public ApiClient() {
        RequestSpecBuilder requestSpecBuilder = new RequestSpecBuilder()
                .setBaseUri(Config.BASE_URL)
                .setAccept(ContentType.JSON)
                .setContentType(ContentType.JSON)
                .setRelaxedHTTPSValidation()
                .addFilter(new AllureRestAssured());

        if (Config.LOG_HTTP) {
            requestSpecBuilder.addFilter(new RequestLoggingFilter(LogDetail.ALL));
            requestSpecBuilder.addFilter(new ResponseLoggingFilter(LogDetail.ALL));
        }

        if (!Config.API_TOKEN.isBlank()) {
            requestSpecBuilder.addHeader("Authorization", "Bearer " + Config.API_TOKEN);
        }

        this.requestSpecification = requestSpecBuilder.build();
    }
}
