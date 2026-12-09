# Class Guide

What every class contains and how the classes work together.
Open this file in IntelliJ next to the code while you study.

## How the packages work together

```
ui.Main  (menu: reads input, prints results)
   │ uses
   ├── service.*      (calculations: nutrition, meal plans, recovery, progress, food search)
   ├── repository.*   (saves / loads the CSV files in the data folder)
   └── model.*        (the objects: User, Food, Meal, Exercise ...)
         └── throw exception.*  when a value is wrong
```

Flow of one action, e.g. "Recovery check-in":
`Main` reads the answers → creates a `CheckIn` (model) → `User.addCheckIn()` →
`FileRepository.saveUser()` writes the CSV files → `RecoveryService.calculateScore()` → `Main` prints the result.

---

## Package `exception`

### InvalidInputException  (extends `RuntimeException`)
Our own unchecked exception, thrown whenever a value breaks a rule (age 10, weight -5, wrong meal number...).
Because it is unchecked, methods do not have to declare it, but `Main` still catches it so the program never crashes.
- `InvalidInputException(String message)` – the message is shown to the user.

### FoodNotFoundException  (extends `InvalidInputException`)
Thrown when a food name is not in the database.
- `FoodNotFoundException(String name)` – message: "Food not found: name".

---

## Package `model`

### User
The person using the app, their goal, and everything they record.

**Nested enums**
| Enum | Values |
|---|---|
| `Gender` | MALE, FEMALE |
| `ActivityLevel` | SEDENTARY, LIGHT, MODERATE, ACTIVE |
| `Goal` | LOSE_WEIGHT, MAINTAIN, GAIN_MUSCLE |

The numbers that belong to each value (activity multiplier, calorie change, protein per kg) are chosen in
`NutritionService` with simple `if` statements.

**Fields (all private)**
| Field | Type | Meaning |
|---|---|---|
| name, age, gender, height, weight, activity, goal | various | profile information |
| workouts | `ArrayList<Exercise>` | workout history |
| weightHistory | `TreeMap<LocalDate, Double>` | weight by date, kept sorted by date |
| checkIns | `ArrayList<CheckIn>` | recovery check-ins |
| FoodLogDates | `ArrayList<LocalDate>` | the days on which the user logged food |
| FoodLogMeals | `ArrayList<Meal>` | what the user ate; the meal at index i belongs to the date at index i of `FoodLogDates` |
| mealPlan | `MealPlan` | the current meal plan |

**Methods**
| Method | What it does |
|---|---|
| `User(...)` | constructor; calls `update()` so the same checks are used |
| `update(...)` | checks every value (throws `InvalidInputException`) and saves it — used for "Edit profile" |
| `addWeight(date, weight)` | checks the weight (30-250 kg), saves it for that date (one per day) and makes the latest one the current weight |
| `addWorkout(exercise)`, `addCheckIn(checkIn)` | add to the lists |
| `getFoodLog(date)` | loops over `FoodLogDates`; if the date is found it returns the `Meal` at the same index, otherwise it adds the date and a new empty `Meal` to the two lists and returns it |
| getters, `getMealPlan()`, `setMealPlan()` | controlled access to the fields |
| `toString()` | one-line description of the profile |

### Food
One food in the database. Values are **per 100 g**.
- Nested enum `Category`: PROTEIN, CARB, FRUIT_VEG (used by the meal planner).
- Fields: `name, category, calories, protein, carbs, fat`.
- Constructor checks: name not empty / no commas, calories above 0, no negative protein, carbs or fat.
- Getters and `toString()`.

### MealItem
A food **and its quantity in grams**. Calculates nutrition for that quantity.
- Fields: `food` (a `Food` from the database — aggregation), `grams`.
- Constructor checks grams between 1 and 2000.
- `getCalories()`, `getProtein()`, `getCarbs()`, `getFat()` = value per 100 g × grams / 100.
- `toString()` e.g. "350 g Koshari (560 kcal, P 18 g, C 95 g, F 12 g)".

### Meal
A meal made of meal items (composition). Also used for the daily food log.
- Fields: `name`, `items` (`ArrayList<MealItem>`).
- `addItem(item)` – adds a food.
- `replaceItem(index, newItem)` – swaps a food; throws if the index does not exist.
- `getCalories() / getProtein() / getCarbs() / getFat()` – loop over the items and add them.
- `totalsText()` – the four totals as one line of text.

### MealPlan
One day's plan made of meals (composition).
- Fields: `date`, `meals` (`ArrayList<Meal>`).
- `addMeal(meal)`, `getMeal(index)` (throws if it does not exist).
- `getCalories()` – adds the calories of all meals (used by the meal plan test).
- `getDayTotal()` – puts the items of all meals into one `Meal`, so the day totals reuse `Meal`'s
  `getCalories()`, `getProtein()`, `getCarbs()`, `getFat()` and `totalsText()` instead of repeating them.

### Exercise  (abstract class)
Parent of all exercise types. Holds what every exercise has.
- Fields: `name`, `minutes` (1-300), `intensity` (1 low, 2 medium, 3 high), `date`.
- **Abstract methods** (each child must write its own version):
  | Method | Meaning |
  |---|---|
  | `getType()` | "CARDIO" or "STRENGTH" |
  | `getMet()` | energy factor used for calories burned |
  | `getLoadPerMinute()` | how tiring one minute is (used by the recovery score) |
  | `getDetails()` | the child's own fields as text |
  | `getSaveData()` | the child's own fields as CSV text for `workouts.csv` |
- **Normal methods** (shared by all children):
  - `getCaloriesBurned(weightKg)` = MET × weight × minutes / 60
  - `getTrainingLoad()` = minutes × load per minute
  - `toString()` – calls `getType()` and `getDetails()`, so it prints the right text for each child.
  - `create(type, name, minutes, intensity, date, distanceKm, sets, reps, weightKg)` (static, **factory method**) –
    returns a `CardioExercise` for "CARDIO" or a `StrengthExercise` for "STRENGTH" as an `Exercise` reference, and throws
    `InvalidInputException` for any other type. `Main` and `FileRepository` use it so they do not need to know which child to create.

### CardioExercise  (extends `Exercise`)
Running, cycling, walking...
- Extra field: `distanceKm`.
- `getMet()` → 4 / 7 / 10, `getLoadPerMinute()` → 0.5 / 0.8 / 1.2 (by intensity).
- `getDetails()` → "5.0 km"; `getSaveData()` → "5.0,0,0,0".

### StrengthExercise  (extends `Exercise`)
Weight training.
- Extra fields: `sets`, `reps`, `weightKg` (0 = body weight).
- `getMet()` → 3.5 / 5 / 6, `getLoadPerMinute()` → 0.7 / 1.0 / 1.3.
- `getDetails()` → "4 x 10 reps with 60.0 kg"; `getSaveData()` → "0,4,10,60.0".

### CheckIn
How the user feels on a day (input for the recovery score).
- Fields: `date`, `sleepHours` (0-16), `soreness` (1-5), `energy` (1-5).
- Getters only: `getDate()`, `getsleepHours()`, `getSoreness()`, `getEnergy()`.

---

## Package `service`

### FoodDatabase
Holds all foods in an `ArrayList<Food>`. Searching loops over the list and compares names without caring about upper/lower case.
| Method | What it does |
|---|---|
| `addFood(food)` | adds a food; throws if it is null or if the name already exists |
| `findFood(name)` | returns the food or throws `FoodNotFoundException` |
| `search(keyword)` | all foods whose name contains the keyword |
| `getByCategory(category)` | all PROTEIN, CARB or FRUIT_VEG foods |
| `getAllFoods()` | a copy of the list, so other classes cannot change the database directly |

### NutritionService
Calorie and macro calculations.
| Method | Formula |
|---|---|
| `getBmr(user)` | 10 × weight + 6.25 × height − 5 × age, +5 male / −161 female |
| `getTdee(user)` | BMR × activity multiplier (1.2 sedentary, 1.375 light, 1.55 moderate, 1.725 active) |
| `getTargetCalories(user)` | TDEE − 500 (lose weight), + 0 (maintain), + 300 (gain muscle); never below 1500 (male) / 1200 (female) |
| `getTargetProtein(user)` | 2.0 (lose) / 1.6 (maintain) / 1.8 (gain) g per kg × weight |
| `getTargetFat(user)` | 25 % of calories ÷ 9 |
| `getTargetCarbs(user)` | remaining calories ÷ 4 |
| `compareWithTargets(user, eaten)` | text report: eaten / target and how much is left or over |

### MealPlanService
Builds a daily meal plan.
- Arrays `mealNames` (Breakfast, Lunch, Snack, Dinner) and `mealShares` (25 %, 35 %, 10 %, 30 % of the day).
- `generatePlan(user, database, nutrition, date)`: for each meal it takes one protein food (35 % of the meal's
  calories), one fruit/vegetable (15 %) and one carb food that fills the rest. The day of the year is used to
  rotate the foods so each day is different.
- `gramsFor(food, calories)` (private): grams needed for those calories, rounded to 10 g.

### RecoveryService
The Recovery & Exhaustion Score.
| Method | What it does |
|---|---|
| `calculateScore(checkIn, workouts)` | sleep (max 40) + soreness (max 25) + energy (max 20) + recent training (max 15) |
| `getRecentLoad(workouts, today)` | adds `getTrainingLoad()` of the workouts in the 3 days before today |
| `getRecommendation(score)` | 75+ TRAIN HARD, 50-74 TRAIN LIGHT, below 50 REST |
| `getReasons(checkIn, workouts)` | list of warnings (short sleep, very sore, low energy, hard training) |

### ProgressService
Weekly progress.
| Method | What it does |
|---|---|
| `weeklyReport(user, today)` | training days of the last 7 days (an `ArrayList<LocalDate>`; a date is added only if it is not already in the list), workout minutes, calories burned, average sleep, weight comparison |
| `compareWeights(user, weekStart)` (private) | loops over the TreeMap keys, which are already sorted by date, to find the latest record, the record before it, and the first record of this week |
| `goalStatus(goal, weeklyChange)` | "on track" if losing for LOSE_WEIGHT, gaining for GAIN_MUSCLE, within ±0.5 kg for MAINTAIN |

---

## Package `repository`

### FileRepository
Saves and loads everything as CSV files in the `data` folder.
| Method | What it does |
|---|---|
| `loadFoods(database)` / `saveFoods(database)` | foods.csv |
| `saveUser(user)` | writes profile.csv, weights.csv (from the weight history), workouts.csv, checkins.csv, foodlog.csv, mealplan.csv |
| `loadUser(database)` | reads all those files and rebuilds the `User` (returns null if there is no profile). Bad lines are skipped with a message |
| `readLines(file)` (private) | reads a file line by line with try-with-resources and splits each line by commas |
| `writeFile(file, header, lines)` (private) | writes the header and the lines |

---

## Package `ui`

### Main
The console menu (options 0-15). It only reads input, calls the services, and prints results.
- Static fields: the `Scanner`, the repository, the food database, the four services, and the current `user`.
- `main()`: loads foods and the user, then shows the menu in a loop. Every `InvalidInputException` is caught
  here and shown as "Error: ...", so the program never crashes.
- One private method per menu option: `registerOrEdit`, `showTargets`, `searchFoods`, `addFood`, `generatePlan`,
  `showPlan`, `replaceFood`, `logFood`, `recordWorkout`, `workoutHistory`, `recordWeight`, `recoveryCheckIn`.
- `selectFood()`: search by name, show the results with numbers, return the chosen food.
- Input helpers `readText`, `readInt`, `readDouble`: keep asking until the input is valid.

---

## Tests: `src/test/java/tests/FitnessPlannerTest.java`
One test class with 17 JUnit tests. `setUp()` (marked `@BeforeEach`) runs before every test and creates a
fresh user and a small food database. Each `@Test` method checks one rule with `assertEquals` and `assertTrue`;
the exception tests use try/catch (with `fail()` or a counter of caught errors):
| Tests | What they check |
|---|---|
| `bmrUsesMifflinFormula`, `goalChangesTargetCalories`, `caloriesNeverBelowSafeMinimum`, `macrosAddUpToTargetCalories` | NutritionService formulas |
| `quantityChangesNutrition`, `searchAndMissingFood`, `replaceItemUpdatesMealTotals`, `mealPlanIsCloseToTarget` | foods, meals and the meal plan |
| `eachExerciseTypeCalculatesItsOwnValues` | polymorphism: each child gives its own MET and load |
| `perfectDayMeansTrainHard`, `badDayMeansRest`, `recentHardTrainingLowersScore`, `recommendationLimits` | the recovery score rules |
| `goalStatusDependsOnGoal`, `weeklyReportComparesWeights` | progress toward the goal and the weekly weight comparison |
| `wrongValuesThrowExceptions` | input validation throws InvalidInputException |
| `dataSurvivesSaveAndLoad` | FileRepository saves and loads correctly (uses the folder `target/test-data`) |

## Relationships (for the class diagram)
| From | To | Type |
|---|---|---|
| CardioExercise, StrengthExercise | Exercise | inheritance |
| User | Exercise, CheckIn, MealPlan, Meal (food log) | composition |
| MealPlan | Meal | composition |
| Meal | MealItem | composition |
| MealItem | Food | aggregation (the food is shared and lives in FoodDatabase) |
| FoodDatabase | Food | aggregation |
| FoodNotFoundException | InvalidInputException | inheritance |
| InvalidInputException | RuntimeException | inheritance |
| Exercise | CardioExercise, StrengthExercise | dependency ("creates", factory method) |
| Main | services, FileRepository, User | association (uses) |
