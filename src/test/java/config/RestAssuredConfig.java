package config;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public class RestAssuredConfig {
    private static final String BASE_URL = "https://qa-stellarburgers.education-services.ru";

    public static RequestSpecification getBaseSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .addFilter(new RequestLoggingFilter())  // Логирование запросов
                .addFilter(new ResponseLoggingFilter()) // Логирование ответов
                .build();
    }

    // Метод для установки токена авторизации с проверкой на null
    public static RequestSpecification getAuthSpec(String accessToken) {
        if (accessToken == null) {
            throw new IllegalArgumentException("Access token cannot be null");
        }
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .addHeader("Authorization", accessToken) // Токен уже с "Bearer "
                .addFilter(new RequestLoggingFilter())
                .addFilter(new ResponseLoggingFilter())
                .build();
    }
}