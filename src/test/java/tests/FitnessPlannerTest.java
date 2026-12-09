package tests;

import exception.FoodNotFoundException;
import exception.InvalidInputException;
import model.CardioExercise;
import model.CheckIn;
import model.Exercise;
import model.Food;
import model.Meal;
import model.MealItem;
import model.MealPlan;
import model.StrengthExercise;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.FileRepository;
import service.FoodDatabase;
import service.MealPlanService;
import service.NutritionService;
import service.ProgressService;
import service.RecoveryService;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

// Unit tests for the main logic of the application.
class FitnessPlannerTest {

    private User user;
    private FoodDatabase foods;
    private NutritionService nutrition = new NutritionService();
    private RecoveryService recovery = new RecoveryService();
    private LocalDate today = LocalDate.of(2026, 12, 10);

    // runs before every test: a fresh user and a small food database

    @BeforeEach
    void setUp() {
        user = new User("Ali", 25, User.Gender.MALE, 180, 75, User.ActivityLevel.MODERATE, User.Goal.MAINTAIN);
        foods = new FoodDatabase();
        foods.addFood(new Food("Chicken breast", Food.Category.PROTEIN, 165, 31, 0, 3.6));
        foods.addFood(new Food("Koshari", Food.Category.CARB, 160, 5, 27, 3.5));
        foods.addFood(new Food("Banana", Food.Category.FRUIT_VEG, 89, 1.1, 23, 0.3));
    }

    // ---------------- nutrition ----------------

    @Test
    void bmrUsesMifflinFormula() {
        // 10*75 + 6.25*180 - 5*25 + 5 = 1755
        assertEquals(1755, nutrition.getBmr(user), 0.01);
        assertEquals(1755 * 1.55, nutrition.getTdee(user), 0.01);
    }

    @Test
    void goalChangesTargetCalories() {
        int maintain = nutrition.getTargetCalories(user);
        user.update("Ali", 25, User.Gender.MALE, 180, 75, User.ActivityLevel.MODERATE, User.Goal.LOSE_WEIGHT);
        assertEquals(maintain - 500, nutrition.getTargetCalories(user));
    }

    @Test
    void caloriesNeverBelowSafeMinimum() {
        User small = new User("Mona", 60, User.Gender.FEMALE, 150, 42, User.ActivityLevel.SEDENTARY,
                User.Goal.LOSE_WEIGHT);
        assertEquals(1200, nutrition.getTargetCalories(small));
    }

    @Test
    void macrosAddUpToTargetCalories() {
        int fromMacros = nutrition.getTargetProtein(user) * 4 + nutrition.getTargetCarbs(user) * 4
                + nutrition.getTargetFat(user) * 9;
        assertEquals(nutrition.getTargetCalories(user), fromMacros, 10);
    }

    // ---------------- foods and meals ----------------

    @Test
    void quantityChangesNutrition() {
        MealItem item = new MealItem(foods.findFood("koshari"), 350); // 160 kcal per 100 g
        assertEquals(560, item.getCalories(), 0.01);
        assertEquals(17.5, item.getProtein(), 0.01);
    }

    @Test
    void searchAndMissingFood() {
        assertEquals(1, foods.search("kosh").size());
        assertEquals(0, foods.search("pizza").size());
        try {
            foods.findFood("Pizza");
            fail("Expected FoodNotFoundException");
        } catch (FoodNotFoundException e) {
            assertEquals("Food not found: Pizza", e.getMessage());
        }
    }

    @Test
    void replaceItemUpdatesMealTotals() {
        Meal meal = new Meal("Lunch");
        meal.addItem(new MealItem(foods.findFood("Koshari"), 100));
        meal.replaceItem(0, new MealItem(foods.findFood("Chicken breast"), 200));
        assertEquals(330, meal.getCalories(), 0.01);
    }

    @Test
    void mealPlanIsCloseToTarget() {
        MealPlan plan = new MealPlanService().generatePlan(user, foods, nutrition, today);
        int target = nutrition.getTargetCalories(user);
        assertEquals(4, plan.getMeals().size());
        assertEquals(target, plan.getCalories(), target * 0.05); // within 5 %
    }

    // ---------------- workouts (polymorphism and factory method) ----------------

    @Test
    void eachExerciseTypeCalculatesItsOwnValues() {
        Exercise run = Exercise.create("CARDIO", "Running", 30, 2, today, 5, 0, 0, 0);    // MET 7, load 0.8
        Exercise gym = Exercise.create("STRENGTH", "Bench", 30, 2, today, 0, 4, 10, 60); // MET 5, load 1.0
        assertTrue(run instanceof CardioExercise);
        assertTrue(gym instanceof StrengthExercise);
        assertEquals(245, run.getCaloriesBurned(70), 0.01);   // 7 * 70 * 0.5 h
        assertEquals(175, gym.getCaloriesBurned(70), 0.01);   // 5 * 70 * 0.5 h
        assertEquals(24, run.getTrainingLoad(), 0.01);
        assertEquals(30, gym.getTrainingLoad(), 0.01);
    }

    // ---------------- recovery score ----------------

    @Test
    void perfectDayMeansTrainHard() {
        int score = recovery.calculateScore(new CheckIn(today, 8, 1, 5), new ArrayList<>());
        assertEquals(100, score);
        assertEquals("TRAIN HARD", recovery.getRecommendation(score));
    }

    @Test
    void badDayMeansRest() {
        // sleep 20 + soreness 0 + energy 0 + training 15 = 35
        int score = recovery.calculateScore(new CheckIn(today, 4, 5, 1), new ArrayList<>());
        assertEquals(35, score);
        assertEquals("REST", recovery.getRecommendation(score));
    }

    @Test
    void recentHardTrainingLowersScore() {
        ArrayList<Exercise> workouts = new ArrayList<>();
        workouts.add(new StrengthExercise("Legs", 90, 3, today.minusDays(1), 5, 8, 100)); // load 117
        workouts.add(new CardioExercise("Run", 60, 3, today.minusDays(2), 10));          // load 72
        workouts.add(new CardioExercise("Old run", 60, 3, today.minusDays(5), 10));      // too old
        assertEquals(189, recovery.getRecentLoad(workouts, today), 0.01);
        assertEquals(85, recovery.calculateScore(new CheckIn(today, 8, 1, 5), workouts));
    }

    @Test
    void recommendationLimits() {
        assertEquals("TRAIN HARD", recovery.getRecommendation(75));
        assertEquals("TRAIN LIGHT", recovery.getRecommendation(74));
        assertEquals("TRAIN LIGHT", recovery.getRecommendation(50));
        assertEquals("REST", recovery.getRecommendation(49));
    }

    // ---------------- progress ----------------

    @Test
    void goalStatusDependsOnGoal() {
        ProgressService progress = new ProgressService();
        assertTrue(progress.goalStatus(User.Goal.LOSE_WEIGHT, -0.6).contains("you are on track"));
        assertTrue(progress.goalStatus(User.Goal.GAIN_MUSCLE, -0.6).contains("not on track"));
        assertTrue(progress.goalStatus(User.Goal.MAINTAIN, 0.3).contains("you are on track"));
    }

    @Test
    void weeklyReportComparesWeights() {
        user.addWeight(today.minusDays(3), 75);
        user.addWeight(today, 74.2);
        String report = new ProgressService().weeklyReport(user, today);
        assertTrue(report.contains("Change this week: -0.8 kg"));
        assertTrue(report.contains("not on track")); // goal is MAINTAIN and the change is more than 0.5 kg
    }

    // ---------------- input validation ----------------

    @Test
    void wrongValuesThrowExceptions() {
        int errors = 0;
        try { new User("Ali", 10, User.Gender.MALE, 180, 75, User.ActivityLevel.LIGHT, User.Goal.MAINTAIN); }
        catch (InvalidInputException e) { errors++; }
        try { user.addWeight(today, -5); }
        catch (InvalidInputException e) { errors++; }
        try { new CheckIn(today, 7, 6, 3); }
        catch (InvalidInputException e) { errors++; }
        try { new MealItem(foods.findFood("Banana"), 0); }
        catch (InvalidInputException e) { errors++; }
        try { new CardioExercise("Run", 0, 2, today, 5); }
        catch (InvalidInputException e) { errors++; }
        try { Exercise.create("YOGA", "Flow", 30, 1, today, 0, 0, 0, 0); }
        catch (InvalidInputException e) { errors++; }
        assertEquals(6, errors); // every wrong value must be rejected
    }

    // ---------------- saving and loading ----------------

    @Test
    void dataSurvivesSaveAndLoad() {
        FileRepository repository = new FileRepository("target/test-data"); // target is deleted by "mvn clean"
        user.addWeight(today, 74);
        user.addWorkout(new StrengthExercise("Bench", 45, 3, today, 4, 10, 60));
        user.getFoodLog(today).addItem(new MealItem(foods.findFood("Koshari"), 350));
        repository.saveUser(user);

        User loaded = repository.loadUser(foods);
        assertEquals("Ali", loaded.getName());
        assertEquals(74, loaded.getWeight(), 0.01);
        assertEquals("STRENGTH", loaded.getWorkouts().get(0).getType());
        assertEquals(560, loaded.getFoodLog(today).getCalories(), 0.01);
    }
}