package exception;

public class FoodNotFoundException extends InvalidInputException {

    public FoodNotFoundException(String name) {
        super("Food not found: " + name);
    }
}
