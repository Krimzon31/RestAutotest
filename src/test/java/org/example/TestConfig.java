package org.example;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.sql.*;


public class TestConfig {

    protected static WebDriver driver; // поле класса
    private static String baseAddress = "http://localhost:8080/food";
    protected static Connection connection;
    protected static Statement statement;

    @BeforeClass
    public static void setUp() {

        try {
            System.setProperty("webdriver.chrome.driver",
                    "\\src\\test\\resources\\chromedriver.exe");

            driver = new ChromeDriver(); // присваиваем полю класса
            driver.get(baseAddress);


            connection = DriverManager.getConnection(
                    "jdbc:h2:tcp://localhost:9092/mem:testdb",
                    "user",
                    "pass");

            statement = connection.createStatement();

            System.out.println("Подключение к базе установлено");
        } catch (SQLException sqlExc) {
            System.err.println("Не удалось установить подключение к базе данных: " + sqlExc.getMessage());
        } catch (Exception e) {
            System.err.println("Ошибка при инициализации теста: " + e.getMessage());
        }


    }

    @AfterClass
    public static void tearDown() {
        if (driver != null) {
            driver.quit();
        }


        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("Подключение к базе закрыто");
                }
            } catch (SQLException sqlExc) {
                System.err.println("Ошибка при закрытии подключения к базе: " + sqlExc.getMessage());
            }
        }
    }
}
