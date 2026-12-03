package model;

import exception.InvalidInputException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.TreeMap;

public class User {

    public enum Gender { MALE, FEMALE }

    public enum ActivityLevel {
        SEDENTARY(1.2), LIGHT(1.375), MODERATE(1.55), ACTIVE(1.725);

        private double multiplier;

        ActivityLevel(double multiplier) { this.multiplier = multiplier; }

        public double getMultiplier() { return multiplier; }
    }

    public enum Goal {
        LOSE_WEIGHT(-500, 2.0), MAINTAIN(0, 1.6), GAIN_MUSCLE(300, 1.8);

        private int calorieChange;
        private double proteinPerKg;

        Goal(int calorieChange, double proteinPerKg) {
            this.calorieChange = calorieChange;
            this.proteinPerKg = proteinPerKg;
        }

        public int getCalorieChange() { return calorieChange; }
        public double getProteinPerKg() { return proteinPerKg; }
    }

    private String name;
    private int age;
    private Gender gender;
    private double height;
    private double weight;
    private ActivityLevel activity;
    private Goal goal;

    private ArrayList<Exercise> workouts = new ArrayList<>();
    private TreeMap<LocalDate, Double> weightHistory = new TreeMap<>(); // sorted by date
    private ArrayList<CheckIn> checkIns = new ArrayList<>();
    private HashMap<LocalDate, Meal> foodLog = new HashMap<>(); // what the user ate, by day
    private MealPlan mealPlan;

    public User(String name, int age, Gender gender, double height, double weight, ActivityLevel activity,
                Goal goal) throws InvalidInputException {
        update(name, age, gender, height, weight, activity, goal);
    }

    public void update(String name, int age, Gender gender, double height, double weight,
                       ActivityLevel activity, Goal goal) throws InvalidInputException {
        if (name == null || name.trim().isEmpty() || name.contains(",")) {
            throw new InvalidInputException("Name cnnot be empty or contain commas.");
        }
        if (age < 15 || age > 80) {
            throw new InvalidInputException("Age must be between 15 ad 80.");
        }
        if (height < 120 || height > 230) {
            throw new InvalidInputException("Height must be between 120 and 230 cm.");
        }
        if (weight < 30 || weight > 250) {
            throw new InvalidInputException("Weigt must be beteen 30 and 250 kg.");
        }
        this.name = name.trim();
        this.age = age;
        this.gender = gender;
        this.height = height;
        this.weight = weight;
        this.activity = activity;
        this.goal = goal;
    }

    public void addWeight(LocalDate date, double weight) throws InvalidInputException {
        if (weight < 30 || weight > 250) {
            throw new InvalidInputException("Weight must be between 30 and 250 kg.");
        }
        weightHistory.put(date, weight);
        this.weight = weightHistory.lastEntry().getValue();
    }

    public void addWorkout(Exercise exercise) { workouts.add(exercise); }
    public void addCheckIn(CheckIn checkIn) { checkIns.add(checkIn); }

    public Meal getFoodLog(LocalDate date) {
        if (!foodLog.containsKey(date)) {
            foodLog.put(date, new Meal("Eaten on " + date));
        }
        return foodLog.get(date);
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public Gender getGender() { return gender; }
    public double getHeight() { return height; }
    public double getWeight() { return weight; }
    public ActivityLevel getActivity() { return activity; }
    public Goal getGoal() { return goal; }
    public ArrayList<Exercise> getWorkouts() { return workouts; }
    public TreeMap<LocalDate, Double> getWeightHistory() { return weightHistory; }
    public ArrayList<CheckIn> getCheckIns() { return checkIns; }
    public HashMap<LocalDate, Meal> getFoodLogs() { return foodLog; }
    public MealPlan getMealPlan() { return mealPlan; }
    public void setMealPlan(MealPlan mealPlan) { this.mealPlan = mealPlan; }

    public String toString() {
        return name + ", " + age + " yars, " + gender + ", " + height + " cm, " + weight + " kg, "
                + activity + ", gol: " + goal;
    }
}
