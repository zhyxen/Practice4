import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Клас-контейнер Company (агрегація), що зберігає колекцію працівників та їх кількість.
 * Викидає власні винятки EmployeeNotFoundException та DuplicateEmployeeException.
 */
public class Company {
    private String name;
    private String location;
    private List<Employee> employees;
    private List<Integer> quantities;

    public Company(String name, String location) {
        this.name = name;
        this.location = location;
        this.employees = new ArrayList<>();
        this.quantities = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public List<Employee> getEmployees() {
        return employees;
    }

    public List<Integer> getQuantities() {
        return quantities;
    }

    /**
     * Модифікує існуючий об'єкт працівника у колекції компанії на оновлений об'єкт.
     *
     * @throws EmployeeNotFoundException якщо existingObject дорівнює null або відсутній у колекції
     * @throws InvalidEmployeeDataException якщо newObject дорівнює null
     */
    public boolean update(Employee existingObject, Employee newObject) {
        if (newObject == null) {
            throw new InvalidEmployeeDataException("Оновлений об'єкт працівника не може бути null.");
        }
        if (existingObject == null || employees.isEmpty()) {
            throw new EmployeeNotFoundException("Неможливо оновити працівника: об'єкт не знайдено у компанії.");
        }
        for (int i = 0; i < employees.size(); i++) {
            Employee current = employees.get(i);
            if (current == existingObject || current.equals(existingObject)) {
                employees.set(i, newObject);
                return true;
            }
        }
        throw new EmployeeNotFoundException("Працівника «" + existingObject.getName() + "» не знайдено у компанії для оновлення.");
    }

    /**
     * Видаляє існуючий об'єкт працівника з колекції компанії разом із відповідною кількістю.
     *
     * @throws EmployeeNotFoundException якщо колекція порожня або об'єкт не знайдено
     */
    public boolean delete(Employee existingObject) {
        if (existingObject == null || employees.isEmpty()) {
            throw new EmployeeNotFoundException("Неможливо видалити працівника: колекція порожня або об'єкт не вказано.");
        }
        for (int i = 0; i < employees.size(); i++) {
            Employee current = employees.get(i);
            if (current == existingObject || current.equals(existingObject)) {
                employees.remove(i);
                quantities.remove(i);
                return true;
            }
        }
        throw new EmployeeNotFoundException("Працівника «" + existingObject.getName() + "» не знайдено у компанії для видалення.");
    }

    /**
     * Пошук працівника за об'єктом UUID.
     */
    public Employee findByUuid(UUID targetUuid) {
        if (targetUuid == null) {
            return null;
        }
        for (int i = 0; i < employees.size(); i++) {
            Employee emp = employees.get(i);
            if (targetUuid.equals(emp.getUuid())) {
                return emp;
            }
        }
        return null;
    }

    /**
     * Пошук працівника за рядковим представленням UUID.
     */
    public Employee findByUuid(String uuidText) {
        if (uuidText == null || uuidText.trim().isEmpty()) {
            throw new IllegalArgumentException("UUID не може бути порожнім.");
        }
        UUID parsedUuid = UUID.fromString(uuidText.trim());
        return findByUuid(parsedUuid);
    }

    public List<Employee> getSortedEmployees() {
        List<Employee> sortedList = new ArrayList<>(employees);
        Collections.sort(sortedList);
        return sortedList;
    }

    public List<Employee> getSortedEmployees(Comparator<Employee> comparator) {
        List<Employee> sortedList = new ArrayList<>(employees);
        if (comparator != null) {
            Collections.sort(sortedList, comparator);
        } else {
            Collections.sort(sortedList);
        }
        return sortedList;
    }

    public int getQuantityForEmployee(Employee target) {
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i) == target || employees.get(i).equals(target)) {
                return quantities.get(i).intValue();
            }
        }
        return 1;
    }

    /**
     * Додає нового працівника або збільшує кількість для ідентичного за посадою/ПІБ/зарплатою запису.
     *
     * @throws InvalidEmployeeDataException якщо працівник null або кількість <= 0
     * @throws DuplicateEmployeeException якщо передано інший екземпляр з тим самим UUID
     */
    public void addNewEmployee(Employee emp, int quantity) {
        if (emp == null) {
            throw new InvalidEmployeeDataException("Об'єкт працівника не може бути null.");
        }
        if (quantity <= 0) {
            throw new InvalidEmployeeDataException("Кількість штатних одиниць має бути більшою за 0.");
        }
        for (int i = 0; i < employees.size(); i++) {
            Employee existing = employees.get(i);
            if (existing.getUuid().equals(emp.getUuid()) && existing != emp) {
                throw new DuplicateEmployeeException("Працівник із UUID «" + emp.getUuid() + "» вже існує у компанії.");
            }
            if (isSameEmployee(existing, emp)) {
                Integer currentQty = quantities.get(i);
                quantities.set(i, Integer.valueOf(currentQty.intValue() + quantity));
                return;
            }
        }
        employees.add(emp);
        quantities.add(Integer.valueOf(quantity));
    }

    private boolean isSameEmployee(Employee a, Employee b) {
        return a.getClass().equals(b.getClass())
                && a.getName().equalsIgnoreCase(b.getName())
                && a.getPosition().equalsIgnoreCase(b.getPosition())
                && Double.compare(a.getSalary(), b.getSalary()) == 0
                && a.getDepartment() == b.getDepartment();
    }

    public List<Employee> searchByName(String query) {
        List<Employee> results = new ArrayList<>();
        String lowerQuery = query.toLowerCase();
        for (int i = 0; i < employees.size(); i++) {
            Employee emp = employees.get(i);
            if (emp.getName().toLowerCase().contains(lowerQuery)) {
                results.add(emp);
            }
        }
        return results;
    }

    public List<Employee> searchByDepartment(Department targetDept) {
        List<Employee> results = new ArrayList<>();
        for (int i = 0; i < employees.size(); i++) {
            Employee emp = employees.get(i);
            if (emp.getDepartment() == targetDept) {
                results.add(emp);
            }
        }
        return results;
    }

    public List<Employee> searchByMinSalary(double minSalary) {
        List<Employee> results = new ArrayList<>();
        for (int i = 0; i < employees.size(); i++) {
            Employee emp = employees.get(i);
            if (emp.getSalary() >= minSalary) {
                results.add(emp);
            }
        }
        return results;
    }
}