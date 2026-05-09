package app.DAO;

import app.config.DatabaseConnector;
import app.entities.Employee;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {
    private final DatabaseConnector databaseConnector;

    public EmployeeDAO(DatabaseConnector databaseConnector) {
        this.databaseConnector = databaseConnector;
    }

    private final String SAVE_SQL = """
    INSERT INTO employees (name, birth_date, position, salary)
    VALUES (?, ?, ?, ?)
    """;

    private final String UPDATE_SQL = """
    UPDATE employees
    SET name = ?, birth_date = ?, position = ?, salary = ?
    WHERE id = ?
    """;

    private final String DELETE_SQL = """
    DELETE FROM employees
    WHERE id = ?
    """;

    private final String FIND_ALL_SQL = """
    SELECT * FROM employees
    """;


    public void save(Employee employee) {
        try(PreparedStatement statement = databaseConnector.getConnection().prepareStatement(SAVE_SQL, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, employee.getName());
            statement.setDate(2, Date.valueOf(employee.getBirthDate()));
            statement.setString(3, employee.getPosition());
            statement.setDouble(4, employee.getSalary());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating employee failed");
            }

            try(ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    employee.setId(generatedKeys.getInt(1));
                }
            }
        } catch(SQLException e) {
            throw new RuntimeException("Error saving employee: " + e.getMessage(), e);
        }
    }

    public boolean update(Employee employee) {
        try(PreparedStatement statement = databaseConnector.getConnection().prepareStatement(UPDATE_SQL)) {
        statement.setString(1, employee.getName());
        statement.setDate(2, Date.valueOf(employee.getBirthDate()));
        statement.setString(3, employee.getPosition());
        statement.setDouble(4, employee.getSalary());
        statement.setInt(5, employee.getId());
        int rows = statement.executeUpdate();
        return rows > 0;
    } catch(SQLException e) {
        throw new RuntimeException("Error updating employee with ID=: " + employee.getId() + ": " + e.getMessage(), e);}
    }


    public boolean deleteById(int id) {
        try(PreparedStatement statement = databaseConnector.getConnection().prepareStatement(DELETE_SQL)) {
            statement.setInt(1, id);
            int rows = statement.executeUpdate();
            return rows>0;
        } catch(SQLException e) {
            throw new RuntimeException("Error for deleting employee with ID =" + id + ": " + e.getMessage(), e);}

    }


    public List<Employee> findAll() {
        List<Employee> employees = new ArrayList<>();
        try(PreparedStatement statement = databaseConnector.getConnection().prepareStatement(FIND_ALL_SQL)) {
            ResultSet resultSet = statement.executeQuery();
            while(resultSet.next()) {
                int id = resultSet.getInt("id");
                String name = resultSet.getString("name");
                LocalDate birthDate = resultSet.getDate("birth_date").toLocalDate();
                String position = resultSet.getString("position");
                double salary = resultSet.getDouble("salary");
                employees.add(new Employee(id, name, birthDate, position, salary));
            } return employees;
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}
