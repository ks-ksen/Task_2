package tests;

import client.OrderClient;
import client.UserClient;
import generator.TestDataGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import model.Order;
import model.User;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import utils.TokenExtractor;

import static org.hamcrest.Matchers.*;

public class UserOrdersTests {
    private OrderClient orderClient;
    private UserClient userClient;
    private User testUser;
    private String accessToken;

    @Before
    public void setUp() {
        orderClient = new OrderClient();
        userClient = new UserClient();
        testUser = TestDataGenerator.generateRandomUser();

        var createResponse = userClient.createUser(testUser);
        accessToken = TokenExtractor.getAccessToken(createResponse);

        // Создаем хотя бы один заказ для пользователя, чтобы были данные
        Order order = new Order(TestDataGenerator.getValidIngredientIds());
        orderClient.createOrderWithAuth(accessToken, order);
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @Description("Проверка, что авторизованный пользователь получает список своих заказов")
    public void getUserOrdersWithAuthSuccess() {
        var response = orderClient.getUserOrdersWithAuth(accessToken);

        stepCheckUserOrdersResponse(response);
    }

    @Test
    @Description("Проверка, что неавторизованный пользователь не может получить заказы")
    public void getUserOrdersWithoutAuthUnauthorized() {
        var response = orderClient.getUserOrdersWithoutAuth();

        stepCheckUserOrdersWithoutAuth(response);
    }

    @Step("Проверка успешного получения заказов")
    private void stepCheckUserOrdersResponse(Response response) {
        response.then()
                .statusCode(200)
                .body("success", is(true))
                .body("orders", notNullValue())
                .body("orders.size()", greaterThan(0))
                .body("total", notNullValue())
                .body("totalToday", notNullValue());
    }

    @Step("Проверка ошибки при получении заказов без авторизации")
    private void stepCheckUserOrdersWithoutAuth(Response response) {
        response.then()
                .statusCode(401)
                .body("success", is(false))
                .body("message", equalTo("You should be authorised"));
    }
}