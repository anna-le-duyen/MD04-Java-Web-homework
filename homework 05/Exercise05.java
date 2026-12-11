package exercise05;

public class OrderSummary {
    private String orderCode;
    private String customerName;
    private Double totalPrice;

    public OrderSummary() {
    }

    // Bắt buộc: Constructor đầy đủ 3 tham số cho JPQL Constructor Expression
    public OrderSummary(String orderCode, String customerName, Double totalPrice) {
        this.orderCode = orderCode;
        this.customerName = customerName;
        this.totalPrice = totalPrice;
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
}

package exercise05;

import exercise05.Order;
import exercise05.OrderSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

public class OrderProjectionPaginationExercise {

    // ==================== 1. WRAPPER DTO (PaginationResponse) ====================
    public static class PaginationResponse {
        private List<OrderSummary> data;
        private int totalPage;
        private long totalElement;
        private int currentPage;

        public PaginationResponse() {
        }

        public PaginationResponse(List<OrderSummary> data, int totalPage, long totalElement, int currentPage) {
            this.data = data;
            this.totalPage = totalPage;
            this.totalElement = totalElement;
            this.currentPage = currentPage;
        }

        public List<OrderSummary> getData() {
            return data;
        }

        public void setData(List<OrderSummary> data) {
            this.data = data;
        }

        public int getTotalPage() {
            return totalPage;
        }

        public void setTotalPage(int totalPage) {
            this.totalPage = totalPage;
        }

        public long getTotalElement() {
            return totalElement;
        }

        public void setTotalElement(long totalElement) {
            this.totalElement = totalElement;
        }

        public int getCurrentPage() {
            return currentPage;
        }

        public void setCurrentPage(int currentPage) {
            this.currentPage = currentPage;
        }
    }

    // ==================== 2. REPOSITORY ====================
    @Repository("shipperOrderRepository")
    public interface OrderRepository extends JpaRepository<Order, Long> {

        // Class-based Projection: Chỉ SELECT đúng 3 cột cần thiết từ bảng orders
        // Lưu ý: Đổi lại đường dẫn package trước OrderSummary nếu package trên máy bạn khác
        @Query("select new com.example.demo.baitap_order.model.dto.OrderSummary(o.orderCode, o.customerName, o.totalPrice) from Order o")
        Page<OrderSummary> findAllAndPagination(Pageable pageable);
    }

    // ==================== 3. SERVICE ====================
    @Service("shipperOrderService")
    public static class OrderService {
        private final OrderRepository orderRepository;

        public OrderService(OrderRepository orderRepository) {
            this.orderRepository = orderRepository;
        }

        public PaginationResponse findAllAndPagination(Pageable pageable) {
            Page<OrderSummary> pageResult = orderRepository.findAllAndPagination(pageable);

            PaginationResponse response = new PaginationResponse();
            response.setData(pageResult.getContent());
            response.setTotalPage(pageResult.getTotalPages());
            response.setTotalElement(pageResult.getTotalElements());
            response.setCurrentPage(pageResult.getNumber());

            return response;
        }
    }

    // ==================== 4. CONTROLLER ====================
    @RestController("shipperOrderController")
    @RequestMapping("/api/v1/orders")
    public static class OrderController {
        private final OrderService orderService;

        public OrderController(OrderService orderService) {
            this.orderService = orderService;
        }

        // Endpoint: GET /api/v1/orders/findAllAndSearch?page=0&size=5
        @GetMapping("/findAllAndSearch")
        public ResponseEntity<PaginationResponse> findAllAndSearch(
                @RequestParam(name = "page", defaultValue = "0") int page,
                @RequestParam(name = "size", defaultValue = "5") int size) {
            Pageable pageable = PageRequest.of(page, size);
            return ResponseEntity.ok(orderService.findAllAndPagination(pageable));
        }
    }
}