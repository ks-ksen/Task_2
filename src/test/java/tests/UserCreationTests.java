package tests;

import client.UserClient;
import generator.TestDataGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import model.User;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import utils.TokenExtractor;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertEquals;

public class UserCreationTests {
    private UserClient userClient;
    private User testUser;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        testUser = TestDataGenerator.generateRandomUser();
        RestAssured.useRelaxedHTTPSValidation();
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @Description("Проверка успешного создания нового пользователя с уникальными данными")
    public void createUniqueUserSuccess() {
        var response = userClient.createUser(testUser);
        accessToken = TokenExtractor.getAccessToken(response); // Сохраняем для удаления

        stepCheckSuccessResponse(response, testUser);


    }

    @Test
    @Description("Проверка, что нельзя создать пользователя с уже используемым email")
    public void createDuplicateUserForbidden() {
        var responseFirst = userClient.createUser(testUser);
        accessToken = TokenExtractor.getAccessToken(responseFirst);

        //Пытаемся создать второго с теми же данными
        var responseSecond = userClient.createUser(testUser);

        stepCheckDuplicateUserResponse(responseSecond);
    }

    @Test
    @Description("Проверка валидации обязательных полей при регистрации")
    public void createUserWithoutEmailForbidden() {
        User incompleteUser = new User(null, testUser.getPassword(), testUser.getName());

        var response = userClient.createUser(incompleteUser);

        stepCheckMissingFieldResponse(response);
    }

    @Test
    @Description("Проверка валидации обязательных полей при регистрации")
    public void createUserWithoutPasswordForbidden() {
        User incompleteUser = new User(testUser.getEmail(), null, testUser.getName());

        var response = userClient.createUser(incompleteUser);

        stepCheckMissingFieldResponse(response);
    }

    @Test
    @Description("Проверка валидации обязательных полей при регистрации")
    public void createUserWithoutNameForbidden() {
        User incompleteUser = new User(testUser.getEmail(), testUser.getPassword(), null);

        var response = userClient.createUser(incompleteUser);

        stepCheckMissingFieldResponse(response);
    }

    @Step("Проверка успешного ответа при создании пользователя")
    private void stepCheckSuccessResponse(Response response, User expectedUser) {
        // Получаем email из ответа (сервер может привести к нижнему регистру)
        String actualEmail = response.jsonPath().getString("user.email");
        String actualName = response.jsonPath().getString("user.name");

        // Сравниваем, приводя ожидаемый email к нижнему регистру
        assertEquals("Email не совпадает", expectedUser.getEmail().toLowerCase(), actualEmail);
        assertEquals("Имя не совпадает", expectedUser.getName(), actualName);

        response.then()
                .statusCode(200)
                .body("success", is(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());
    }

    @Step("Проверка ответа при попытке создать дубликат пользователя")
    private void stepCheckDuplicateUserResponse(Response response) {
        response.then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", equalTo("User already exists"));
    }

    @Step("Проверка ответа при отсутствии обязательного поля")
    private void stepCheckMissingFieldResponse(Response response) {
        response.then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
}