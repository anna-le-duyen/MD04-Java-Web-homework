xml version="1.0" encoding="UTF-8"?>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

        package boot.homework10;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

public class HelloSpringSecurityExercise {

    // ==================== 1. MODEL (Employee) ====================
    public static class Employee {
        private Long id;
        private String fullName;
        private Double salary;

        public Employee() {
        }

        public Employee(Long id, String fullName, Double salary) {
            this.id = id;
            this.fullName = fullName;
            this.salary = salary;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        public Double getSalary() {
            return salary;
        }

        public void setSalary(Double salary) {
            this.salary = salary;
        }
    }

    // ==================== 2. CONTROLLER (EmployeeController) ====================
    @RestController("securityEmployeeController")
    @RequestMapping("/api/v1/employees")
    public static class EmployeeController {

        // GET /api/v1/employees: Trả về danh sách 3 nhân viên fix cứng
        @GetMapping
        public ResponseEntity<List<Employee>> getAllEmployees() {
            List<Employee> employees = Arrays.asList(
                    new Employee(1L, "Nguyễn Văn An", 20000000.0),
                    new Employee(2L, "Trần Thị Bình", 18000000.0),
                    new Employee(3L, "Lê Văn Cường", 25000000.0)
            );
            return ResponseEntity.ok(employees);
        }
    }
}