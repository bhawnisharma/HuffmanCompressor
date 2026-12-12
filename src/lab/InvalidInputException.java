package lab;

/** Custom CHECKED exception used by the Java Lab (syllabus: custom exceptions). */
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
