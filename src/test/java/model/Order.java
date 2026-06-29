package model;

import java.util.List;

// Модель заказа
public class Order {
    private List<String> ingredients;

    public Order() {}

    public Order(List<String> ingredients) {
        this.ingredients = ingredients;
    }

    public List<String> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<String> ingredients) {
        this.ingredients = ingredients;
    }
}