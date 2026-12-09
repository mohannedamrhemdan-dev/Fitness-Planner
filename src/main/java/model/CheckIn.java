package model;

import exception.InvalidInputException;

import java.time.LocalDate;

public class CheckIn {

    private LocalDate date;
    private double sleepHours;
    private int soreness;
    private int energy;

    public CheckIn(LocalDate date, double sleephours, int soreness, int energy) throws InvalidInputException {
        if (sleephours < 0 || sleephours > 16) {
            throw new InvalidInputException("Sleep must be between 0 and 16 hours.");
        }
        if (soreness < 1 || soreness > 5 || energy < 1 || energy > 5) {
            throw new InvalidInputException("Soreness and energy must be between 1 and 5.");
        }
        this.date = date;
        this.sleepHours = sleephours;
        this.soreness = soreness;
        this.energy = energy;
    }

    public LocalDate getDate() { return date; }
    public double getsleepHours() { return sleepHours; }
    public int getSoreness() { return soreness; }
    public int getEnergy() { return energy; }
}
