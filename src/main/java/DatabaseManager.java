import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Клас для роботи з реляційною базою даних через JDBC (Практична робота №12).
 */
public class DatabaseManager {
    private String url;
    private String user;
    private String password;

    public DatabaseManager(String configFilePath) throws IOException {
        Properties props = new Properties();
        try (InputStream input = new FileInputStream(configFilePath)) {
            props.load(input);
        }
        this.url = props.getProperty("db.url");
        this.user = props.getProperty("db.user", "");
        this.password = props.getProperty("db.password", "");

        if (this.url == null || this.url.trim().isEmpty()) {
            throw new IllegalArgumentException("У конфігураційному файлі відсутній параметр db.url");
        }
    }

    private Connection getConnection() throws SQLException {
        if (user == null || user.isEmpty()) {
            return DriverManager.getConnection(url);
        }
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Ініціалізація таблиці з файлу schema.sql.
     */
    public void initSchema(String schemaFilePath) {
        try {
            byte[] encoded = Files.readAllBytes(Paths.get(schemaFilePath));
            String sql = new String(encoded, StandardCharsets.UTF_8);

            try (Connection conn = getConnection();
                 Statement stmt = conn.createStatement()) {
                stmt.execute(sql);
                System.out.println("[DB] Таблицю employees_jdbc успішно перевірено/створено.");
            }
        } catch (IOException e) {
            System.out.println("[DB Помилка] Не вдалося прочитати файл схеми " + schemaFilePath + ": " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("[DB Помилка] Помилка SQL під час створення таблиці: " + e.getMessage());
        }
    }

    /**
     * Збереження створеного об'єкта працівника в таблицю через PreparedStatement.
     */
    public void insertEmployee(Employee emp) {
        if (emp == null) {
            return;
        }

        String sql = "INSERT INTO employees_jdbc (type, name, position, salary, experience, department, extra_info) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        String type = resolveEmployeeType(emp);
        String extraInfo = resolveExtraInfo(emp);

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, type);
            pstmt.setString(2, emp.getName());
            pstmt.setString(3, emp.getPosition());
            pstmt.setDouble(4, emp.getSalary());
            pstmt.setInt(5, emp.getExperienceYears());
            pstmt.setString(6, emp.getDepartment().name());

            if (extraInfo != null) {
                pstmt.setString(7, extraInfo);
            } else {
                pstmt.setNull(7, java.sql.Types.VARCHAR);
            }

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("[DB] Запис успішно додано у БД (type = " + type + ", ПІБ = " + emp.getName() + ").");
            }
        } catch (SQLException e) {
            System.out.println("[DB Помилка] Не вдалося виконати INSERT у базу даних: " + e.getMessage());
        }
    }

    private String resolveEmployeeType(Employee emp) {
        if (emp instanceof ContractEmployee) {
            return "CONTRACT";
        } else if (emp instanceof FullTimeEmployee) {
            return "FULLTIME";
        } else if (emp instanceof InternEmployee) {
            return "INTERN";
        } else if (emp instanceof ExecutiveEmployee) {
            return "EXECUTIVE";
        }
        return "EMPLOYEE";
    }

    private String resolveExtraInfo(Employee emp) {
        if (emp instanceof ContractEmployee) {
            ContractEmployee c = (ContractEmployee) emp;
            return "Контракт: " + c.getContractMonths() + " міс.";
        } else if (emp instanceof FullTimeEmployee) {
            FullTimeEmployee f = (FullTimeEmployee) emp;
            return "Річна премія: " + f.getAnnualBonus() + " грн";
        } else if (emp instanceof InternEmployee) {
            InternEmployee i = (InternEmployee) emp;
            return "Ментор: " + i.getMentorName();
        } else if (emp instanceof ExecutiveEmployee) {
            ExecutiveEmployee ex = (ExecutiveEmployee) emp;
            return "Акцій/опціонів: " + ex.getStockOptionsCount() + " шт.";
        }
        return null;
    }
}