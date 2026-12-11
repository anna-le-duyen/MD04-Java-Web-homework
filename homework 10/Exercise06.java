package boot.homework10_06;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

public class JsonLoginExercise {

    // ==================== 1. DTO (LoginRequest) ====================
    public static class LoginRequest {
        private String username;
        private String password;

        public LoginRequest() {
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    // ==================== 2. SECURITY CONFIG ====================
    @Configuration
    @EnableWebSecurity
    public static class SecurityConfig {

        @Bean
        public PasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder();
        }

        // Cấu hình Bean AuthenticationManager theo yêu cầu đề bài
        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
            return authConfig.getAuthenticationManager();
        }

        // Tạo sẵn 1 user mẫu trong bộ nhớ đã mã hóa mật khẩu bằng BCrypt để test đăng nhập
        @Bean
        public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
            UserDetails admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("123456")) // Mật khẩu đã mã hóa BCrypt
                    .roles("ADMIN")
                    .build();
            return new InMemoryUserDetailsManager(admin);
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
            http
                    .csrf(AbstractHttpConfigurer::disable)
                    .authorizeHttpRequests(auth -> auth
                            .requestMatchers("/api/v1/auth/**").permitAll()
                            .anyRequest().authenticated()
                    );
            return http.build();
        }
    }

    // ==================== 3. AUTH CONTROLLER ====================
    @RestController("jsonLoginController")
    @RequestMapping("/api/v1/auth")
    public static class AuthController {

        private final AuthenticationManager authenticationManager;
        private final UserDetailsService userDetailsService;
        private final PasswordEncoder passwordEncoder;

        public AuthController(AuthenticationManager authenticationManager,
                              UserDetailsService userDetailsService,
                              PasswordEncoder passwordEncoder) {
            this.authenticationManager = authenticationManager;
            this.userDetailsService = userDetailsService;
            this.passwordEncoder = passwordEncoder;
        }

        // POST /api/v1/auth/login
        @PostMapping("/login")
        public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest,
                                       HttpSession session,
                                       HttpServletRequest request) {
            try {
                // 1. Lấy thông tin user và dùng PasswordEncoder kiểm tra mật khẩu mã hóa
                UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getUsername());
                if (!passwordEncoder.matches(loginRequest.getPassword(), userDetails.getPassword())) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body("username or password incorrect"); // 400 Bad Request
                }

                // 2. Xác thực thông qua AuthenticationManager
                Authentication authentication = authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                loginRequest.getUsername(),
                                loginRequest.getPassword()
                        )
                );

                // 3. Lưu thông tin xác thực vào SecurityContext và HttpSession
                SecurityContext securityContext = SecurityContextHolder.getContext();
                securityContext.setAuthentication(authentication);
                session.setAttribute(
                        HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                        securityContext
                );

                // 4. Trả về 200 OK kèm thông tin user
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Đăng nhập thành công!");
                response.put("username", userDetails.getUsername());
                response.put("roles", userDetails.getAuthorities());
                response.put("sessionId", session.getId());

                return ResponseEntity.ok(response);

            } catch (BadCredentialsException | org.springframework.security.core.userdetails.UsernameNotFoundException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("username or password incorrect"); // 400 Bad Request
            } catch (Exception ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("username or password incorrect");
            }
        }
    }

    // ==================== 4. CONTROLLER TEST SAU KHI LOGIN ====================
    @RestController("securedEmployeeController")
    public static class EmployeeController {

        @GetMapping("/api/v1/employees")
        public ResponseEntity<String> getEmployees() {
            return ResponseEntity.ok("Chào mừng! Bạn đã đăng nhập thành công nên xem được danh sách nhân viên.");
        }
    }
}