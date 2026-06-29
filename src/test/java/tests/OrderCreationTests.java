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

import java.util.List;

import static org.hamcrest.Matchers.*;

public class OrderCreationTests {
    private OrderClient orderClient;
    private UserClient userClient;
    private User testUser;
    private String accessToken;
    private List<String> validIngredients;
    private List<String> invalidIngredients;

    @Before
    public void setUp() {
        orderClient = new OrderClient();
        userClient = new UserClient();
        testUser = TestDataGenerator.generateRandomUser();

        // Получаем ID ингредиентов
        validIngredients = TestDataGenerator.getValidIngredientIds();
        invalidIngredients = TestDataGenerator.getInvalidIngredientIds();

        // Создаем пользователя для тестов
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
    @Description("Проверка создания заказа авторизованным пользователем с валидными ингредиентами")
    public void createOrderWithAuthSuccess() {
        Order order = new Order(validIngredients);

        var response = orderClient.createOrderWithAuth(accessToken, order);

        stepCheckOrderCreated(response);
    }

    @Test
    @Description("Проверка, что неавторизованный пользователь не может создать заказ")
    public void createOrderWithoutAuthUnauthorized() {
        Order order = new Order(validIngredients);

        var response = orderClient.createOrderWithoutAuth(order);

        stepCheckOrderWithoutAuth(response);
    }

    @Test
    @Description("Проверка, что запрос без ингредиентов возвращает ошибку")
    public void createOrderWithoutIngredientsBadRequest() {
        Order order = new Order(null);

        var response = orderClient.createOrderWithAuth(accessToken, order);

        stepCheckOrderWithoutIngredients(response);
    }

    @Test
    @Description("Проверка обработки невалидных ID ингредиентов")
    public void createOrderWithInvalidHashInternalError() {
        Order order = new Order(invalidIngredients);

        var response = orderClient.createOrderWithAuth(accessToken, order);

        // Проверяем, что сервер возвращает 500 Internal Server Error
        response.then()
                .statusCode(500);
    }

    @Test
    @Description("Проверка, что нельзя создать заказ только из булки")
    public void createOrderWithOnlyBunBadRequest() {
        // Берем только первый ингредиент (булку)
        List<String> onlyBun = List.of(validIngredients.get(0));
        Order order = new Order(onlyBun);

        var response = orderClient.createOrderWithAuth(accessToken, order);

        // Ожидаем ошибку, так как для бургера нужна минимум булка + начинка
        response.then()
                .statusCode(not(200));
    }

    @Step("Проверка успешного создания заказа")
    private void stepCheckOrderCreated(Response response) {
        response.then()
                .statusCode(200)
                .body("success", is(true))
                .body("order.number", notNullValue())
                .body("name", notNullValue())
                .body("order", notNullValue());
    }

    @Step("Проверка ошибки при создании заказа без авторизации")
    private void stepCheckOrderWithoutAuth(Response response) {
        response.then()
                .statusCode(401)
                .body("success", is(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Step("Проверка ошибки при создании заказа без ингредиентов")
    private void stepCheckOrderWithoutIngredients(Response response) {
        response.then()
                .statusCode(400)
                .body("success", is(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }
}