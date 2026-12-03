package model;

import exception.InvalidInputException;

public class MealItem {

    private Food food;
    private double grams;

    public MealItem(Food food, double grams) throws InvalidInputException {
        if (grams <= 0 || grams > 2000) {
            throw new InvalidInputException("Quantity must be between 1 and 2000 g.");
        }
        this.food = food;
        this.grams = grams;
    }

    public double getCalories() { return food.getCalories() * grams / 100; }
    public double getProtein() { return food.getProtein() * grams / 100; }
    public double getCarbs() { return food.getCarbs() * grams / 100; }
    public double getFat() { return food.getFat() * grams / 100; }

    public Food getFood() { return food; }
    public double getGrams() { return grams; }

    public String toString() {
        return Math.round(grams) + " g " + food.getName() + " (" + Math.round(getCalories()) + " kcal, P "
                + Math.round(getProtein()) + " g, C " + Math.round(getCarbs()) + " g, F " + Math.round(getFat()) + " g)";
    }
}
