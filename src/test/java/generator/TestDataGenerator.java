package generator;

import client.IngredientsClient;
import model.User;
import org.apache.commons.lang3.RandomStringUtils;

import java.util.Arrays;
import java.util.List;

public class TestDataGenerator {
    private static final IngredientsClient ingredientsClient = new IngredientsClient();

    // Генерация уникального пользователя
    public static User generateRandomUser() {
        String email = RandomStringUtils.randomAlphanumeric(10) + "@test.com";
        String password = RandomStringUtils.randomAlphanumeric(10);
        String name = RandomStringUtils.randomAlphanumeric(10);
        return new User(email, password, name);
    }

    /**
     * Получение валидных ID ингредиентов с сервера
     * @return List<String> с ID ингредиентов
     */
    public static List<String> getValidIngredientIds() {
        String[] ids = ingredientsClient.getValidIngredientIds();
        return Arrays.asList(ids);
    }

    /**
     * Получение невалидного хеша ингредиента
     * @return List<String> с невалидными ID
     */
    public static List<String> getInvalidIngredientIds() {
        return Arrays.asList(
                ingredientsClient.getInvalidIngredientId(),
                "another_invalid_hash"
        );
    }
}