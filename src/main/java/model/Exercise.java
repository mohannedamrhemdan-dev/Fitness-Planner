package model;

import exception.InvalidInputException;

import java.time.LocalDate;

public abstract class Exercise {
    private String name;
    private int minutes;
    private int intensity;
    private LocalDate date;

    public Exercise(String name, int minutes, int intensity, LocalDate date) throws InvalidInputException {
        if (name == null || name.trim().isEmpty() || name.contains(",")) {
            throw new InvalidInputException("Exercise name canot be empty or contain commas.");
        }
        if (minutes < 1 || minutes > 300) {
            throw new InvalidInputException("Duration must be between 1 and 300 minutes.");
        }
        if (intensity < 1 || intensity > 3) {
            throw new InvalidInputException("Intensity must be 1, 2 or 3.");
        }
        this.name = name.trim();
        this.minutes = minutes;
        this.intensity = intensity;
        this.date = date;
    }

    public abstract String getType();

    public abstract double getMet();

    public abstract double getLoadPerMinute();

    public abstract String getDetails();

    public double getCaloriesBurned(double weightKg) {
        return getMet() * weightKg * minutes / 60.0;
    }

    public double getTrainingLoad() {
        return minutes * getLoadPerMinute();
    }

    public String getName() { return name; }
    public int getMinutes() { return minutes; }
    public int getIntensity() { return intensity; }
    public LocalDate getDate() { return date; }

    public String toString() {
        String[] levels = {"low", "medium", "high"};
        return date + "  " + getType() + "  " + name + ", " + minutes + " min, " + levels[intensity - 1]
                + " intensity, " + getDetails();
    }
}
