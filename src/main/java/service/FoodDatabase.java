package service;

import exception.FoodNotFoundException;
import exception.InvalidInputException;
import model.Food;

import java.util.ArrayList;
import java.util.HashMap;

public class FoodDatabase {

    private HashMap<String, Food> foods = new HashMap<>();

    public void addFood(Food food) {
        String key = food.getName().toLowerCase();
        if (foods.containsKey(key)) {
            throw new InvalidInputException(food.getName() + " is already in the database.");
        }
        foods.put(key, food);
    }

    public Food findFood(String name) {
        Food food = foods.get(name.trim().toLowerCase());
        if (food == null) {
            throw new FoodNotFoundException(name);
        }
        return food;
    }

    public ArrayList<Food> search(String keyword) {
        ArrayList<Food> results = new ArrayList<>();
        for (Food food : foods.values()) {
            if (food.getName().toLowerCase().contains(keyword.trim().toLowerCase())) {
                results.add(food);
            }
        }
        return results;
    }

    public ArrayList<Food> getByCategory(Food.Category category) {
        ArrayList<Food> results = new ArrayList<>();
        for (Food food : foods.values()) {
            if (food.getCategory() == category) {
                results.add(food);
            }
        }
        return results;
    }

    public ArrayList<Food> getAllFoods() {
        ArrayList<Food> results = new ArrayList<>();
        for (Food food : foods.values()) {
            results.add(food);
        }
        return results;
    }
}