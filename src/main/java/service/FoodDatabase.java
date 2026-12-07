
package service;

import exception.FoodNotFoundException;
import exception.InvalidInputException;
import model.Food;

import java.util.ArrayList;

public class FoodDatabase {

    private final ArrayList<Food> foods = new ArrayList<>();

    public void addFood(Food food) {

        if (food == null) {
            throw new InvalidInputException("Food cannot be null.");
        }

        for (Food f : foods) {
            if (f.getName().equalsIgnoreCase(food.getName())) {
                throw new InvalidInputException(
                        food.getName() + " is already in the database."
                );
            }
        }

        foods.add(food);
    }

    public Food findFood(String name) {

        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Food name cannot be empty.");
        }

        for (Food f : foods) {
            if (f.getName().equalsIgnoreCase(name.trim())) {
                return f;
            }
        }

        throw new FoodNotFoundException(name);
    }

    public ArrayList<Food> search(String word) {

        ArrayList<Food> results = new ArrayList<>();

        if (word == null || word.trim().isEmpty()) {
            return results;
        }

        for (Food f : foods) {
            if (f.getName().toLowerCase()
                    .contains(word.trim().toLowerCase())) {
                results.add(f);
            }
        }

        return results;
    }

    public ArrayList<Food> getByCategory(Food.Category category) {

        ArrayList<Food> results = new ArrayList<>();

        for (Food f : foods) {
            if (f.getCategory() == category) {
                results.add(f);
            }
        }

        return results;
    }

    public ArrayList<Food> getAllFoods() {
        return new ArrayList<>(foods);
    }
}
