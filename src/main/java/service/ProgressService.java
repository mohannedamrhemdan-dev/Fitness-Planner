package service;

import model.CheckIn;
import model.Exercise;
import model.User;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.TreeMap;

public class ProgressService {

    public String weeklyReport(User user, LocalDate today) {
        LocalDate weekStart = today.minusDays(6);
        String report = "--- Progress from " + weekStart + " to " + today + " ---\n";

        int minutes = 0;
        double calories = 0;
        ArrayList<LocalDate> trainingDays = new ArrayList<>();
        for (Exercise exercise : user.getWorkouts()) {
            if (!exercise.getDate().isBefore(weekStart) && !exercise.getDate().isAfter(today)) {
                minutes += exercise.getMinutes();
                calories += exercise.getCaloriesBurned(user.getWeight());
                if (!trainingDays.contains(exercise.getDate())) {
                    trainingDays.add(exercise.getDate());
                }
            }
        }
        report += "Training days: " + trainingDays.size() + ", workout minutes: " + minutes
                + ", calories burned: " + Math.round(calories) + " kcal\n";

        double sleep = 0;
        int count = 0;
        for (CheckIn checkIn : user.getCheckIns()) {
            if (!checkIn.getDate().isBefore(weekStart)) {
                sleep += checkIn.getsleepHours();
                count++;
            }
        }
        if (count > 0) {
            report += "Average sleep: " + round(sleep / count) + " hours\n";
        }
        return report + compareWeights(user, weekStart);
    }

    private String compareWeights(User user, LocalDate weekStart) {
        TreeMap<LocalDate, Double> history = user.getWeightHistory();
        if (history.size() < 2) {
            return "Record your weight on at least two different days to see your progress.\n";
        }
        LocalDate current = null;
        LocalDate previous = null;
        LocalDate weekFirst = null;
        for (LocalDate date : history.keySet()) {
            previous = current;
            current = date;
            if (weekFirst == null && !date.isBefore(weekStart)) {
                weekFirst = date;
            }
        }
        if (weekFirst == null) {
            weekFirst = current;
        }
        double sincePrevious = history.get(current) - history.get(previous);
        double thisWeek = history.get(current) - history.get(weekFirst);
        return "Current weight: " + history.get(current) + " kg (" + current + ")\n"
                + "Change since previous record (" + previous + "): " + round(sincePrevious) + " kg\n"
                + "Change this week: " + round(thisWeek) + " kg\n"
                + goalStatus(user.getGoal(), thisWeek);
    }

    public String goalStatus(User.Goal goal, double weeklyChange) {
        boolean onTrack;
        if (goal == User.Goal.LOSE_WEIGHT) {
            onTrack = weeklyChange < 0;
        } else if (goal == User.Goal.GAIN_MUSCLE) {
            onTrack = weeklyChange > 0;
        } else {
            onTrack = Math.abs(weeklyChange) <= 0.5;
        }
        if (onTrack) {
            return "Goal " + goal + ": you are on track.\n";
        }
        return "Goal " + goal + ": you are not on track yet.\n";
    }

    private double round(double value) {
        return Math.round(value * 10) / 10.0;
    }
}

