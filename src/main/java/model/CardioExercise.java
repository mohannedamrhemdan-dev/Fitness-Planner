package model;

import exception.InvalidInputException;

import java.time.LocalDate;

public class CardioExercise extends Exercise {

    private double distanceKm;

    public CardioExercise(String name, int minutes, int intensity, LocalDate date, double distanceKm)
            throws InvalidInputException {
        super(name, minutes, intensity, date);
        if (distanceKm < 0 || distanceKm > 200) {
            throw new InvalidInputException("Distance must be between 0 and 200 km.");
        }
        this.distanceKm = distanceKm;
    }

    public String getType() { return "CARDIO"; }

    public double getMet() {
        double[] met = {4.0, 7.0, 10.0};
        return met[getIntensity() - 1];
    }

    public double getLoadPerMinute() {
        double[] load = {0.5, 0.8, 1.2};
        return load[getIntensity() - 1];
    }

    public String getDetails() { return distanceKm + " km"; }

    public double getDistanceKm() { return distanceKm; }
}
