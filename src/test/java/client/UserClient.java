package client;

import io.restassured.response.Response;
import model.User;
import static io.restassured.RestAssured.given;
import config.RestAssuredConfig;

public class UserClient {

    public Response createUser(User user) {
        return given()
                .spec(RestAssuredConfig.getBaseSpec())
                .body(user)
                .when()
                .post("/api/auth/register");
    }

    public Response loginUser(User user) {
        return given()
                .spec(RestAssuredConfig.getBaseSpec())
                .body(user)
                .when()
                .post("/api/auth/login");
    }

    /**
     * Обновление данных пользователя с авторизацией
     * @param accessToken - токен авторизации (не должен быть null)
     * @param user - данные для обновления
     * @return Response
     */
    public Response updateUserWithAuth(String accessToken, User user) {
        // Проверяем, что токен не null
        if (accessToken == null) {
            throw new IllegalArgumentException("Access token cannot be null for authenticated request");
        }
        return given()
                .spec(RestAssuredConfig.getAuthSpec(accessToken))
                .body(user)
                .when()
                .patch("/api/auth/user");
    }

    /**
     * Обновление данных пользователя без авторизации
     * @param user - данные для обновления
     * @return Response
     */
    public Response updateUserWithoutAuth(User user) {
        return given()
                .spec(RestAssuredConfig.getBaseSpec())
                .body(user)
                .when()
                .patch("/api/auth/user");
    }

    // Удаление пользователя
    public Response deleteUser(String accessToken) {
        if (accessToken == null) {
            throw new IllegalArgumentException("Access token cannot be null for delete request");
        }
        return given()
                .spec(RestAssuredConfig.getAuthSpec(accessToken))
                .when()
                .delete("/api/auth/user");
    }
}