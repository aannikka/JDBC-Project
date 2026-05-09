package app.entities;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class Employee {
    private int id;
    private String name;
    private LocalDate birthDate;
    private String position;
    private double salary;

    public Employee(String name, LocalDate birthDate, String position, double salary) {
        this.name = name;
        this.birthDate = birthDate;
        this.position = position;
        this.salary = salary;
    }
}
