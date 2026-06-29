package tests;

import client.UserClient;
import generator.TestDataGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import model.User;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import utils.TokenExtractor;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertEquals;

public class UserUpdateTests {
    private UserClient userClient;
    private User testUser;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        testUser = TestDataGenerator.generateRandomUser();
        var createResponse = userClient.createUser(testUser);
        accessToken = TokenExtractor.getAccessToken(createResponse);
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @Description("Проверка, что авторизованный пользователь может изменить email")
    public void updateUserEmailWithAuthSuccess() {
        String newEmail = "new_" + TestDataGenerator.generateRandomUser().getEmail();
        User updatedUser = new User(newEmail, testUser.getPassword(), testUser.getName());

        var response = userClient.updateUserWithAuth(accessToken, updatedUser);

        stepCheckSuccessUpdate(response, updatedUser);
    }

    @Test
    @Description("Проверка, что авторизованный пользователь может изменить имя")
    public void updateUserNameWithAuthSuccess() {
        String newName = "NewName_" + System.currentTimeMillis();
        User updatedUser = new User(testUser.getEmail(), testUser.getPassword(), newName);

        var response = userClient.updateUserWithAuth(accessToken, updatedUser);

        stepCheckSuccessUpdate(response, updatedUser);
    }

    @Test
    @Description("Проверка, что авторизованный пользователь может изменить пароль")
    public void updateUserPasswordWithAuthSuccess() {
        String newPassword = "new_password_" + System.currentTimeMillis();
        User updatedUser = new User(testUser.getEmail(), newPassword, testUser.getName());

        var response = userClient.updateUserWithAuth(accessToken, updatedUser);

        response.then()
                .statusCode(200)
                .body("success", is(true));

        String actualEmail = response.jsonPath().getString("user.email");
        String actualName = response.jsonPath().getString("user.name");

        assertEquals("Email должен остаться прежним", testUser.getEmail().toLowerCase(), actualEmail);
        assertEquals("Имя должно остаться прежним", testUser.getName(), actualName);
    }

    @Test
    @Description("Проверка, что неавторизованный пользователь не может изменить данные")
    public void updateUserWithoutAuthUnauthorized() {
        User updatedUser = new User("new_email@test.com", "new_password", "NewName");

        //метод без авторизации
        var response = userClient.updateUserWithoutAuth(updatedUser);

        stepCheckUpdateWithoutAuth(response);
    }

    @Step("Проверка успешного обновления данных пользователя")
    private void stepCheckSuccessUpdate(Response response, User expectedUser) {
        String actualEmail = response.jsonPath().getString("user.email");
        String actualName = response.jsonPath().getString("user.name");

        // Email приводим к нижнему регистру для сравнения
        assertEquals("Email не совпадает", expectedUser.getEmail().toLowerCase(), actualEmail);
        assertEquals("Имя не совпадает", expectedUser.getName(), actualName);

        response.then()
                .statusCode(200)
                .body("success", is(true));
    }

    @Step("Проверка ошибки при обновлении без авторизации")
    private void stepCheckUpdateWithoutAuth(Response response) {
        response.then()
                .statusCode(401)
                .body("success", is(false))
                .body("message", equalTo("You should be authorised"));
    }
}