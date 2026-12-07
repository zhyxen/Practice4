/**
 * Власний виняток, що викидається при спробі додати працівника
 * з дублікатом унікального ідентифікатора UUID.
 */
public class DuplicateEmployeeException extends RuntimeException {
    public DuplicateEmployeeException(String message) {
        super(message);
    }
}