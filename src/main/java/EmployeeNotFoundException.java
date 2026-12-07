/**
 * Власний виняток, що викидається при спробі модифікації, видалення
 * або обов'язкового пошуку неіснуючого працівника в компанії.
 */
public class EmployeeNotFoundException extends RuntimeException {
    public EmployeeNotFoundException(String message) {
        super(message);
    }
}