import java.util.Objects;
import java.util.UUID;

/**
 * Абстрактний базовий клас, що описує працівника підприємства.
 * Реалізує інтерфейси Comparable та Identifiable (унікальний UUID).
 */
public abstract class Employee implements Comparable<Employee>, Identifiable {
    private UUID uuid;
    private String name;
    private String position;
    private double salary;
    private int experienceYears;
    private Department department;

    public Employee(String name, String position, double salary, int experienceYears, Department department) {
        this.uuid = UUID.randomUUID();
        setName(name);
        setPosition(position);
        setSalary(salary);
        setExperienceYears(experienceYears);
        setDepartment(department);
    }

    public Employee(Employee other) {
        if (other == null) {
            throw new InvalidEmployeeDataException("Об'єкт для копіювання не може бути null.");
        }
        this.uuid = UUID.randomUUID();
        this.name = other.name;
        this.position = other.position;
        this.salary = other.salary;
        this.experienceYears = other.experienceYears;
        this.department = other.department;
    }

    @Override
    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidEmployeeDataException("ПІБ працівника не може бути порожнім.");
        }
        this.name = name.trim();
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        if (position == null || position.trim().isEmpty()) {
            throw new InvalidEmployeeDataException("Посада не може бути порожньою.");
        }
        this.position = position.trim();
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        if (salary <= 0) {
            throw new InvalidEmployeeDataException("Заробітна плата повинна бути більшою за 0.");
        }
        this.salary = salary;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(int experienceYears) {
        if (experienceYears < 0) {
            throw new InvalidEmployeeDataException("Стаж роботи не може бути від'ємним.");
        }
        this.experienceYears = experienceYears;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        if (department == null) {
            throw new InvalidEmployeeDataException("Відділ не може бути null.");
        }
        this.department = department;
    }

    /**
     * Скорочений формат представлення об'єкта (ключові атрибути + UUID).
     */
    public String toShortString() {
        return String.format("%s (%s) | UUID: %s", name, position, uuid);
    }

    @Override
    public int compareTo(Employee other) {
        if (other == null) {
            return 1;
        }
        int nameCmp = this.name.compareToIgnoreCase(other.name);
        if (nameCmp != 0) {
            return nameCmp;
        }
        int exactNameCmp = this.name.compareTo(other.name);
        if (exactNameCmp != 0) {
            return exactNameCmp;
        }
        int posCmp = this.position.compareToIgnoreCase(other.position);
        if (posCmp != 0) {
            return posCmp;
        }
        int deptCmp = this.department.name().compareTo(other.department.name());
        if (deptCmp != 0) {
            return deptCmp;
        }
        int salaryCmp = Double.compare(this.salary, other.salary);
        if (salaryCmp != 0) {
            return salaryCmp;
        }
        int expCmp = Integer.compare(this.experienceYears, other.experienceYears);
        if (expCmp != 0) {
            return expCmp;
        }
        return this.getClass().getName().compareTo(other.getClass().getName());
    }

    @Override
    public String toString() {
        return String.format("Працівник: %s | Посада: %s | Відділ: %s | Зарплата: %.2f грн | Стаж: %d років | UUID: %s",
                name, position, department.getDisplayName(), salary, experienceYears, uuid);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Employee employee = (Employee) o;
        return Double.compare(employee.salary, salary) == 0 &&
                experienceYears == employee.experienceYears &&
                Objects.equals(name, employee.name) &&
                Objects.equals(position, employee.position) &&
                department == employee.department;
    }
}