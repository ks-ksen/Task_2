package client;

import io.restassured.response.Response;
import static io.restassured.RestAssured.given;
import config.RestAssuredConfig;

public class IngredientsClient {

    public Response getIngredients() {
        return given()
                .spec(RestAssuredConfig.getBaseSpec())
                .when()
                .get("/api/ingredients");
    }

    /**
     * Получение ID первого попавшегося ингредиента каждого типа
     * Полезно для формирования заказа
     * @return массив из двух ID ингредиентов (булка + начинка)
     */
    public String[] getValidIngredientIds() {
        Response response = getIngredients();
        response.then().statusCode(200);

        // Извлекаем ID ингредиентов из ответа
        // Структура ответа: { "success": true, "data": [ { "_id": "...", "name": "...", "type": "..." } ] }
        var ingredients = response.jsonPath().getList("data");

        String bunId = null;
        String mainId = null;
        String sauceId = null;

        // Проходим по всем ингредиентам, чтобы найти по одному каждого типа
        for (int i = 0; i < ingredients.size(); i++) {
            String type = response.jsonPath().getString("data[" + i + "].type");
            String id = response.jsonPath().getString("data[" + i + "]._id");

            if ("bun".equals(type) && bunId == null) {
                bunId = id;
            } else if ("main".equals(type) && mainId == null) {
                mainId = id;
            } else if ("sauce".equals(type) && sauceId == null) {
                sauceId = id;
            }

            // Если нашли все три типа, выходим из цикла
            if (bunId != null && mainId != null && sauceId != null) {
                break;
            }
        }

        // Возвращаем массив: [булка, начинка] (для заказа нужна минимум 1 булка + 1 начинка)
        // Если какой-то тип не найден, используем первый попавшийся ID
        if (bunId == null) {
            bunId = response.jsonPath().getString("data[0]._id");
        }
        if (mainId == null) {
            mainId = response.jsonPath().getString("data[1]._id");
        }
        if (sauceId == null && mainId == null) {
            // Если нет ни main ни sauce, берем второй ингредиент как начинку
            mainId = response.jsonPath().getString("data[1]._id");
        }

        // Для тестов обычно достаточно 2 ингредиентов: булка + что-то еще
        // Но для надежности вернем булку и первый попавшийся не-булку
        String secondIngredient = mainId != null ? mainId : sauceId;
        if (secondIngredient == null && ingredients.size() > 1) {
            secondIngredient = response.jsonPath().getString("data[1]._id");
        }

        return new String[]{bunId, secondIngredient};
    }

    /**
     * Получение невалидного хеша ингредиента для негативных тестов
     * @return строка с невалидным ID
     */
    public String getInvalidIngredientId() {
        return "invalid_hash_12345";
    }
}