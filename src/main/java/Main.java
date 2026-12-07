import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

/**
 * Головний клас-драйвер для ЛР№18 (власні винятки Custom Exceptions та їх обробка).
 */
public class Main {
    private static final String FILE_NAME = "input.txt";
    private static final Scanner scanner = new Scanner(System.in, "UTF-8");
    private static Company company;

    public static void main(String[] args) {
        System.out.println("===== ЗАВАНТАЖЕННЯ ДАНИХ КОМПАНІЇ З ФАЙЛУ =====");
        company = FileManager.loadCompanyFromFile(FILE_NAME);

        boolean running = true;
        while (running) {
            System.out.println("\n===== ГОЛОВНЕ МЕНЮ (ЛАБОРАТОРНА №18: " + company.getName() + ") =====");
            System.out.println("1. Пошук об’єкта в компанії (зокрема за UUID)");
            System.out.println("2. Додати працівника (з урахуванням кількості)");
            System.out.println("3. Модифікувати працівника");
            System.out.println("4. Видалити працівника");
            System.out.println("5. Вивести інформацію про компанію та всіх працівників");
            System.out.println("6. Вивести відсортовану інформацію про всіх працівників");
            System.out.println("7. Завершити роботу програми");
            System.out.print("Оберіть опцію (1-7): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    searchMenu();
                    break;
                case "2":
                    createNewObjectMenu();
                    break;
                case "3":
                    modifyEmployeeMenu();
                    break;
                case "4":
                    deleteEmployeeMenu();
                    break;
                case "5":
                    displayCompanyInfo();
                    break;
                case "6":
                    sortMenu();
                    break;
                case "7":
                    running = false;
                    System.out.println("\n===== ЗБЕРЕЖЕННЯ ДАНИХ КОМПАНІЇ У ФАЙЛ =====");
                    FileManager.saveCompanyToFile(company, FILE_NAME);
                    System.out.println("Роботу програми завершено.");
                    break;
                default:
                    System.out.println("Помилка: Оберіть коректний пункт меню (1-7).");
            }
        }
    }

    // ================= ЗАВДАННЯ 1: МОДИФІКАЦІЯ ПРАЦІВНИКА (update) =================

    private static void modifyEmployeeMenu() {
        List<Employee> employees = company.getEmployees();
        if (employees.isEmpty()) {
            System.out.println("\nСписок працівників порожній. Модифікація неможлива.");
            return;
        }

        System.out.println("\n===== МОДИФІКАЦІЯ ПРАЦІВНИКА =====");
        for (int i = 0; i < employees.size(); i++) {
            System.out.println((i + 1) + ". " + employees.get(i));
        }
        System.out.println("0. Повернутися в головне меню");

        int indexChoice = readInt("Оберіть номер працівника для модифікації (0-" + employees.size() + "): ");
        if (indexChoice == 0) {
            System.out.println("Модифікацію скасовано.");
            return;
        }
        if (indexChoice < 1 || indexChoice > employees.size()) {
            System.out.println("Помилка: Працівника з таким номером не знайдено.");
            return;
        }

        Employee existing = employees.get(indexChoice - 1);
        System.out.println("\nОбрано: " + existing);
        System.out.println("Оберіть атрибут для зміни:");
        System.out.println("1. ПІБ");
        System.out.println("2. Посада");
        System.out.println("3. Заробітна плата");
        System.out.println("4. Стаж роботи");
        System.out.println("5. Відділ");
        System.out.println("6. Специфічний атрибут підкласу (контракт / премія / ментор / опціони)");
        System.out.println("0. Скасувати");

        String attrChoice = scanner.nextLine().trim();
        if ("0".equals(attrChoice)) {
            System.out.println("Модифікацію скасовано.");
            return;
        }

        String name = existing.getName();
        String position = existing.getPosition();
        double salary = existing.getSalary();
        int experience = existing.getExperienceYears();
        Department dept = existing.getDepartment();

        try {
            switch (attrChoice) {
                case "1":
                    name = readString("Введіть нове ПІБ: ");
                    break;
                case "2":
                    position = readString("Введіть нову посаду: ");
                    break;
                case "3":
                    salary = readDouble("Введіть нову заробітну плату (грн): ");
                    break;
                case "4":
                    experience = readInt("Введіть новий стаж роботи (років): ");
                    break;
                case "5":
                    dept = chooseDepartment();
                    break;
                case "6":
                    break;
                default:
                    System.out.println("Помилка: Некоректний вибір атрибута (0-6).");
                    return;
            }

            Employee updated = buildUpdatedEmployee(existing, name, position, salary, experience, dept, "6".equals(attrChoice));
            company.update(existing, updated);
            System.out.println("Успіх: Дані працівника оновлено! Новий стан: " + updated);
        } catch (InvalidEmployeeDataException e) {
            System.out.println("Перехоплено виняток InvalidEmployeeDataException: " + e.getMessage());
        } catch (EmployeeNotFoundException e) {
            System.out.println("Перехоплено виняток EmployeeNotFoundException: " + e.getMessage());
        }
    }

    private static Employee buildUpdatedEmployee(Employee existing,
                                                 String name,
                                                 String position,
                                                 double salary,
                                                 int experience,
                                                 Department dept,
                                                 boolean editSpecific) {
        if (existing instanceof ContractEmployee) {
            ContractEmployee ce = (ContractEmployee) existing;
            int months = editSpecific
                    ? readInt("Введіть нову тривалість контракту (місяців): ")
                    : ce.getContractMonths();
            return new ContractEmployee(name, position, salary, experience, dept, months);
        }
        if (existing instanceof FullTimeEmployee) {
            FullTimeEmployee fte = (FullTimeEmployee) existing;
            double bonus = editSpecific
                    ? readDouble("Введіть новий розмір річної премії (грн): ")
                    : fte.getAnnualBonus();
            return new FullTimeEmployee(name, position, salary, experience, dept, bonus);
        }
        if (existing instanceof InternEmployee) {
            InternEmployee ie = (InternEmployee) existing;
            String mentor = editSpecific
                    ? readString("Введіть нове ПІБ ментора: ")
                    : ie.getMentorName();
            return new InternEmployee(name, position, salary, experience, dept, mentor);
        }
        if (existing instanceof ExecutiveEmployee) {
            ExecutiveEmployee ee = (ExecutiveEmployee) existing;
            int options = editSpecific
                    ? readInt("Введіть нову кількість опціонів (шт.): ")
                    : ee.getStockOptionsCount();
            return new ExecutiveEmployee(name, position, salary, experience, dept, options);
        }
        return null;
    }

    // ================= ЗАВДАННЯ 2: ВИДАЛЕННЯ ПРАЦІВНИКА (delete) =================

    private static void deleteEmployeeMenu() {
        List<Employee> employees = company.getEmployees();
        if (employees.isEmpty()) {
            System.out.println("\nСписок працівників порожній. Немає об'єктів для видалення.");
            return;
        }

        System.out.println("\n===== ВИДАЛЕННЯ ПРАЦІВНИКА =====");
        for (int i = 0; i < employees.size(); i++) {
            System.out.println((i + 1) + ". " + employees.get(i));
        }
        System.out.println((employees.size() + 1) + ". Тест винятку: спроба видалити неіснуючого працівника");
        System.out.println("0. Повернутися в головне меню");

        int maxOption = employees.size() + 1;
        int indexChoice = readInt("Оберіть пункт (0-" + maxOption + "): ");
        if (indexChoice == 0) {
            System.out.println("Видалення скасовано.");
            return;
        }
        if (indexChoice == maxOption) {
            try {
                Employee ghost = new ContractEmployee("Неіснуючий Працівник", "Тест", 10000, 1, Department.IT, 6);
                company.delete(ghost);
            } catch (EmployeeNotFoundException e) {
                System.out.println("Перехоплено виняток EmployeeNotFoundException: " + e.getMessage());
            }
            return;
        }
        if (indexChoice < 1 || indexChoice > employees.size()) {
            System.out.println("Помилка: Працівника з таким номером не знайдено.");
            return;
        }

        Employee target = employees.get(indexChoice - 1);
        System.out.println("Ви дійсно бажаєте видалити: " + target + "?");
        String confirm = readString("Підтвердіть видалення (так / ні): ");

        if (!"так".equalsIgnoreCase(confirm) && !"yes".equalsIgnoreCase(confirm) && !"y".equalsIgnoreCase(confirm)) {
            System.out.println("Видалення скасовано користувачем.");
            return;
        }

        try {
            company.delete(target);
            System.out.println("Успіх: Працівника успішно видалено з компанії.");
        } catch (EmployeeNotFoundException e) {
            System.out.println("Перехоплено виняток EmployeeNotFoundException: " + e.getMessage());
        }
    }

    // ================= ПІДМЕНЮ СОРТУВАННЯ ЧЕРЕЗ ЛЯМБДА-ВИРАЗИ Comparator =================

    private static void sortMenu() {
        boolean inSort = true;
        while (inSort) {
            System.out.println("\n--- ОБЕРІТЬ КРИТЕРІЙ СОРТУВАННЯ (Lambda) ---");
            System.out.println("1. Сортувати за ПІБ (за алфавітом, А-Я)");
            System.out.println("2. Сортувати за заробітною платою (за спаданням)");
            System.out.println("3. Сортувати за стажем роботи (за спаданням)");
            System.out.println("4. Сортувати за відділом (за алфавітом)");
            System.out.println("0. Повернутися в головне меню");
            System.out.print("Оберіть критерій сортування (0-4): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    Comparator<Employee> byNameComparator = (o1, o2) -> {
                        int res = o1.getName().compareToIgnoreCase(o2.getName());
                        return res != 0 ? res : o1.compareTo(o2);
                    };
                    printSortedEmployees(byNameComparator, "за ПІБ (А-Я)");
                    break;

                case "2":
                    Comparator<Employee> bySalaryDescComparator = (o1, o2) -> {
                        int res = Double.compare(o2.getSalary(), o1.getSalary());
                        return res != 0 ? res : o1.compareTo(o2);
                    };
                    printSortedEmployees(bySalaryDescComparator, "за заробітною платою (за спаданням)");
                    break;

                case "3":
                    Comparator<Employee> byExperienceDescComparator = (o1, o2) -> {
                        int res = Integer.compare(o2.getExperienceYears(), o1.getExperienceYears());
                        return res != 0 ? res : o1.compareTo(o2);
                    };
                    printSortedEmployees(byExperienceDescComparator, "за стажем роботи (за спаданням)");
                    break;

                case "4":
                    Comparator<Employee> byDepartmentComparator = (o1, o2) -> {
                        int res = o1.getDepartment().getDisplayName()
                                .compareToIgnoreCase(o2.getDepartment().getDisplayName());
                        return res != 0 ? res : o1.compareTo(o2);
                    };
                    printSortedEmployees(byDepartmentComparator, "за відділом (А-Я)");
                    break;

                case "0":
                    inSort = false;
                    System.out.println("Повернення до головного меню...");
                    break;

                default:
                    System.out.println("Помилка: Оберіть коректний критерій сортування (0-4).");
            }
        }
    }

    private static void printSortedEmployees(Comparator<Employee> comparator, String criteriaTitle) {
        System.out.println("\n======== ВІДСОРТОВАНИЙ СПИСОК ПРАЦІВНИКІВ (" + criteriaTitle + ") ========");
        List<Employee> sorted = company.getSortedEmployees(comparator);

        if (sorted.isEmpty()) {
            System.out.println("Список працівників порожній. Немає об’єктів для сортування.");
        } else {
            for (int i = 0; i < sorted.size(); i++) {
                Employee emp = sorted.get(i);
                int qty = company.getQuantityForEmployee(emp);
                System.out.println((i + 1) + ". " + emp + " | Кількість: " + qty + " шт.");
            }
        }
    }

    // ================= ПІДМЕНЮ ПОШУКУ ЧЕРЕЗ КЛАС COMPANY =================

    private static void searchMenu() {
        boolean inSearch = true;
        while (inSearch) {
            System.out.println("\n--- ПІДМЕНЮ ПОШУКУ В КОМПАНІЇ «" + company.getName() + "» ---");
            System.out.println("1. Пошук за ПІБ (частковий або повний збіг)");
            System.out.println("2. Пошук за відділом");
            System.out.println("3. Пошук за мінімальною заробітною платою");
            System.out.println("4. Пошук за UUID");
            System.out.println("0. Повернутися до головного меню");
            System.out.print("Оберіть критерій пошуку (0-4): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    String nameQuery = readString("Введіть ПІБ або частину імені для пошуку: ");
                    List<Employee> byName = company.searchByName(nameQuery);
                    printSearchResults(byName);
                    break;
                case "2":
                    Department targetDept = chooseDepartment();
                    List<Employee> byDept = company.searchByDepartment(targetDept);
                    printSearchResults(byDept);
                    break;
                case "3":
                    double minSalary = readDouble("Введіть мінімальну заробітну плату (грн): ");
                    List<Employee> bySalary = company.searchByMinSalary(minSalary);
                    printSearchResults(bySalary);
                    break;
                case "4":
                    searchByUuidOption();
                    break;
                case "0":
                    inSearch = false;
                    System.out.println("Повернення до головного меню...");
                    break;
                default:
                    System.out.println("Помилка: Некоректний вибір критерію пошуку (0-4).");
            }
        }
    }

    private static void searchByUuidOption() {
        String uuidInput = readString("Введіть UUID працівника: ");
        try {
            Employee found = company.findByUuid(uuidInput);
            System.out.println("\n--- РЕЗУЛЬТАТ ПОШУКУ ЗА UUID ---");
            if (found != null) {
                int qty = company.getQuantityForEmployee(found);
                System.out.println("Знайдено: " + found + " | Кількість: " + qty + " шт.");
            } else {
                System.out.println("Об’єкт із UUID «" + uuidInput + "» не знайдено.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: Некоректний формат UUID («" + uuidInput + "»). Очікується формат xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx.");
        }
    }

    private static void printSearchResults(List<Employee> results) {
        System.out.println("\n--- РЕЗУЛЬТАТИ ПОШУКУ ---");
        if (results.isEmpty()) {
            System.out.println("Жоден об’єкт не відповідає умовам пошуку.");
        } else {
            for (int i = 0; i < results.size(); i++) {
                System.out.println((i + 1) + ". " + results.get(i));
            }
        }
    }

    // ================= ДОДАВАННЯ ПРАЦІВНИКІВ ЧЕРЕЗ addNewEmployee =================

    private static void createNewObjectMenu() {
        System.out.println("\n--- ОБРАННЯ ТИПУ НОВОГО ПРАЦІВНИКА (підкласи Employee) ---");
        System.out.println("1. Контрактний працівник (ContractEmployee)");
        System.out.println("2. Штатний працівник (FullTimeEmployee)");
        System.out.println("3. Стажер (InternEmployee)");
        System.out.println("4. Керівник (ExecutiveEmployee)");
        System.out.println("0. Повернутися до головного меню");
        System.out.print("Оберіть тип об'єкта (0-4): ");

        String typeChoice = scanner.nextLine().trim();
        switch (typeChoice) {
            case "1":
                createContractEmployee();
                break;
            case "2":
                createFullTimeEmployee();
                break;
            case "3":
                createInternEmployee();
                break;
            case "4":
                createExecutiveEmployee();
                break;
            case "0":
                System.out.println("Повернення до головного меню...");
                break;
            default:
                System.out.println("Помилка: Некоректний вибір типу об'єкта.");
        }
    }

    private static void createContractEmployee() {
        System.out.println("\n--- Додавання контрактного працівника ---");
        String name = readString("Введіть ПІБ: ");
        String position = readString("Введіть посаду: ");
        double salary = readDouble("Введіть заробітну плату (грн): ");
        int experience = readInt("Введіть стаж роботи (років): ");
        Department dept = chooseDepartment();
        int contractMonths = readInt("Введіть тривалість контракту (місяців): ");
        int quantity = readInt("Введіть кількість (штатних одиниць): ");

        try {
            ContractEmployee emp = new ContractEmployee(name, position, salary, experience, dept, contractMonths);
            company.addNewEmployee(emp, quantity);
            System.out.println("Дані успішно додано! Присвоєно UUID: " + emp.getUuid());
        } catch (InvalidEmployeeDataException e) {
            System.out.println("Перехоплено виняток InvalidEmployeeDataException: " + e.getMessage());
        } catch (DuplicateEmployeeException e) {
            System.out.println("Перехоплено виняток DuplicateEmployeeException: " + e.getMessage());
        }
    }

    private static void createFullTimeEmployee() {
        System.out.println("\n--- Додавання штатного працівника ---");
        String name = readString("Введіть ПІБ: ");
        String position = readString("Введіть посаду: ");
        double salary = readDouble("Введіть заробітну плату (грн): ");
        int experience = readInt("Введіть стаж роботи (років): ");
        Department dept = chooseDepartment();
        double bonus = readDouble("Введіть розмір річної премії (грн): ");
        int quantity = readInt("Введіть кількість (штатних одиниць): ");

        try {
            FullTimeEmployee emp = new FullTimeEmployee(name, position, salary, experience, dept, bonus);
            company.addNewEmployee(emp, quantity);
            System.out.println("Дані успішно додано! Присвоєно UUID: " + emp.getUuid());
        } catch (InvalidEmployeeDataException e) {
            System.out.println("Перехоплено виняток InvalidEmployeeDataException: " + e.getMessage());
        } catch (DuplicateEmployeeException e) {
            System.out.println("Перехоплено виняток DuplicateEmployeeException: " + e.getMessage());
        }
    }

    private static void createInternEmployee() {
        System.out.println("\n--- Додавання стажера ---");
        String name = readString("Введіть ПІБ стажера: ");
        String position = readString("Введіть посаду: ");
        double salary = readDouble("Введіть стипендію/зарплату (грн): ");
        int experience = readInt("Введіть стаж роботи (років): ");
        Department dept = chooseDepartment();
        String mentor = readString("Введіть ПІБ ментора (наставника): ");
        int quantity = readInt("Введіть кількість (штатних одиниць): ");

        try {
            InternEmployee emp = new InternEmployee(name, position, salary, experience, dept, mentor);
            company.addNewEmployee(emp, quantity);
            System.out.println("Дані успішно додано! Присвоєно UUID: " + emp.getUuid());
        } catch (InvalidEmployeeDataException e) {
            System.out.println("Перехоплено виняток InvalidEmployeeDataException: " + e.getMessage());
        } catch (DuplicateEmployeeException e) {
            System.out.println("Перехоплено виняток DuplicateEmployeeException: " + e.getMessage());
        }
    }

    private static void createExecutiveEmployee() {
        System.out.println("\n--- Додавання керівника ---");
        String name = readString("Введіть ПІБ керівника: ");
        String position = readString("Введіть посаду: ");
        double salary = readDouble("Введіть заробітну плату (грн): ");
        int experience = readInt("Введіть стаж роботи (років): ");
        Department dept = chooseDepartment();
        int stockOptions = readInt("Введіть кількість опціонів/акцій (шт.): ");
        int quantity = readInt("Введіть кількість (штатних одиниць): ");

        try {
            ExecutiveEmployee emp = new ExecutiveEmployee(name, position, salary, experience, dept, stockOptions);
            company.addNewEmployee(emp, quantity);
            System.out.println("Дані успішно додано! Присвоєно UUID: " + emp.getUuid());
        } catch (InvalidEmployeeDataException e) {
            System.out.println("Перехоплено виняток InvalidEmployeeDataException: " + e.getMessage());
        } catch (DuplicateEmployeeException e) {
            System.out.println("Перехоплено виняток DuplicateEmployeeException: " + e.getMessage());
        }
    }

    private static void displayCompanyInfo() {
        System.out.println("\n================ ІНФОРМАЦІЯ ПРО КОМПАНІЮ ================");
        System.out.println("Назва компанії: " + company.getName());
        System.out.println("Місто / Розташування: " + company.getLocation());
        List<Employee> employees = company.getEmployees();
        List<Integer> quantities = company.getQuantities();

        if (employees.isEmpty()) {
            System.out.println("У компанії ще немає працівників.");
        } else {
            for (int i = 0; i < employees.size(); i++) {
                System.out.println((i + 1) + ". " + employees.get(i) + " | Кількість: " + quantities.get(i) + " шт.");
            }
        }
    }

    private static Department chooseDepartment() {
        System.out.println("Оберіть відділ:");
        Department[] departments = Department.values();
        for (int i = 0; i < departments.length; i++) {
            System.out.println((i + 1) + ". " + departments[i].getDisplayName());
        }
        while (true) {
            int choice = readInt("Пункт відділу (1-" + departments.length + "): ");
            if (choice >= 1 && choice <= departments.length) {
                return departments[choice - 1];
            }
            System.out.println("Помилка: Некоректний вибір відділу.");
        }
    }

    private static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) return input;
            System.out.println("Помилка: Введення не може бути порожнім.");
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Помилка: Введіть коректне число.");
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Помилка: Введіть ціле число.");
            }
        }
    }
}