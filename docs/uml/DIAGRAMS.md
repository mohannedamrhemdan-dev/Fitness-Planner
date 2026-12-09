# UML Diagrams

Each diagram is a picture (`.png`) plus its Mermaid source file (`.mmd`), so it can be edited later
(open the `.mmd` files at https://mermaid.live). All diagrams match the code in `src/main/java`.

| File | Diagram |
|---|---|
| 1-use-case-diagram.png | Use case diagram |
| 2a-class-diagram-model.png | Class diagram, part 1: the `model` package |
| 2b-class-diagram-services.png | Class diagram, part 2: the `ui`, `service`, `repository` and `exception` packages |
| 3-sequence-generate-meal-plan.png | Sequence diagram 1: generate today's meal plan |
| 4-sequence-recovery-check-in.png | Sequence diagram 2: recovery check-in |
| 5-activity-recovery-check-in.png | Activity diagram: recovery check-in and recommendation |

## 1. Use case diagram
One actor (the user) and the 14 things they can do, inside the system boundary. «include» arrows show
shared steps: viewing targets, generating a meal plan and comparing intake all include *Calculate calorie
targets*; replacing a food and logging food both include *Search foods*; the recovery check-in includes
*Calculate recovery score and recommendation*.

## 2. Class diagram (two parts)
The class diagram is split in two so it is readable.
- **Part 1 – model:** `User` with its three enums; the nutrition classes `MealPlan` → `Meal` → `MealItem` → `Food`;
  the abstract `Exercise` with `CardioExercise` and `StrengthExercise`; and `CheckIn`.
  Filled diamonds are **composition** (a `User` owns its workouts, check-ins, meal plan and food log; a `MealPlan`
  is made of `Meal`s; a `Meal` is made of `MealItem`s). The empty diamond is **aggregation**: a `MealItem` points
  to a `Food` that lives in the `FoodDatabase` and is shared by many meals. Abstract methods are in italics and
  the static factory method `Exercise.create(...)` is underlined.
- **Part 2 – ui, service, repository, exception:** `Main` uses all services and the repository. The services
  depend on the model classes (shown as small boxes). `InvalidInputException` extends `RuntimeException` and
  `FoodNotFoundException` extends `InvalidInputException`.

## 3. Sequence diagram 1: Generate today's meal plan
`Main` asks `MealPlanService` for a plan. The service gets the foods of each category from `FoodDatabase`.
The **alt** box shows the error path (a category is empty → `InvalidInputException`). Otherwise it gets the
calorie target from `NutritionService`, and the **loop** builds the four meals. `Main` stores the plan in the
`User`, saves it with `FileRepository`, and prints it.

## 4. Sequence diagram 2: Recovery check-in
`Main` asks again until each answer is valid (**opt**), creates a `CheckIn`, adds it to the `User` and saves.
`RecoveryService.calculateScore()` **loops** over the workouts of the last 3 days and calls `getTrainingLoad()`,
which calls `getLoadPerMinute()` — overridden in each exercise type (**polymorphism**). The **alt** box shows how
the score becomes TRAIN HARD, TRAIN LIGHT or REST.

## 5. Activity diagram: Recovery check-in and recommendation
The workflow from choosing the menu option to showing the result: the input validation loop, the score
calculation, the two decisions (score ≥ 75, score ≥ 50) that choose the recommendation, and the reasons.
