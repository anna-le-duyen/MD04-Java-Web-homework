package boot.homework10_02;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ResponseEntity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

public class SecurityFilterChainExercise {

    // ==================== 1. SECURITY CONFIG ====================
    @Configuration
    @EnableWebSecurity
    public static class SecurityConfig {

        // Tạo Bean PasswordEncoder sử dụng thuật toán mã hóa BCrypt
        @Bean
        public PasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder();
        }

        // Tạo Bean SecurityFilterChain phân quyền Public vs Private
        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
            http
                    // 1. Tắt CSRF vì xây dựng REST API (Stateless)
                    .csrf(AbstractHttpConfigurer::disable)

                    // 2. Cấu hình phân quyền đường dẫn
                    .authorizeHttpRequests(auth -> auth
                            // Cho phép truy cập tự do không cần đăng nhập vào /api/v1/auth/**
                            .requestMatchers("/api/v1/auth/**").permitAll()
                            // Tất cả các request còn lại đều bắt buộc phải xác thực
                            .anyRequest().authenticated()
                    );

            return http.build();
        }
    }

    // ==================== 2. PUBLIC CONTROLLER (TEST) ====================
    @RestController("authTestController")
    public static class AuthController {

        // Endpoint Public: GET /api/v1/auth/test -> Trả về 200 OK
        @GetMapping("/api/v1/auth/test")
        public ResponseEntity<String> testPublicEndpoint() {
            return ResponseEntity.ok("Truy cập API Public (/api/v1/auth/test) thành công!");
        }
    }

    // ==================== 3. PRIVATE CONTROLLER (EMPLOYEES) ====================
    @RestController("privateEmployeeController")
    public static class EmployeeController {

        // Endpoint Private: GET /api/v1/employees -> Lỗi 403 Forbidden nếu chưa đăng nhập
        @GetMapping("/api/v1/employees")
        public ResponseEntity<List<String>> getEmployees() {
            List<String> employees = Arrays.asList(
                    "Nguyễn Văn An - 20.000.000 VNĐ",
                    "Trần Thị Bình - 18.000.000 VNĐ",
                    "Lê Văn Cường - 25.000.000 VNĐ"
            );
            return ResponseEntity.ok(employees);
        }
    }
}