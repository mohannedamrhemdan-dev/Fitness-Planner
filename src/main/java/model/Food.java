package model;

import exception.InvalidInputException;


public class Food {

    public enum Category { PROTEIN, CARB, FRUIT_VEG }

    private String name;
    private Category category;
    private double calories;
    private double protein;
    private double carbs;
    private double fat;

    public Food(String name, Category category, double calories, double protein, double carbs, double fat)
            throws InvalidInputException {
        if (name == null || name.trim().isEmpty() || name.contains(",")) {
            throw new InvalidInputException("Food name cannot be empty or contain commas.");
        }
        if (calories <= 0 || protein < 0 || carbs < 0 || fat < 0) {
            throw new InvalidInputException("Nutrition values cannot be negative.");
        }
        this.name = name.trim();
        this.category = category;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
    }

    public String getName() { return name; }
    public Category getCategory() { return category; }
    public double getCalories() { return calories; }
    public double getProtein() { return protein; }
    public double getCarbs() { return carbs; }
    public double getFat() { return fat; }

    public String toString() {
        return name + " [" + category + "] per 100 g: " + calories + " kcal, P " + protein
                + " g, C " + carbs + " g, F " + fat + " g";
    }
}
