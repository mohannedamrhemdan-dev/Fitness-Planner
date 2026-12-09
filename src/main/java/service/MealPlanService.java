package service;

import exception.InvalidInputException;
import model.Food;
import model.Meal;
import model.MealItem;
import model.MealPlan;
import model.User;

import java.time.LocalDate;
import java.util.ArrayList;

public class MealPlanService {

    private String[] mealNames = {"Breakfast", "Lunch", "Snack", "Dinner"};
    private double[] mealShares = {0.25, 0.35, 0.10, 0.30};

    public MealPlan generatePlan(User user, FoodDatabase database, NutritionService nutrition, LocalDate date) {
        ArrayList<Food> proteins = database.getByCategory(Food.Category.PROTEIN);
        ArrayList<Food> carbs = database.getByCategory(Food.Category.CARB);
        ArrayList<Food> fruitVeg = database.getByCategory(Food.Category.FRUIT_VEG);
        if (proteins.isEmpty() || carbs.isEmpty() || fruitVeg.isEmpty()) {
            throw new InvalidInputException("The database needs at least one protein, carb and fruit/vegetable.");
        }

        int dailyCalories = nutrition.getTargetCalories(user);
        int day = date.getDayOfYear();
        MealPlan plan = new MealPlan(date);

        for (int m = 0; m < mealNames.length; m++) {
            Meal meal = new Meal(mealNames[m]);
            double mealCalories = dailyCalories * mealShares[m];

            Food protein = proteins.get((day + m) % proteins.size());
            Food fruit = fruitVeg.get((day + m * 3) % fruitVeg.size());
            Food carb = carbs.get((day * 2 + m) % carbs.size());

            meal.addItem(new MealItem(protein, gramsFor(protein, mealCalories * 0.35)));
            meal.addItem(new MealItem(fruit, gramsFor(fruit, mealCalories * 0.15)));
            meal.addItem(new MealItem(carb, gramsFor(carb, mealCalories - meal.getCalories())));
            plan.addMeal(meal);
        }
        return plan;
    }

    private double gramsFor(Food food, double calories) {
        double grams = Math.round(calories / food.getCalories() * 100 / 10) * 10;
        return Math.max(grams, 10);
    }
}