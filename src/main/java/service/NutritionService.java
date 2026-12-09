package service;

import model.Meal;
import model.User;

public class NutritionService {


    public double getBmr(User user) {
        double bmr = 10 * user.getWeight() + 6.25 * user.getHeight() - 5 * user.getAge();
        if (user.getGender() == User.Gender.MALE) {
            return bmr + 5;
        }
        return bmr - 161;
    }

    public double getTdee(User user) {
        double multiplier = 1.2;
        if (user.getActivity() == User.ActivityLevel.LIGHT) multiplier = 1.375;
        if (user.getActivity() == User.ActivityLevel.MODERATE) multiplier = 1.55;
        if (user.getActivity() == User.ActivityLevel.ACTIVE) multiplier = 1.725;
        return getBmr(user) * multiplier;
    }

    public int getTargetCalories(User user) {
        double calories = getTdee(user);
        if (user.getGoal() == User.Goal.LOSE_WEIGHT) calories = calories - 500;
        if (user.getGoal() == User.Goal.GAIN_MUSCLE) calories = calories + 300;

        int minimum = 1200;                                             // safety minimum
        if (user.getGender() == User.Gender.MALE) minimum = 1500;
        return (int) Math.max(Math.round(calories), minimum);
    }

    public int getTargetProtein(User user) {
        double gramsPerKg = 1.6;                                        // MAINTAIN
        if (user.getGoal() == User.Goal.LOSE_WEIGHT) gramsPerKg = 2.0;
        if (user.getGoal() == User.Goal.GAIN_MUSCLE) gramsPerKg = 1.8;
        return (int) Math.round(gramsPerKg * user.getWeight());
    }

    public int getTargetFat(User user) {
        return (int) Math.round(getTargetCalories(user) * 0.25 / 9);
    }


    public int getTargetCarbs(User user) {
        int rest = getTargetCalories(user) - getTargetProtein(user) * 4 - getTargetFat(user) * 9;
        return Math.max(rest, 0) / 4;
    }

    public String compareWithTargets(User user, Meal eaten) {
        return line("Calories", eaten.getCalories(), getTargetCalories(user), "kcal")
                + line("Protein", eaten.getProtein(), getTargetProtein(user), "g")
                + line("Carbs", eaten.getCarbs(), getTargetCarbs(user), "g")
                + line("Fat", eaten.getFat(), getTargetFat(user), "g");
    }

    private String line(String name, double eaten, int target, String unit) {
        long difference = Math.round(eaten - target);
        String status = (-difference) + " " + unit + " left";
        if (difference > 0) {
            status = difference + " " + unit + " over";
        }
        return name + ": " + Math.round(eaten) + " / " + target + " " + unit + " (" + status + ")\n";
    }
}