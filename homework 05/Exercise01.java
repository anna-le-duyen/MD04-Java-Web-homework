package exercise01;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders") // Tránh trùng từ khóa ORDER trong SQL
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_code", nullable = false, unique = true, length = 50)
    private String orderCode;

    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    @Column(name = "total_price", nullable = false)
    private Double totalPrice;

    @Column(name = "status", nullable = false, length = 30)
    private String status; // PENDING, SHIPPING, DELIVERED, CANCELLED

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Order() {
    }

    public Order(String orderCode, String customerName, Double totalPrice, String status, LocalDateTime createdAt) {
        this.orderCode = orderCode;
        this.customerName = customerName;
        this.totalPrice = totalPrice;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

import exercise01.Order;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Configuration
public class OrderQueryExercise {

    // ==================== 1. REPOSITORY ====================
    @Repository("exerciseOrderRepository")
    public interface OrderRepository extends JpaRepository<Order, Long> {
        // Lấy danh sách đơn hàng theo trạng thái
        List<Order> findByStatus(String status);

        // Lấy danh sách đơn hàng theo tên khách hàng (tìm kiếm chứa từ khóa)
        List<Order> findByCustomerNameContaining(String name);
    }

    // ==================== 2. SERVICE ====================
    @Service("exerciseOrderService")
    public static class OrderService {
        private final OrderRepository orderRepository;

        public OrderService(OrderRepository orderRepository) {
            this.orderRepository = orderRepository;
        }

        public List<Order> getOrdersByStatus(String status) {
            return orderRepository.findByStatus(status);
        }

        public List<Order> getOrdersByCustomerName(String name) {
            return orderRepository.findByCustomerNameContaining(name);
        }
    }

    // ==================== 3. CONTROLLER ====================
    @RestController("exerciseOrderController")
    @RequestMapping("/api/v1/orders")
    public static class OrderController {
        private final OrderService orderService;

        public OrderController(OrderService orderService) {
            this.orderService = orderService;
        }

        // Endpoint 1: GET /api/v1/orders/searchStatus?status=PENDING
        @GetMapping("/searchStatus")
        public ResponseEntity<List<Order>> searchByStatus(@RequestParam("status") String status) {
            return ResponseEntity.ok(orderService.getOrdersByStatus(status));
        }

        // Endpoint 2: GET /api/v1/orders/searchByCustomer?customerName=Nguyen
        @GetMapping("/searchByCustomer")
        public ResponseEntity<List<Order>> searchByCustomer(@RequestParam("customerName") String customerName) {
            return ResponseEntity.ok(orderService.getOrdersByCustomerName(customerName));
        }
    }

    // ==================== 4. KHỞI TẠO 20 ĐƠN HÀNG MẪU VÀO DATABASE ====================
    @Bean("seedOrderDataRunner")
    public CommandLineRunner seedOrders(OrderRepository orderRepository) {
        return args -> {
            // Chỉ thêm dữ liệu mẫu nếu bảng orders đang trống (tránh bị trùng khi restart app)
            if (orderRepository.count() == 0) {
                LocalDateTime now = LocalDateTime.now();
                List<Order> sampleOrders = Arrays.asList(
                        new Order("ORD-001", "Nguyễn Văn An", 1500000.0, "PENDING", now.minusDays(10)),
                        new Order("ORD-002", "Trần Thị Bình", 2300000.0, "SHIPPING", now.minusDays(9)),
                        new Order("ORD-003", "Lê Văn Cường", 850000.0, "DELIVERED", now.minusDays(9)),
                        new Order("ORD-004", "Phạm Thị Dung", 4200000.0, "CANCELLED", now.minusDays(8)),
                        new Order("ORD-005", "Hoàng Văn Em", 1200000.0, "PENDING", now.minusDays(8)),
                        new Order("ORD-006", "Nguyễn Thị Hoa", 3100000.0, "DELIVERED", now.minusDays(7)),
                        new Order("ORD-007", "Vũ Minh Quân", 950000.0, "SHIPPING", now.minusDays(7)),
                        new Order("ORD-008", "Đặng Thu Thảo", 5600000.0, "DELIVERED", now.minusDays(6)),
                        new Order("ORD-009", "Bùi Quang Huy", 780000.0, "PENDING", now.minusDays(6)),
                        new Order("ORD-010", "Đỗ Ngọc Lan", 2150000.0, "CANCELLED", now.minusDays(5)),
                        new Order("ORD-011", "Nguyễn Hoàng Nam", 3400000.0, "SHIPPING", now.minusDays(5)),
                        new Order("ORD-012", "Trần Minh Tuấn", 1890000.0, "DELIVERED", now.minusDays(4)),
                        new Order("ORD-013", "Lê Thị Mai", 620000.0, "PENDING", now.minusDays(4)),
                        new Order("ORD-014", "Phạm Quốc Bảo", 4900000.0, "SHIPPING", now.minusDays(3)),
                        new Order("ORD-015", "Nguyễn Văn An", 2750000.0, "DELIVERED", now.minusDays(3)),
                        new Order("ORD-016", "Võ Thị Kiều", 1100000.0, "CANCELLED", now.minusDays(2)),
                        new Order("ORD-017", "Trịnh Văn Đức", 3850000.0, "PENDING", now.minusDays(2)),
                        new Order("ORD-018", "Lý Thanh Trúc", 1450000.0, "SHIPPING", now.minusDays(1)),
                        new Order("ORD-019", "Nguyễn Thùy Linh", 2950000.0, "DELIVERED", now.minusHours(12)),
                        new Order("ORD-020", "Phan Anh Dũng", 1680000.0, "PENDING", now.minusHours(3))
                );
                orderRepository.saveAll(sampleOrders);
                System.out.println("====== ĐÃ NẠP THÀNH CÔNG 20 ĐƠN HÀNG MẪU VÀO DATABASE ======");
            }
        };
    }
}