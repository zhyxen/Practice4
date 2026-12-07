import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Автотести JUnit 5 для перевірки кидання власних винятків (ЛР №18).
 */
public class CompanyExceptionTest {

    @Test
    void shouldThrowEmployeeNotFoundExceptionWhenDeletingNonExistingEmployee() {
        Company company = new Company("TechSolutions Ukraine", "Суми");
        Employee nonExisting = new ContractEmployee("Іван Петренко", "Розробник", 30000, 2, Department.IT, 12);

        assertThrows(EmployeeNotFoundException.class, () -> {
            company.delete(nonExisting);
        });
    }

    @Test
    void shouldThrowEmployeeNotFoundExceptionWhenUpdatingNonExistingEmployee() {
        Company company = new Company("TechSolutions Ukraine", "Суми");
        Employee existing = new FullTimeEmployee("Олена Коваль", "HR", 25000, 3, Department.HR, 5000);
        Employee updated = new FullTimeEmployee("Олена Коваль", "Senior HR", 35000, 4, Department.HR, 8000);

        assertThrows(EmployeeNotFoundException.class, () -> {
            company.update(existing, updated);
        });
    }

    @Test
    void shouldThrowInvalidEmployeeDataExceptionWhenCreatingEmployeeWithNegativeSalary() {
        assertThrows(InvalidEmployeeDataException.class, () -> {
            new ContractEmployee("Тест Працівник", "Аналітик", -5000, 1, Department.IT, 6);
        });
    }

    @Test
    void shouldThrowInvalidEmployeeDataExceptionWhenAddingZeroQuantity() {
        Company company = new Company("TechSolutions Ukraine", "Суми");
        Employee emp = new InternEmployee("Анна Бондар", "Стажер", 12000, 0, Department.IT, "Олексій Сидоренко");

        assertThrows(InvalidEmployeeDataException.class, () -> {
            company.addNewEmployee(emp, 0);
        });
    }

    @Test
    void shouldThrowInvalidEmployeeDataExceptionWhenUpdatingWithNullObject() {
        Company company = new Company("TechSolutions Ukraine", "Суми");
        Employee existing = new ExecutiveEmployee("Максим Савченко", "Директор", 90000, 8, Department.IT, 200);
        company.addNewEmployee(existing, 1);

        assertThrows(InvalidEmployeeDataException.class, () -> {
            company.update(existing, null);
        });
    }
}