package exercise06;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

public class EmployeeResponseEntityExercise {

    // ==================== 1. CUSTOM EXCEPTION ====================
    public static class EmployeeNotFoundException extends RuntimeException {
        public EmployeeNotFoundException(String message) {
            super(message);
        }
    }

    // ==================== 2. MODEL ====================
    public static class Employee {
        private Long id;
        private String fullName;
        private String department;
        private Double salary;

        public Employee() {
        }

        public Employee(Long id, String fullName, String department, Double salary) {
            this.id = id;
            this.fullName = fullName;
            this.department = department;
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

        public String getDepartment() {
            return department;
        }

        public void setDepartment(String department) {
            this.department = department;
        }

        public Double getSalary() {
            return salary;
        }

        public void setSalary(Double salary) {
            this.salary = salary;
        }
    }

    // ==================== 3. SERVICE ====================
    @Service("statusEmployeeService") // Đặt tên Bean riêng tránh trùng lặp trong dự án
    public static class EmployeeService {
        private final List<Employee> employees = new ArrayList<>();
        private Long currentId = 1L;

        public EmployeeService() {
            employees.add(new Employee(currentId++, "Nguyễn Văn An", "IT", 20000000.0));
            employees.add(new Employee(currentId++, "Trần Thị Bình", "HR", 15000000.0));
        }

        // 1. Lấy danh sách tất cả nhân viên
        public List<Employee> getAllEmployees() {
            return employees;
        }

        // 2. Lấy chi tiết nhân viên theo ID (Ném lỗi nếu không tìm thấy)
        public Employee getEmployeeById(Long id) {
            return employees.stream()
                    .filter(emp -> emp.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new EmployeeNotFoundException("Không tìm thấy nhân viên có ID = " + id));
        }

        // 3. Thêm mới nhân viên
        public Employee createEmployee(Employee employee) {
            if (employee.getFullName() == null || employee.getFullName().trim().isEmpty()) {
                throw new IllegalArgumentException("Tên nhân viên không được để trống");
            }
            employee.setId(currentId++);
            employees.add(employee);
            return employee;
        }

        // 4. Cập nhật nhân viên theo ID
        public Employee updateEmployee(Long id, Employee updatedData) {
            Employee existing = getEmployeeById(id); // Tự động ném EmployeeNotFoundException nếu không có ID
            existing.setFullName(updatedData.getFullName());
            existing.setDepartment(updatedData.getDepartment());
            existing.setSalary(updatedData.getSalary());
            return existing;
        }

        // 5. Xóa nhân viên theo ID
        public void deleteEmployee(Long id) {
            Employee existing = getEmployeeById(id); // Tự động ném EmployeeNotFoundException nếu không có ID
            employees.remove(existing);
        }
    }

    // ==================== 4. CONTROLLER ====================
    @RestController("statusEmployeeController") // Đặt tên Bean riêng tránh xung đột
    @RequestMapping("/api/employees")
    public static class EmployeeController {

        private final EmployeeService employeeService;

        public EmployeeController(EmployeeService employeeService) {
            this.employeeService = employeeService;
        }

        // GET /api/employees -> Trả về 200 OK
        @GetMapping
        public ResponseEntity<List<Employee>> getAllEmployees() {
            List<Employee> list = employeeService.getAllEmployees();
            return ResponseEntity.ok(list); // 200 OK
        }

        // GET /api/employees/{id} -> 200 OK hoặc 404 Not Found
        @GetMapping("/{id}")
        public ResponseEntity<?> getEmployeeById(@PathVariable Long id) {
            try {
                Employee employee = employeeService.getEmployeeById(id);
                return ResponseEntity.ok(employee); // 200 OK
            } catch (EmployeeNotFoundException ex) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage()); // 404 Not Found
            } catch (Exception ex) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Lỗi hệ thống: " + ex.getMessage()); // 500 Internal Server Error
            }
        }

        // POST /api/employees -> Trả về 201 Created (hoặc 400 / 500 nếu lỗi)
        @PostMapping
        public ResponseEntity<?> createEmployee(@RequestBody Employee employee) {
            try {
                Employee created = employeeService.createEmployee(employee);
                return ResponseEntity.status(HttpStatus.CREATED).body(created); // 201 Created
            } catch (IllegalArgumentException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage()); // 400 Bad Request
            } catch (Exception ex) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Lỗi khi tạo nhân viên: " + ex.getMessage()); // 500 Internal Server Error
            }
        }

        // PUT /api/employees/{id} -> 200 OK hoặc 404 Not Found
        @PutMapping("/{id}")
        public ResponseEntity<?> updateEmployee(@PathVariable Long id, @RequestBody Employee employee) {
            try {
                Employee updated = employeeService.updateEmployee(id, employee);
                return ResponseEntity.ok(updated); // 200 OK
            } catch (EmployeeNotFoundException ex) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage()); // 404 Not Found
            } catch (Exception ex) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Lỗi khi cập nhật nhân viên: " + ex.getMessage()); // 500 Internal Server Error
            }
        }

        // DELETE /api/employees/{id} -> 204 No Content hoặc 404 Not Found
        @DeleteMapping("/{id}")
        public ResponseEntity<?> deleteEmployee(@PathVariable Long id) {
            try {
                employeeService.deleteEmployee(id);
                return ResponseEntity.noContent().build(); // 204 No Content
            } catch (EmployeeNotFoundException ex) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage()); // 404 Not Found
            } catch (Exception ex) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Lỗi khi xóa nhân viên: " + ex.getMessage()); // 500 Internal Server Error
            }
        }
    }
}