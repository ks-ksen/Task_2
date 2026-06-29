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

public class UserLoginTests {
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
    @Description("Проверка успешной авторизации зарегистрированного пользователя")
    public void loginExistingUserSuccess() {
        var response = userClient.loginUser(testUser);

        stepCheckSuccessLogin(response, testUser);
    }

    @Test
    @Description("Проверка, что система не пускает с неверным паролем")
    public void loginWithWrongPasswordUnauthorized() {
        User wrongPasswordUser = new User(testUser.getEmail(), "wrong_password", testUser.getName());

        var response = userClient.loginUser(wrongPasswordUser);

        stepCheckFailedLogin(response);
    }

    @Test
    @Description("Проверка, что система не пускает с неверным email")
    public void loginWithWrongEmailUnauthorized() {
        User wrongEmailUser = new User("wrong@email.com", testUser.getPassword(), testUser.getName());

        var response = userClient.loginUser(wrongEmailUser);

        stepCheckFailedLogin(response);
    }

    @Test
    @Description("Проверка, что email приводится к нижнему регистру при логине")
    public void loginWithUpperCaseEmailSuccess() {
        String upperCaseEmail = testUser.getEmail().toUpperCase();
        User userWithUpperCaseEmail = new User(upperCaseEmail, testUser.getPassword(), testUser.getName());

        var response = userClient.loginUser(userWithUpperCaseEmail);

        // Проверяем, что логин успешен, несмотря на регистр
        response.then()
                .statusCode(200)
                .body("success", is(true));

        String actualEmail = response.jsonPath().getString("user.email");
        assertEquals("Email должен быть в нижнем регистре", testUser.getEmail().toLowerCase(), actualEmail);
    }

    @Step("Проверка успешного логина")
    private void stepCheckSuccessLogin(Response response, User expectedUser) {
        String actualEmail = response.jsonPath().getString("user.email");
        String actualName = response.jsonPath().getString("user.name");

        assertEquals("Email не совпадает", expectedUser.getEmail().toLowerCase(), actualEmail);
        assertEquals("Имя не совпадает", expectedUser.getName(), actualName);

        response.then()
                .statusCode(200)
                .body("success", is(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());
    }

    @Step("Проверка неудачного логина (неверные данные)")
    private void stepCheckFailedLogin(Response response) {
        response.then()
                .statusCode(401)
                .body("success", is(false))
                .body("message", equalTo("email or password are incorrect"));
    }
}