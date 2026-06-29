package client;

import io.restassured.response.Response;
import model.Order;
import static io.restassured.RestAssured.given;
import config.RestAssuredConfig;

public class OrderClient {

    /**
     * Создание заказа без авторизации
     */
    public Response createOrderWithoutAuth(Order order) {
        return given()
                .spec(RestAssuredConfig.getBaseSpec())
                .body(order)
                .when()
                .post("/api/orders");
    }

    /**
     * Создание заказа с авторизацией
     */
    public Response createOrderWithAuth(String accessToken, Order order) {
        if (accessToken == null) {
            throw new IllegalArgumentException("Access token cannot be null for authenticated request");
        }
        return given()
                .spec(RestAssuredConfig.getAuthSpec(accessToken))
                .body(order)
                .when()
                .post("/api/orders");
    }

    /**
     * Получение заказов пользователя с авторизацией
     */
    public Response getUserOrdersWithAuth(String accessToken) {
        if (accessToken == null) {
            throw new IllegalArgumentException("Access token cannot be null for authenticated request");
        }
        return given()
                .spec(RestAssuredConfig.getAuthSpec(accessToken))
                .when()
                .get("/api/orders");
    }

    /**
     * Получение заказов пользователя без авторизации
     */
    public Response getUserOrdersWithoutAuth() {
        return given()
                .spec(RestAssuredConfig.getBaseSpec())
                .when()
                .get("/api/orders");
    }
}