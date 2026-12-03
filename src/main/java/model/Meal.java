package model;

import exception.InvalidInputException;

import java.util.ArrayList;

public class Meal {

    private String name;
    private ArrayList<MealItem> items = new ArrayList<>();

    public Meal(String name) {
        this.name = name;
    }

    public void addItem(MealItem item) {
        items.add(item);
    }

    public void replaceItem(int index, MealItem newItem) throws InvalidInputException {
        if (index < 0 || index >= items.size()) {
            throw new InvalidInputException("There is no item number " + (index + 1) + " in " + name + ".");
        }
        items.set(index, newItem);
    }

    public double getCalories() {
        double total = 0;
        for (MealItem item : items) total += item.getCalories();
        return total;
    }

    public double getProtein() {
        double total = 0;
        for (MealItem item : items) total += item.getProtein();
        return total;
    }

    public double getCarbs() {
        double total = 0;
        for (MealItem item : items) total += item.getCarbs();
        return total;
    }

    public double getFat() {
        double total = 0;
        for (MealItem item : items) total += item.getFat();
        return total;
    }

    public String getName() { return name; }
    public ArrayList<MealItem> getItems() { return items; }

    public String totalsText() {
        return Math.round(getCalories()) + " kcal, P " + Math.round(getProtein()) + " g, C "
                + Math.round(getCarbs()) + " g, F " + Math.round(getFat()) + " g";
    }
}
