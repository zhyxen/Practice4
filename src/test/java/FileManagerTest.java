import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class FileManagerTest {

    @Test
    void shouldSaveAndLoadCompanyFromFile() {
        String testFileName = "test_company_io.txt";
        Company company = new Company("TechSolutions Ukraine", "Суми");
        Employee emp = new ContractEmployee("Іван Петренко", "Розробник", 35000, 3, Department.IT, 12);
        company.addNewEmployee(emp, 1);

        FileManager.saveCompanyToFile(company, testFileName);
        Company loaded = FileManager.loadCompanyFromFile(testFileName);

        assertNotNull(loaded);
        assertEquals(1, loaded.getEmployees().size());
        assertEquals("Іван Петренко", loaded.getEmployees().get(0).getName());

        File tempFile = new File(testFileName);
        if (tempFile.exists()) {
            tempFile.delete();
        }
    }
}