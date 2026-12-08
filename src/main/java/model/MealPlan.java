package model;

import exception.InvalidInputException;

import java.time.LocalDate;
import java.util.ArrayList;

public class MealPlan {

    private LocalDate date;
    private ArrayList<Meal> meals = new ArrayList<>();

    public MealPlan(LocalDate date) {
        this.date = date;
    }

    public void addMeal(Meal meal) {
        meals.add(meal);
    }

    public Meal getMeal(int index) throws InvalidInputException {
        if (index < 0 || index >= meals.size()) {
            throw new InvalidInputException("There is no meal number " + (index + 1) + ".");
        }
        return meals.get(index);
    }

    public Meal getDayTotal() {
        Meal total = new Meal("Day total");
        for (Meal meal : meals) {
            for (MealItem item : meal.getItems()) {
                total.addItem(item);
            }
        }
        return total;
    }
    public double getCalories() {
        double total = 0;
        for (Meal meal : meals) {
            total += meal.getCalories();
        }
        return total;
    }

    public LocalDate getDate() { return date; }
    public ArrayList<Meal> getMeals() { return meals; }
}
