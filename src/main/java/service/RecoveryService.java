package service;

import model.CheckIn;
import model.Exercise;

import java.time.LocalDate;
import java.util.ArrayList;

public class RecoveryService {

    public static final double MAX_LOAD = 180;

    public int calculateScore(CheckIn checkIn, ArrayList<Exercise> workouts) {
        double sleepPoints = Math.min(checkIn.getsleepHours(), 8) * 5;
        double sorenessPoints = (5 - checkIn.getSoreness()) * 6.25;
        double energyPoints = (checkIn.getEnergy() - 1) * 5;
        double load = Math.min(getRecentLoad(workouts, checkIn.getDate()), MAX_LOAD);
        double trainingPoints = (1 - load / MAX_LOAD) * 15;
        return (int) Math.round(sleepPoints + sorenessPoints + energyPoints + trainingPoints);
    }

    public double getRecentLoad(ArrayList<Exercise> workouts, LocalDate today) {
        double total = 0;
        for (Exercise exercise : workouts) {
            LocalDate date = exercise.getDate();
            if (date.isBefore(today) && !date.isBefore(today.minusDays(3))) {
                total += exercise.getTrainingLoad();
            }
        }
        return total;
    }

    public String getRecommendation(int score) {
        if (score >= 75) {
            return "TRAIN HARD";
        } else if (score >= 50) {
            return "TRAIN LIGHT";
        }
        return "REST";
    }

    public ArrayList<String> getReasons(CheckIn checkIn, ArrayList<Exercise> workouts) {
        ArrayList<String> reasons = new ArrayList<>();
        if (checkIn.getsleepHours() < 6) reasons.add("You slept less than 6 hours.");
        if (checkIn.getSoreness() >= 4) reasons.add("Your muscles are very sore.");
        if (checkIn.getEnergy() <= 2) reasons.add("Your energy is low.");
        if (getRecentLoad(workouts, checkIn.getDate()) >= MAX_LOAD * 0.7) {
            reasons.add("You trained hard in the last 3 days.");
        }
        if (reasons.isEmpty()) reasons.add("No warning signs.");
        return reasons;
    }
}