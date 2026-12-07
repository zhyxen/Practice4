import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

/**
 * JavaFX GUI застосунок для перегляду колекції працівників та пошуку за UUID (ЛР №16).
 */
public class MainApp extends Application {
    private static final String FILE_NAME = "input.txt";
    private Company company;
    private ObservableList<String> shortItems;

    @Override
    public void start(Stage primaryStage) {
        company = FileManager.loadCompanyFromFile(FILE_NAME);
        shortItems = FXCollections.observableArrayList();

        // ===== 1. БЛОК ДОДАВАННЯ ПРАЦІВНИКА =====
        Label addTitle = new Label("1. Додати нового працівника");
        addTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll(
                "ContractEmployee (Контрактний)",
                "FullTimeEmployee (Штатний)",
                "InternEmployee (Стажер)",
                "ExecutiveEmployee (Керівник)"
        );
        typeBox.getSelectionModel().selectFirst();

        TextField nameField = new TextField();
        nameField.setPromptText("ПІБ працівника");

        TextField positionField = new TextField();
        positionField.setPromptText("Посада");

        TextField salaryField = new TextField();
        salaryField.setPromptText("Зарплата (грн)");

        TextField expField = new TextField();
        expField.setPromptText("Стаж (років)");

        ComboBox<Department> deptBox = new ComboBox<>();
        deptBox.getItems().addAll(Department.values());
        deptBox.getSelectionModel().selectFirst();

        Label extraLabel = new Label("Тривалість контракту (міс.):");
        TextField extraField = new TextField();
        extraField.setPromptText("Наприклад: 12");

        typeBox.setOnAction(e -> {
            int idx = typeBox.getSelectionModel().getSelectedIndex();
            if (idx == 0) {
                extraLabel.setText("Тривалість контракту (міс.):");
                extraField.setPromptText("Наприклад: 12");
            } else if (idx == 1) {
                extraLabel.setText("Річна премія (грн):");
                extraField.setPromptText("Наприклад: 10000");
            } else if (idx == 2) {
                extraLabel.setText("ПІБ ментора:");
                extraField.setPromptText("Наприклад: Олена Коваль");
            } else {
                extraLabel.setText("Кількість опціонів (шт.):");
                extraField.setPromptText("Наприклад: 250");
            }
        });

        Button addButton = new Button("Додати");
        addButton.setStyle("-fx-font-weight: bold;");
        Label addStatusLabel = new Label();

        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(8);
        formGrid.add(new Label("Тип працівника:"), 0, 0);
        formGrid.add(typeBox, 1, 0);
        formGrid.add(new Label("ПІБ:"), 0, 1);
        formGrid.add(nameField, 1, 1);
        formGrid.add(new Label("Посада:"), 0, 2);
        formGrid.add(positionField, 1, 2);
        formGrid.add(new Label("Зарплата (грн):"), 0, 3);
        formGrid.add(salaryField, 1, 3);
        formGrid.add(new Label("Стаж (років):"), 0, 4);
        formGrid.add(expField, 1, 4);
        formGrid.add(new Label("Відділ:"), 0, 5);
        formGrid.add(deptBox, 1, 5);
        formGrid.add(extraLabel, 0, 6);
        formGrid.add(extraField, 1, 6);
        formGrid.add(addButton, 1, 7);

        // ===== 2. БЛОК КОРОТКОГО СПИСКУ КОЛЕКЦІЇ =====
        Label listTitle = new Label("2. Колекція працівників (короткий вивід: ПІБ, посада + UUID)");
        listTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        ListView<String> employeeListView = new ListView<>(shortItems);
        employeeListView.setPrefHeight(200);
        refreshShortList();

        // ===== 3. БЛОК ПОШУКУ ЗА UUID =====
        Label searchTitle = new Label("3. Пошук об'єкта за UUID");
        searchTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        TextField uuidSearchField = new TextField();
        uuidSearchField.setPromptText("Введіть або вставте UUID (xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx)");
        HBox.setHgrow(uuidSearchField, Priority.ALWAYS);

        Button searchButton = new Button("Знайти");
        searchButton.setStyle("-fx-font-weight: bold;");

        HBox searchBar = new HBox(10, uuidSearchField, searchButton);

        TextArea resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setWrapText(true);
        resultArea.setPrefHeight(110);
        resultArea.setPromptText("Тут відобразиться повна інформація про знайденого працівника...");

        // Підстановка UUID при кліку на рядок у списку
        employeeListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                int marker = newVal.indexOf("UUID: ");
                if (marker >= 0) {
                    uuidSearchField.setText(newVal.substring(marker + 6).trim());
                }
            }
        });

        // Обробка кнопки "Додати"
        addButton.setOnAction(e -> {
            try {
                String name = nameField.getText().trim();
                String pos = positionField.getText().trim();
                double salary = Double.parseDouble(salaryField.getText().trim().replace(',', '.'));
                int exp = Integer.parseInt(expField.getText().trim());
                Department dept = deptBox.getValue();
                String extra = extraField.getText().trim();

                int typeIdx = typeBox.getSelectionModel().getSelectedIndex();
                Employee created;
                if (typeIdx == 0) {
                    int months = Integer.parseInt(extra);
                    created = new ContractEmployee(name, pos, salary, exp, dept, months);
                } else if (typeIdx == 1) {
                    double bonus = Double.parseDouble(extra.replace(',', '.'));
                    created = new FullTimeEmployee(name, pos, salary, exp, dept, bonus);
                } else if (typeIdx == 2) {
                    created = new InternEmployee(name, pos, salary, exp, dept, extra);
                } else {
                    int options = Integer.parseInt(extra);
                    created = new ExecutiveEmployee(name, pos, salary, exp, dept, options);
                }

                company.addNewEmployee(created, 1);
                FileManager.saveCompanyToFile(company, FILE_NAME);
                refreshShortList();

                uuidSearchField.setText(created.getUuid().toString());
                addStatusLabel.setStyle("-fx-text-fill: green;");
                addStatusLabel.setText("Успішно додано! Присвоєно UUID: " + created.getUuid());

                nameField.clear();
                positionField.clear();
                salaryField.clear();
                expField.clear();
                extraField.clear();
            } catch (NumberFormatException ex) {
                addStatusLabel.setStyle("-fx-text-fill: red;");
                addStatusLabel.setText("Помилка формату числових полів (перевірте зарплату, стаж та параметр).");
            } catch (InvalidEmployeeDataException ex) {
                addStatusLabel.setStyle("-fx-text-fill: red;");
                addStatusLabel.setText("Помилка валідації: " + ex.getMessage());
            } catch (Exception ex) {
                addStatusLabel.setStyle("-fx-text-fill: red;");
                addStatusLabel.setText("Помилка додавання: " + ex.getMessage());
            }
        });

        // Обробка кнопки "Знайти"
        searchButton.setOnAction(e -> {
            String query = uuidSearchField.getText().trim();
            if (query.isEmpty()) {
                resultArea.setStyle("-fx-text-fill: red;");
                resultArea.setText("Помилка: поле введення UUID порожнє.");
                return;
            }
            try {
                Employee found = company.findByUuid(query);
                if (found != null) {
                    int qty = company.getQuantityForEmployee(found);
                    resultArea.setStyle("-fx-text-fill: black;");
                    resultArea.setText("ЗНАЙДЕНО ОБ'ЄКТ:\n" + found.toString() + " | Кількість: " + qty + " шт.");
                } else {
                    resultArea.setStyle("-fx-text-fill: #b35900;");
                    resultArea.setText("Об'єкт із UUID «" + query + "» не знайдено у колекції.");
                }
            } catch (IllegalArgumentException ex) {
                resultArea.setStyle("-fx-text-fill: red;");
                resultArea.setText("Помилка: некоректний формат UUID («" + query + "»).\nОчікується формат xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx.");
            }
        });

        VBox root = new VBox(12,
                addTitle, formGrid, addStatusLabel,
                new Separator(),
                listTitle, employeeListView,
                new Separator(),
                searchTitle, searchBar, resultArea
        );
        root.setPadding(new Insets(16));

        Scene scene = new Scene(root, 760, 740);
        primaryStage.setTitle("Practice4 — JavaFX GUI: Пошук працівників за UUID (" + company.getName() + ")");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void refreshShortList() {
        shortItems.clear();
        List<Employee> employees = company.getEmployees();
        for (int i = 0; i < employees.size(); i++) {
            shortItems.add((i + 1) + ". " + employees.get(i).toShortString());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}