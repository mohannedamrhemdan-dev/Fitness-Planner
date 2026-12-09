package repository;

import model.CheckIn;
import model.Exercise;
import model.Food;
import model.Meal;
import model.MealItem;
import model.MealPlan;
import model.User;
import service.FoodDatabase;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

public class FileRepository {

    private String folder;

    public FileRepository(String folder) {
        this.folder = folder;
        new File(folder).mkdirs();
    }

    public void loadFoods(FoodDatabase database) {
        for (String[] p : readLines("foods.csv")) {
            try {
                database.addFood(new Food(p[0], Food.Category.valueOf(p[1]), Double.parseDouble(p[2]),
                        Double.parseDouble(p[3]), Double.parseDouble(p[4]), Double.parseDouble(p[5])));
            } catch (Exception e) {
                System.out.println("Skipped a bad food line: " + e.getMessage());
            }
        }
    }

    public void saveFoods(FoodDatabase database) {
        ArrayList<String> lines = new ArrayList<>();
        for (Food f : database.getAllFoods()) {
            lines.add(f.getName() + "," + f.getCategory() + "," + f.getCalories() + "," + f.getProtein() + ","
                    + f.getCarbs() + "," + f.getFat());
        }
        writeFile("foods.csv", "name,category,calories,protein,carbs,fat", lines);
    }


    public void saveUser(User u) {
        ArrayList<String> lines = new ArrayList<>();
        lines.add(u.getName() + "," + u.getAge() + "," + u.getGender() + "," + u.getHeight() + ","
                + u.getWeight() + "," + u.getActivity() + "," + u.getGoal());
        writeFile("profile.csv", "name,age,gender,height,weight,activity,goal", lines);

        lines = new ArrayList<>();
        for (LocalDate date : u.getWeightHistory().keySet()) {
            lines.add(date + "," + u.getWeightHistory().get(date));
        }
        writeFile("weights.csv", "date,weight", lines);

        lines = new ArrayList<>();
        for (Exercise e : u.getWorkouts()) {
            lines.add(e.getDate() + "," + e.getType() + "," + e.getName() + "," + e.getMinutes() + ","
                    + e.getIntensity() + "," + e.getSaveData());
        }
        writeFile("workouts.csv", "date,type,name,minutes,intensity,distanceKm,sets,reps,weightKg", lines);

        lines = new ArrayList<>();
        for (CheckIn c : u.getCheckIns()) {
            lines.add(c.getDate() + "," + c.getsleepHours() + "," + c.getSoreness() + "," + c.getEnergy());
        }
        writeFile("checkins.csv", "date,sleepHours,soreness,energy", lines);

        lines = new ArrayList<>();
        for (int i = 0; i < u.getFoodLogDates().size(); i++) {
            LocalDate date = u.getFoodLogDates().get(i);
            for (MealItem item : u.getFoodLogMeals().get(i).getItems()) {
                lines.add(date + "," + item.getFood().getName() + "," + item.getGrams());
            }
        }
        writeFile("foodlog.csv", "date,food,grams", lines);

        lines = new ArrayList<>();
        if (u.getMealPlan() != null) {
            for (Meal meal : u.getMealPlan().getMeals()) {
                for (MealItem item : meal.getItems()) {
                    lines.add(u.getMealPlan().getDate() + "," + meal.getName() + "," + item.getFood().getName()
                            + "," + item.getGrams());
                }
            }
        }
        writeFile("mealplan.csv", "date,meal,food,grams", lines);
    }

    // returns null when no profile has been saved yet
    public User loadUser(FoodDatabase database) {
        ArrayList<String[]> profile = readLines("profile.csv");
        if (profile.isEmpty()) {
            return null;
        }
        User user;
        try {
            String[] p = profile.get(0);
            user = new User(p[0], Integer.parseInt(p[1]), User.Gender.valueOf(p[2]), Double.parseDouble(p[3]),
                    Double.parseDouble(p[4]), User.ActivityLevel.valueOf(p[5]), User.Goal.valueOf(p[6]));
        } catch (Exception e) {
            System.out.println("The saved profile is damaged. Please create a new one.");
            return null;
        }

        for (String[] p : readLines("weights.csv")) {
            try {
                user.addWeight(LocalDate.parse(p[0]), Double.parseDouble(p[1]));
            } catch (Exception e) {
                System.out.println("Skipped a bad weight line.");
            }
        }

        for (String[] p : readLines("workouts.csv")) {
            try {
                user.addWorkout(Exercise.create(p[1], p[2], Integer.parseInt(p[3]), Integer.parseInt(p[4]),
                        LocalDate.parse(p[0]), Double.parseDouble(p[5]), Integer.parseInt(p[6]),
                        Integer.parseInt(p[7]), Double.parseDouble(p[8])));
            } catch (Exception e) {
                System.out.println("Skipped a bad workout line.");
            }
        }

        for (String[] p : readLines("checkins.csv")) {
            try {
                user.addCheckIn(new CheckIn(LocalDate.parse(p[0]), Double.parseDouble(p[1]),
                        Integer.parseInt(p[2]), Integer.parseInt(p[3])));
            } catch (Exception e) {
                System.out.println("Skipped a bad check-in line.");
            }
        }

        for (String[] p : readLines("foodlog.csv")) {
            try {
                MealItem item = new MealItem(database.findFood(p[1]), Double.parseDouble(p[2]));
                user.getFoodLog(LocalDate.parse(p[0])).addItem(item);
            } catch (Exception e) {
                System.out.println("Skipped a bad food log line.");
            }
        }

        MealPlan plan = null;
        Meal meal = null;
        for (String[] p : readLines("mealplan.csv")) {
            try {
                if (plan == null) {
                    plan = new MealPlan(LocalDate.parse(p[0]));
                }
                if (meal == null || !meal.getName().equals(p[1])) { // a new meal starts
                    meal = new Meal(p[1]);
                    plan.addMeal(meal);
                }
                meal.addItem(new MealItem(database.findFood(p[2]), Double.parseDouble(p[3])));
            } catch (Exception e) {
                System.out.println("Skipped a bad meal plan line.");
            }
        }
        user.setMealPlan(plan);
        return user;
    }

    private ArrayList<String[]> readLines(String fileName) {
        ArrayList<String[]> lines = new ArrayList<>();
        File file = new File(folder, fileName);
        if (!file.exists()) {
            return lines;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            reader.readLine(); // skip the header
            String line = reader.readLine();
            while (line != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line.split(","));
                }
                line = reader.readLine();
            }
        } catch (IOException e) {
            System.out.println("Could not read " + fileName + ": " + e.getMessage());
        }
        return lines;
    }

    private void writeFile(String fileName, String header, ArrayList<String> lines) {
        try (FileWriter writer = new FileWriter(new File(folder, fileName))) {
            writer.write(header + "\n");
            for (String line : lines) {
                writer.write(line + "\n");
            }
        } catch (IOException e) {
            System.out.println("Could not save " + fileName + ": " + e.getMessage());
        }
    }
}
