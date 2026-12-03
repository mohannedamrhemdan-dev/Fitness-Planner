package model;

import exception.InvalidInputException;

import java.time.LocalDate;

public class StrengthExercise extends Exercise {

    private int sets;
    private int reps;
    private double weightKg; // 0 = body weight

    public StrengthExercise(String name, int minutes, int intensity, LocalDate date, int sets, int reps,
                            double weightKg) throws InvalidInputException {
        super(name, minutes, intensity, date);
        if (sets < 1 || sets > 50 || reps < 1 || reps > 100) {
            throw new InvalidInputException("Sets must be 1-50 and reps must be 1-100.");
        }
        if (weightKg < 0 || weightKg > 500) {
            throw new InvalidInputException("Weight must be between 0 and 500 kg.");
        }
        this.sets = sets;
        this.reps = reps;
        this.weightKg = weightKg;
    }

    public String getType() { return "STRENGTH"; }

    public double getMet() {
        double[] met = {3.5, 5.0, 6.0};
        return met[getIntensity() - 1];
    }

    public double getLoadPerMinute() {
        double[] load = {0.7, 1.0, 1.3};
        return load[getIntensity() - 1];
    }

    public String getDetails() { return sets + " x " + reps + " reps with " + weightKg + " kg"; }

    public int getSets() { return sets; }
    public int getReps() { return reps; }
    public double getWeightKg() { return weightKg; }
}
