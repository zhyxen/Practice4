import java.util.List;
import java.util.Scanner;

/**
 * Головний клас драйвера консольного застосунку (Практична робота №12: JDBC).
 */
public class Main {
    private static final String FILE_NAME = "input.txt";
    private static Company company;
    private static DatabaseManager dbManager;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Помилка: Передайте шлях до конфігураційного файлу БД у параметрах запуску!");
            System.out.println("Приклад: java -cp \"out;lib/sqlite-jdbc.jar\" Main db.properties");
            return;
        }

        try {
            dbManager = new DatabaseManager(args[0]);
            dbManager.initSchema("schema.sql");
        } catch (Exception e) {
            System.out.println("Помилка ініціалізації підключення до БД: " + e.getMessage());
            return;
        }

        System.out.println("===== ЗАВАНТАЖЕННЯ ДАНИХ КОМПАНІЇ З ФАЙЛУ =====");
        company = FileManager.loadCompanyFromFile(FILE_NAME);

        boolean running = true;
        while (running) {
            System.out.println("\n===== ГОЛОВНЕ МЕНЮ (ПРАКТИЧНА №12: " + company.getName() + ") =====");
            System.out.println("1. Пошук об’єкта в компанії");
            System.out.println("2. Додати працівника (з урахуванням кількості та збереженням у БД)");
            System.out.println("3. Вивести інформацію про компанію та всіх працівників");
            System.out.println("4. Завершити роботу програми");
            System.out.print("Оберіть опцію (1-4): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    searchMenu();
                    break;
                case "2":
                    createNewObjectMenu();
                    break;
                case "3":
                    displayCompanyInfo();
                    break;
                case "4":
                    running = false;
                    System.out.println("\n===== ЗБЕРЕЖЕННЯ ДАНИХ КОМПАНІЇ У ФАЙЛ =====");
                    FileManager.saveCompanyToFile(company, FILE_NAME);
                    System.out.println("Роботу програми завершено.");
                    break;
                default:
                    System.out.println("Помилка: Оберіть коректний пункт меню (1-4).");
            }
        }
    }

    private static void searchMenu() {
        boolean inSearch = true;
        while (inSearch) {
            System.out.println("\n--- ПІДМЕНЮ ПОШУКУ В КОМПАНІЇ «" + company.getName() + "» ---");
            System.out.println("1. Пошук за ПІБ (частковий або повний збіг)");
            System.out.println("2. Пошук за відділом");
            System.out.println("3. Пошук за мінімальною заробітною платою");
            System.out.println("0. Повернутися до головного меню");
            System.out.print("Оберіть критерій пошуку (0-3): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    System.out.print("Введіть ПІБ або частину імені для пошуку: ");
                    String query = scanner.nextLine().trim();
                    printSearchResults(company.searchByName(query));
                    break;
                case "2":
                    Department dept = chooseDepartment();
                    if (dept != null) {
                        printSearchResults(company.searchByDepartment(dept));
                    }
                    break;
                case "3":
                    double minSalary = readDouble("Введіть мінімальну заробітну плату (грн): ");
                    printSearchResults(company.searchByMinSalary(minSalary));
                    break;
                case "0":
                    inSearch = false;
                    System.out.println("Повернення до головного меню...");
                    break;
                default:
                    System.out.println("Помилка: Оберіть пункт 0-3.");
            }
        }
    }

    private static void printSearchResults(List<Employee> results) {
        System.out.println("\n--- РЕЗУЛЬТАТИ ПОШУКУ ---");
        if (results.isEmpty()) {
            System.out.println("За вказаним критерієм працівників не знайдено.");
            return;
        }
        for (int i = 0; i < results.size(); i++) {
            System.out.println((i + 1) + ". " + results.get(i).toString());
        }
    }

    private static void createNewObjectMenu() {
        System.out.println("\n--- ДОДАВАННЯ ПРАЦІВНИКА ---");
        System.out.println("1. Базовий працівник (Employee)");
        System.out.println("2. Контрактний працівник (ContractEmployee)");
        System.out.println("3. Штатний працівник (FullTimeEmployee)");
        System.out.println("4. Стажер (InternEmployee)");
        System.out.println("5. Керівник (ExecutiveEmployee)");
        System.out.println("0. Повернутися до головного меню");
        System.out.print("Оберіть тип об’єкта (0-5): ");

        String typeChoice = scanner.nextLine().trim();
        if ("0".equals(typeChoice)) {
            return;
        }

        if (!typeChoice.equals("1") && !typeChoice.equals("2") && !typeChoice.equals("3")
                && !typeChoice.equals("4") && !typeChoice.equals("5")) {
            System.out.println("Помилка: Невірний тип об’єкта.");
            return;
        }

        System.out.print("Введіть ПІБ: ");
        String name = scanner.nextLine().trim();
        System.out.print("Введіть посаду: ");
        String position = scanner.nextLine().trim();
        double salary = readDouble("Введіть заробітну плату (грн): ");
        int experience = readInt("Введіть стаж роботи (років): ");
        Department dept = chooseDepartment();
        if (dept == null) {
            return;
        }

        Employee newEmp = null;
        switch (typeChoice) {
            case "1":
                newEmp = new Employee(name, position, salary, experience, dept);
                break;
            case "2":
                int months = readInt("Введіть тривалість контракту (місяців): ");
                newEmp = new ContractEmployee(name, position, salary, experience, dept, months);
                break;
            case "3":
                double bonus = readDouble("Введіть розмір річної премії (грн): ");
                newEmp = new FullTimeEmployee(name, position, salary, experience, dept, bonus);
                break;
            case "4":
                System.out.print("Введіть ПІБ ментора: ");
                String mentor = scanner.nextLine().trim();
                newEmp = new InternEmployee(name, position, salary, experience, dept, mentor);
                break;
            case "5":
                int stocks = readInt("Введіть кількість акцій/опціонів: ");
                newEmp = new ExecutiveEmployee(name, position, salary, experience, dept, stocks);
                break;
        }

        int quantity = readInt("Введіть кількість (штатних одиниць): ");
        if (newEmp != null && quantity > 0) {
            company.addNewEmployee(newEmp, quantity);
            System.out.println("Дані успішно додано/оновлено у компанії!");
            if (dbManager != null) {
                dbManager.insertEmployee(newEmp);
            }
        }
    }

    private static void displayCompanyInfo() {
        System.out.println("\n================ ІНФОРМАЦІЯ ПРО КОМПАНІЮ ================");
        System.out.println("Назва компанії: " + company.getName());
        System.out.println("Місто / Розташування: " + company.getLocation());

        List<Employee> employees = company.getEmployees();
        List<Integer> quantities = company.getQuantities();

        if (employees.isEmpty()) {
            System.out.println("Список працівників порожній.");
            return;
        }

        for (int i = 0; i < employees.size(); i++) {
            System.out.println((i + 1) + ". " + employees.get(i).toString()
                    + " | Кількість: " + quantities.get(i) + " шт.");
        }
    }

    private static Department chooseDepartment() {
        System.out.println("Оберіть відділ:");
        System.out.println("1. IT-відділ");
        System.out.println("2. Відділ кадрів");
        System.out.println("3. Фінансовий відділ");
        System.out.println("4. Відділ маркетингу");
        System.out.println("5. Відділ логістики");
        System.out.print("Пункт відділу (1-5): ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                return Department.IT;
            case "2":
                return Department.HR;
            case "3":
                return Department.FINANCE;
            case "4":
                return Department.MARKETING;
            case "5":
                return Department.LOGISTICS;
            default:
                System.out.println("Помилка: Невірний пункт відділу.");
                return null;
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("Помилка: Введіть коректне число.");
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Помилка: Введіть ціле число.");
            }
        }
    }
}