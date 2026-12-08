package ui;

import exception.InvalidInputException;
import model.CheckIn;
import model.Exercise;
import model.Food;
import model.Meal;
import model.MealItem;
import model.MealPlan;
import model.User;
import repository.FileRepository;
import service.FoodDatabase;
import service.MealPlanService;
import service.NutritionService;
import service.ProgressService;
import service.RecoveryService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

// Console menu: it reads input and prints results. The calculations are done in the service package.
public class Main {

    private static Scanner scanner = new Scanner(System.in);
    private static FileRepository repository = new FileRepository("data");
    private static FoodDatabase foods = new FoodDatabase();
    private static NutritionService nutrition = new NutritionService();
    private static MealPlanService mealPlanner = new MealPlanService();
    private static RecoveryService recovery = new RecoveryService();
    private static ProgressService progress = new ProgressService();
    private static User user;

    public static void main(String[] args) {
        System.out.println("Fitness & Nutrition Planner");
        repository.loadFoods(foods);
        user = repository.loadUser(foods);
        if (user == null) {
            System.out.println("Welcome! Please register first.");
            registerOrEdit();
        } else {
            System.out.println("Welcome back, " + user.getName() + "!");
        }

        int choice = -1;
        while (choice != 0) {
            System.out.println("\n----------- MENU -----------");
            System.out.println(" 1. View profile             2. Edit profile");
            System.out.println(" 3. Daily calorie targets    4. Search foods");
            System.out.println(" 5. Add food to database     6. Generate today's meal plan");
            System.out.println(" 7. View meal plan           8. Replace food in meal plan");
            System.out.println(" 9. Log food I ate today    10. Compare today's intake with targets");
            System.out.println("11. Record workout          12. Workout history");
            System.out.println("13. Record weight           14. Weekly progress");
            System.out.println("15. Recovery check-in        0. Exit");
            choice = readInt("Choose: ", 0, 15);
            try {
                if (choice == 1) System.out.println(user);
                else if (choice == 2) registerOrEdit();
                else if (choice == 3) showTargets();
                else if (choice == 4) searchFoods();
                else if (choice == 5) addFood();
                else if (choice == 6) generatePlan();
                else if (choice == 7) showPlan();
                else if (choice == 8) replaceFood();
                else if (choice == 9) logFood();
                else if (choice == 10) System.out.print(nutrition.compareWithTargets(user, user.getFoodLog(LocalDate.now())));
                else if (choice == 11) recordWorkout();
                else if (choice == 12) workoutHistory();
                else if (choice == 13) recordWeight();
                else if (choice == 14) System.out.print(progress.weeklyReport(user, LocalDate.now()));
                else if (choice == 15) recoveryCheckIn();
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye! Your data is saved in the data folder.");
    }


    private static void registerOrEdit() {
        while (true) {
            try {
                String name = readText("Name: ");
                int age = readInt("Age: ", 15, 80);
                int g = readInt("Gender (1 male, 2 female): ", 1, 2);
                double height = readDouble("Height (cm): ", 120, 230);
                double weight = readDouble("Weight (kg): ", 30, 250);
                int a = readInt("Activity (1 sedentary, 2 light, 3 moderate, 4 active): ", 1, 4);
                int go = readInt("Goal (1 lose weight, 2 maintain, 3 gain muscle): ", 1, 3);

                // values() gives all the enum constants as an array, so number 1 is index 0
                User.Gender gender = User.Gender.values()[g - 1];
                User.ActivityLevel activity = User.ActivityLevel.values()[a - 1];
                User.Goal goal = User.Goal.values()[go - 1];

                if (user == null) {
                    user = new User(name, age, gender, height, weight, activity, goal);
                } else {
                    user.update(name, age, gender, height, weight, activity, goal);
                }
                user.addWeight(LocalDate.now(), weight);
                repository.saveUser(user);
                System.out.println("Saved: " + user);
                return;
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage() + " Please try again.");
            }
        }
    }

    private static void showTargets() {
        System.out.println("BMR (at rest): " + Math.round(nutrition.getBmr(user)) + " kcal");
        System.out.println("TDEE (with activity): " + Math.round(nutrition.getTdee(user)) + " kcal");
        System.out.println("Target for goal " + user.getGoal() + ": " + nutrition.getTargetCalories(user) + " kcal");
        System.out.println("Protein " + nutrition.getTargetProtein(user) + " g, Carbs "
                + nutrition.getTargetCarbs(user) + " g, Fat " + nutrition.getTargetFat(user) + " g");
    }

    // ---------------- foods ----------------

    // searches by name and lets the user pick one result
    private static Food selectFood() {
        ArrayList<Food> results = foods.search(readText("Search food name: "));
        if (results.isEmpty()) {
            throw new InvalidInputException("No food matches your search.");
        }
        for (int i = 0; i < results.size(); i++) {
            System.out.println((i + 1) + ". " + results.get(i));
        }
        return results.get(readInt("Choose a food: ", 1, results.size()) - 1);
    }

    private static void searchFoods() {
        Food food = selectFood();
        double grams = readDouble("Quantity in grams: ", 1, 2000);
        System.out.println(new MealItem(food, grams));
    }

    private static void addFood() {
        String name = readText("Food name: ");
        int c = readInt("Category (1 protein, 2 carb, 3 fruit/veg): ", 1, 3);
        System.out.println("Enter values per 100 g:");
        double calories = readDouble("Calories: ", 1, 900);
        double protein = readDouble("Protein: ", 0, 100);
        double carbs = readDouble("Carbs: ", 0, 100);
        double fat = readDouble("Fat: ", 0, 100);
        Food food = new Food(name, Food.Category.values()[c - 1], calories, protein, carbs, fat);
        foods.addFood(food);
        repository.saveFoods(foods);
        System.out.println("Added: " + food);
    }

    // ---------------- meal plan ----------------

    private static void generatePlan() {
        user.setMealPlan(mealPlanner.generatePlan(user, foods, nutrition, LocalDate.now()));
        repository.saveUser(user);
        showPlan();
    }

    private static void showPlan() {
        MealPlan plan = user.getMealPlan();
        if (plan == null) {
            throw new InvalidInputException("No meal plan yet. Generate one first.");
        }
        System.out.println("Meal plan for " + plan.getDate() + " (target " + nutrition.getTargetCalories(user) + " kcal)");
        for (int m = 0; m < plan.getMeals().size(); m++) {
            Meal meal = plan.getMeals().get(m);
            System.out.println((m + 1) + ". " + meal.getName() + ": " + meal.totalsText());
            for (int i = 0; i < meal.getItems().size(); i++) {
                System.out.println("     " + (i + 1) + ") " + meal.getItems().get(i));
            }
        }
        System.out.println("Day total: " + plan.getDayTotal().totalsText());
    }

    private static void replaceFood() {
        showPlan();
        Meal meal = user.getMealPlan().getMeal(readInt("Meal number: ", 1, 9) - 1);
        int item = readInt("Item number to replace: ", 1, 9) - 1;
        Food food = selectFood();
        double grams = readDouble("Quantity in grams: ", 1, 2000);
        meal.replaceItem(item, new MealItem(food, grams));
        repository.saveUser(user);
        System.out.println("Replaced. " + meal.getName() + " is now: " + meal.totalsText());
    }

    private static void logFood() {
        Food food = selectFood();
        MealItem item = new MealItem(food, readDouble("Quantity in grams: ", 1, 2000));
        user.getFoodLog(LocalDate.now()).addItem(item);
        repository.saveUser(user);
        System.out.println("Logged: " + item);
    }

    // ---------------- workouts ----------------

    private static void recordWorkout() {
        int t = readInt("Type (1 cardio, 2 strength): ", 1, 2);
        String name = readText("Exercise name: ");
        int minutes = readInt("Duration (minutes): ", 1, 300);
        int intensity = readInt("Intensity (1 low, 2 medium, 3 high): ", 1, 3);
        String type = "CARDIO";
        double distance = 0;
        int sets = 0;
        int reps = 0;
        double weight = 0;
        if (t == 1) {
            distance = readDouble("Distance in km (0 if none): ", 0, 200);
        } else {
            type = "STRENGTH";
            sets = readInt("Sets: ", 1, 50);
            reps = readInt("Reps per set: ", 1, 100);
            weight = readDouble("Weight in kg (0 = body weight): ", 0, 500);
        }
        // parent-class reference holding a child object made by the factory method
        Exercise exercise = Exercise.create(type, name, minutes, intensity, LocalDate.now(), distance, sets, reps, weight);
        user.addWorkout(exercise);
        repository.saveUser(user);
        System.out.println("Saved. About " + Math.round(exercise.getCaloriesBurned(user.getWeight())) + " kcal burned.");
    }

    private static void workoutHistory() {
        if (user.getWorkouts().isEmpty()) {
            System.out.println("No workouts recorded yet.");
        }
        for (Exercise exercise : user.getWorkouts()) {
            System.out.println(exercise); // toString uses getType() and getDetails() of the real class
        }
    }

    // ---------------- weight and recovery ----------------

    private static void recordWeight() {
        user.addWeight(LocalDate.now(), readDouble("Weight today (kg): ", 30, 250));
        repository.saveUser(user);
        System.out.println("Weight saved.");
    }

    private static void recoveryCheckIn() {
        double sleep = readDouble("Hours of sleep last night: ", 0, 16);
        int soreness = readInt("Muscle soreness (1 none ... 5 very sore): ", 1, 5);
        int energy = readInt("Energy level (1 exhausted ... 5 great): ", 1, 5);
        CheckIn checkIn = new CheckIn(LocalDate.now(), sleep, soreness, energy);
        user.addCheckIn(checkIn);
        repository.saveUser(user);

        int score = recovery.calculateScore(checkIn, user.getWorkouts());
        System.out.println("Recovery score: " + score + " / 100  ->  " + recovery.getRecommendation(score));
        for (String reason : recovery.getReasons(checkIn, user.getWorkouts())) {
            System.out.println(" - " + reason);
        }
    }

    // ---------------- input helpers (ask again until the input is valid) ----------------

    private static String readText(String question) {
        String text = "";
        while (text.isEmpty()) {
            System.out.print(question);
            text = scanner.nextLine().trim();
        }
        return text;
    }

    private static int readInt(String question, int min, int max) {
        while (true) {
            try {
                int number = Integer.parseInt(readText(question));
                if (number >= min && number <= max) {
                    return number;
                }
                System.out.println("Enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static double readDouble(String question, double min, double max) {
        while (true) {
            try {
                double number = Double.parseDouble(readText(question));
                if (number >= min && number <= max) {
                    return number;
                }
                System.out.println("Enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}
