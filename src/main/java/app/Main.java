package app;

import app.config.DatabaseConnector;
import app.DAO.EmployeeDAO;
import app.entities.Employee;

import java.time.LocalDate;

public class Main {

    public static void main(String[] args) {

        DatabaseConnector connector = new DatabaseConnector();
        connector.connect();
        EmployeeDAO dao = new EmployeeDAO(connector);

        Employee employee = new Employee("Anna", LocalDate.of(2006, 12, 11), "Developer", 2500);

        dao.save(employee);
        System.out.println("Created employee ID: " + employee.getId());

        employee.setSalary(3000);
        boolean updated = dao.update(employee);
        System.out.println("Updated: " + updated);

        System.out.println("All employees:");
        dao.findAll().forEach(System.out::println);

        boolean deleted = dao.deleteById(employee.getId());
        System.out.println("Deleted: " + deleted);

        connector.close();
    }
}