package model;

import exception.InvalidInputException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.TreeMap;

// The user, their goal, and everything they record (composition: the records belong to the user).
public class User {

    public enum Gender { MALE, FEMALE }
    public enum ActivityLevel { SEDENTARY, LIGHT, MODERATE, ACTIVE }
    public enum Goal { LOSE_WEIGHT, MAINTAIN, GAIN_MUSCLE }

    private String name;
    private int age;
    private Gender gender;
    private double height;
    private double weight;
    private ActivityLevel activity;
    private Goal goal;

    private ArrayList<Exercise> workouts = new ArrayList<>();
    private ArrayList<CheckIn> checkIns = new ArrayList<>();
    private TreeMap<LocalDate, Double> weightHistory = new TreeMap<>(); // kept sorted by date
    private ArrayList<LocalDate> FoodLogDates = new ArrayList<>();      // food eaten: the date at index i
    private ArrayList<Meal> FoodLogMeals = new ArrayList<>();           // belongs to the meal at index i
    private MealPlan mealPlan;

    public User(String name, int age, Gender gender, double height, double weight, ActivityLevel activity, Goal goal) {
        update(name, age, gender, height, weight, activity, goal);
    }

    // checks every value, then saves it (also used for "Edit profile")
    public void update(String name, int age, Gender gender, double height, double weight,
                       ActivityLevel activity, Goal goal) {
        if (name == null || name.trim().isEmpty() || name.contains(",")) {
            throw new InvalidInputException("Name cannot be empty or contain commas.");
        }
        if (age < 15 || age > 80) {
            throw new InvalidInputException("Age must be between 15 and 80.");
        }
        if (height < 120 || height > 230) {
            throw new InvalidInputException("Height must be between 120 and 230 cm.");
        }
        checkWeight(weight);
        this.name = name.trim();
        this.age = age;
        this.gender = gender;
        this.height = height;
        this.weight = weight;
        this.activity = activity;
        this.goal = goal;
    }

    // records a weigh-in (one per day) and makes it the current weight
    public void addWeight(LocalDate date, double weight) {
        checkWeight(weight);
        weightHistory.put(date, weight);
        this.weight = weight;
    }

    private void checkWeight(double weight) {
        if (weight < 30 || weight > 250) {
            throw new InvalidInputException("Weight must be between 30 and 250 kg.");
        }
    }

    public void addWorkout(Exercise exercise) { workouts.add(exercise); }
    public void addCheckIn(CheckIn checkIn) { checkIns.add(checkIn); }

    // returns the food eaten on a day, and creates an empty one if there is none yet
    public Meal getFoodLog(LocalDate date) {
        for (int i = 0; i < FoodLogDates.size(); i++) {
            if (FoodLogDates.get(i).equals(date)) {
                return FoodLogMeals.get(i);
            }
        }
        Meal meal = new Meal("Eaten on " + date);
        FoodLogDates.add(date);
        FoodLogMeals.add(meal);
        return meal;
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public Gender getGender() { return gender; }
    public double getHeight() { return height; }
    public double getWeight() { return weight; }
    public ActivityLevel getActivity() { return activity; }
    public Goal getGoal() { return goal; }
    public ArrayList<Exercise> getWorkouts() { return workouts; }
    public ArrayList<CheckIn> getCheckIns() { return checkIns; }
    public TreeMap<LocalDate, Double> getWeightHistory() { return weightHistory; }
    public ArrayList<LocalDate> getFoodLogDates() { return FoodLogDates; }
    public ArrayList<Meal> getFoodLogMeals() { return FoodLogMeals; }
    public MealPlan getMealPlan() { return mealPlan; }
    public void setMealPlan(MealPlan mealPlan) { this.mealPlan = mealPlan; }

    public String toString() {
        return name + ", " + age + " years, " + gender + ", " + height + " cm, " + weight + " kg, "
                + activity + ", goal: " + goal;
    }
}
