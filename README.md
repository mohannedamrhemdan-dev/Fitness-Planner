# Fitness & Nutrition Planner

A Java 21 console application (CS3 Object-Oriented Programming project, Dr Shady Zahran, Fall 2026) that helps users manage their nutrition, workouts, body weight and
recovery, using a database of Egyptian foods.

## How to build and run
Requirements: Java 21 and Maven (or open the folder in IntelliJ IDEA and run `ui.Main`).
```
mvn test       # run the 17 unit tests
mvn package
java -jar target/fitness-planner-1.0.jar
```
In IntelliJ you can also right-click `src/test/java/tests/FitnessPlannerTest.java` and choose **Run**.
Run it from the project folder, so it can find the `data` folder.

## Features (menu)
| # | Feature |
|---|---|
| 1-2 | Register, view and edit profile (age, height, weight, activity level, goal) |
| 3 | Daily calories (BMR, TDEE, goal target) and protein / carbs / fat targets |
| 4-5 | Search Egyptian foods, show nutrition for any quantity in grams, add new foods |
| 6-8 | Generate today's meal plan, view it with totals per meal and per day, replace a food |
| 9-10 | Log what you ate today and compare it with your targets |
| 11-12 | Record cardio or strength workouts and view workout history |
| 13-14 | Record weight and see weekly progress and whether you are on track for your goal |
| 15 | Recovery & Exhaustion Score with a Train Hard / Train Light / Rest recommendation |

## Documentation
- `CLASS_GUIDE.md` — every class, its fields and methods, and how they work together
- `docs/uml/` — UML diagrams (use case, class diagram in two parts, two sequence diagrams, activity diagram) as PNG pictures and Mermaid source files (`.mmd`), explained in `docs/uml/DIAGRAMS.md`

## Packages
| Package | Classes | Responsibility |
|---|---|---|
| model | User, Food, MealItem, Meal, MealPlan, Exercise, CardioExercise, StrengthExercise, CheckIn | The data of the system |
| service | FoodDatabase, NutritionService, MealPlanService, RecoveryService, ProgressService | Calculations and logic |
| repository | FileRepository | Saving and loading CSV files |
| exception | InvalidInputException, FoodNotFoundException | Custom exceptions |
| ui | Main | Console menu |

## Where the OOP concepts are
| Concept | Where |
|---|---|
| Encapsulation | All fields are private; values are checked in constructors and `User.update()` |
| Inheritance | `CardioExercise` and `StrengthExercise` extend `Exercise` |
| Polymorphism | `getMet()`, `getLoadPerMinute()`, `getType()`, `getDetails()` are overridden; `RecoveryService`, `ProgressService` and `Main.workoutHistory()` call them through `Exercise` references |
| Abstraction | `Exercise` is an abstract class with five abstract methods (`getType`, `getMet`, `getLoadPerMinute`, `getDetails`, `getSaveData`) |
| Composition | `MealPlan` → `Meal` → `MealItem`; `User` owns its workouts, weight history, check-ins and food log |
| Aggregation | `MealItem` refers to a `Food` that lives in the `FoodDatabase` and is shared by many meals |
| Collections | `ArrayList` (foods, workouts, check-ins, meals, meal items, the food log dates and meals), `TreeMap` (weight history kept sorted by date) |
| Exceptions | `InvalidInputException` (extends `RuntimeException`) and `FoodNotFoundException` (extends `InvalidInputException`); try/catch in the menu and when reading files; try-with-resources in `FileRepository` |
| Design pattern | Factory method: the static `Exercise.create(...)` returns a `CardioExercise` or `StrengthExercise` as an `Exercise` reference |
| File handling | Profile, foods, meal plan, food log, workouts, weights and check-ins are saved in `data/*.csv` |

## Calculations
- **BMR** (Mifflin-St Jeor): 10 × weight + 6.25 × height − 5 × age, + 5 (male) or − 161 (female)
- **TDEE** = BMR × activity factor (1.2 / 1.375 / 1.55 / 1.725)
- **Target calories** = TDEE − 500 (lose), + 0 (maintain), + 300 (gain); never below 1500 (male) / 1200 (female)
- **Protein** = 2.0 / 1.6 / 1.8 g per kg; **fat** = 25% of calories; **carbs** = the remaining calories
- **Calories burned** = MET × weight × hours

## Recovery & Exhaustion Score (0-100)
| Input | Points | Rule |
|---|---|---|
| Sleep hours | 0-40 | 5 points per hour, up to 8 hours |
| Soreness (1-5) | 0-25 | 1 = 25 points, each step higher = 6.25 points less |
| Energy (1-5) | 0-20 | 5 = 20 points, each step lower = 5 points less |
| Training of the last 3 days | 0-15 | load = minutes × load per minute (by type and intensity); load 0 = 15 points, 180+ = 0 |

Load per minute: Cardio 0.5 / 0.8 / 1.2 and Strength 0.7 / 1.0 / 1.3 for low / medium / high intensity.
Today's workouts are not counted, because the check-in is meant to be done before training.

**Recommendation:** 75-100 = TRAIN HARD, 50-74 = TRAIN LIGHT, below 50 = REST.
This is a simplified fitness-planning feature, not a medical assessment.

## Testing
- **Unit tests:** `src/test/java/tests/FitnessPlannerTest.java` has 17 JUnit tests for the calculations,
  meal plans, polymorphism, recovery score, progress, input validation, and saving/loading.
- **Practical test cases** (run by hand in the app):

| # | Test | Expected result |
|---|---|---|
| 1 | Register: male, 20, 178 cm, 72 kg, moderate, lose weight | Target 2193 kcal, protein 144 g |
| 2 | Enter age 10 or the text "abc" for a number | Error message, asks again, no crash |
| 3 | Search "kosh", choose Koshari, 350 g | 560 kcal |
| 4 | Search "pizza" | "No food matches your search" |
| 5 | Generate meal plan | 4 meals, day total close to the target |
| 6 | Replace an item in the plan | Meal totals change |
| 7 | Log 350 g koshari + 120 g eggs, then compare | 746 kcal eaten, 1447 kcal left |
| 8 | Check-in: 8 h sleep, soreness 1, energy 5, no recent training | Score 100, TRAIN HARD |
| 9 | Check-in: 4 h sleep, soreness 5, energy 1 | Score 35, REST |
| 10 | Same as 8 after 90 min high strength + 60 min high cardio in the last 2 days | Score 85, warning about hard training |
| 11 | Weights on two different days: 72 kg, then 71.4 kg, goal lose weight | Change −0.6 kg, "on track" (a second weigh-in on the same day replaces the first) |
| 12 | Close and reopen the app | All data is loaded again |
| 13 | Add a broken line to workouts.csv | Line skipped with a message, no crash |

## Team
| Member | Main contributions |
|---|---|
| Mohanned Amr Hemdan | Project setup, Egyptian food data, `FoodDatabase`, console menu (`Main`), unit tests, documentation |
| Mohsen Wael | `FoodDatabase` with `ArrayList`, model classes, `FileRepository`, the service classes (nutrition, meal plan, recovery, progress) |
