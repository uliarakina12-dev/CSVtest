package org.example;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class XmlToJsonParserTest {

    @TempDir
    static Path tempDir;

    private static File xmlFile;
    private static File csvFile;

    @BeforeAll
    static void setUp() throws IOException {
        // Создаем временные файлы для тестов
        xmlFile = tempDir.resolve("data.xml").toFile();
        csvFile = tempDir.resolve("data.csv").toFile();

        // Записываем тестовый XML
        String xmlContent = """
            <?xml version="1.0" encoding="UTF-8"?>
            <employees>
                <employee>
                    <идентификатор>1</идентификатор>
                    <имя>John</имя>
                    <фамилия>Doe</фамилия>
                    <страна>USA</страна>
                    <возраст>30</возраст>
                </employee>
                <employee>
                    <идентификатор>2</идентификатор>
                    <имя>Jane</имя>
                    <фамилия>Smith</фамилия>
                    <страна>UK</страна>
                    <возраст>25</возраст>
                </employee>
            </employees>
            """;
        Files.writeString(xmlFile.toPath(), xmlContent);

        // Записываем тестовый CSV
        String csvContent = """
            id,firstName,lastName,country,age
            1,John,Doe,USA,30
            2,Jane,Smith,UK,25
            """;
        Files.writeString(csvFile.toPath(), csvContent);
    }

    @Test
    void testParseXML_validFile_success() {
        // Дано
        String filePath = xmlFile.getAbsolutePath();

        // Когда
        List<Employee> employees = XmlToJsonParser.parseXML(filePath);

        // Тогда
        assertNotNull(employees, "Список сотрудников не должен быть null");
        assertEquals(2, employees.size(), "Должно быть 2 сотрудника");

        Employee first = employees.get(0);
        assertEquals(1, first.id, "ID первого сотрудника должен быть 1");
        assertEquals("John", first.firstName, "Имя первого сотрудника должно быть John");
        assertEquals("Doe", first.lastName, "Фамилия первого сотрудника должна быть Doe");
        assertEquals("USA", first.country, "Страна первого сотрудника должна быть USA");
        assertEquals(30, first.age, "Возраст первого сотрудника должен быть 30");

        Employee second = employees.get(1);
        assertEquals(2, second.id, "ID второго сотрудника должен быть 2");
        assertEquals("Jane", second.firstName, "Имя второго сотрудника должно быть Jane");
    }

    @Test
    void testParseCSV_validFile_success() {
        // Дано
        String[] columnMapping = {"id", "firstName", "lastName", "country", "age"};
        String fileName = csvFile.getAbsolutePath();

        // Когда
        List<Employee> employees = Main.parseCSV(columnMapping, fileName);

        // Тогда
        assertNotNull(employees, "Список сотрудников не должен быть null");
        assertEquals(2, employees.size(), "Должно быть 2 сотрудника");

        Employee first = employees.get(0);
        assertEquals(1, first.id, "ID первого сотрудника должен быть 1");
        assertEquals("John", first.firstName, "Имя первого сотрудника должно быть John");
        assertEquals("Doe", first.lastName, "Фамилия первого сотрудника должна быть Doe");
        assertEquals("USA", first.country, "Страна первого сотрудника должна быть USA");
        assertEquals(30, first.age, "Возраст первого сотрудника должен быть 30");

        Employee second = employees.get(1);
        assertEquals(2, second.id, "ID второго сотрудника должен быть 2");
        assertEquals("Jane", second.firstName, "Имя второго сотрудника должно быть Jane");
    }

    @Test
    void testListToJson_validList_success() {
        // Дано
        List<Employee> employees = Arrays.asList(
                new Employee(1, "John", "Doe", "USA", 30),
                new Employee(2, "Jane", "Smith", "UK", 25)
        );

        // Когда
        String json = Main.listToJson(employees);

        // Тогда
        assertNotNull(json, "JSON не должен быть null");
        assertFalse(json.isEmpty(), "JSON не должен быть пустым");
        assertTrue(json.contains("\"id\": 1"), "JSON должен содержать id=1");
        assertTrue(json.contains("\"firstName\": \"John\""), "JSON должен содержать firstName=John");
        assertTrue(json.contains("\"lastName\": \"Doe\""), "JSON должен содержать lastName=Doe");
        assertTrue(json.contains("\"country\": \"USA\""), "JSON должен содержать country=USA");
        assertTrue(json.contains("\"age\": 30"), "JSON должен содержать age=30");
        assertTrue(json.contains("\"id\": 2"), "JSON должен содержать id=2");
        assertTrue(json.contains("\"firstName\": \"Jane\""), "JSON должен содержать firstName=Jane");
    }
}
