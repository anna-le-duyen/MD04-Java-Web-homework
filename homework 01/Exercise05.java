package exercise05;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

public class ProductCrudExercise {

    // ==================== 1. MODEL ====================
    public static class Product {
        private Long id;
        private String name;
        private Double price;
        private Integer stockQuantity;

        public Product() {
        }

        public Product(Long id, String name, Double price, Integer stockQuantity) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.stockQuantity = stockQuantity;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Double getPrice() {
            return price;
        }

        public void setPrice(Double price) {
            this.price = price;
        }

        public Integer getStockQuantity() {
            return stockQuantity;
        }

        public void setStockQuantity(Integer stockQuantity) {
            this.stockQuantity = stockQuantity;
        }
    }

    // ==================== 2. SERVICE ====================
    @Service("crudProductService") // Đặt tên Bean riêng để không trùng với các bài tập khác
    public static class ProductService {
        private final List<Product> products = new ArrayList<>();
        private Long currentId = 1L;

        public ProductService() {
            products.add(new Product(currentId++, "Laptop Dell XPS 13", 25000000.0, 10));
            products.add(new Product(currentId++, "Chuột không dây Logitech", 550000.0, 50));
        }

        public List<Product> getAllProducts() {
            return products;
        }

        public Product addProduct(Product product) {
            product.setId(currentId++);
            products.add(product);
            return product;
        }

        public Product updateProduct(Long id, Product updatedProduct) {
            for (Product p : products) {
                if (p.getId().equals(id)) {
                    p.setName(updatedProduct.getName());
                    p.setPrice(updatedProduct.getPrice());
                    p.setStockQuantity(updatedProduct.getStockQuantity());
                    return p;
                }
            }
            return null;
        }

        public boolean deleteProduct(Long id) {
            return products.removeIf(p -> p.getId().equals(id));
        }
    }

    // ==================== 3. CONTROLLER ====================
    @RestController("crudProductController") // Đặt tên Bean riêng tránh xung đột
    @RequestMapping("/api/products")
    public static class ProductController {

        private final ProductService productService;

        public ProductController(ProductService productService) {
            this.productService = productService;
        }

        // Xem danh sách: GET /api/products
        @GetMapping
        public ResponseEntity<List<Product>> getAllProducts() {
            return ResponseEntity.ok(productService.getAllProducts());
        }

        // Thêm mới: POST /api/products
        @PostMapping
        public ResponseEntity<Product> createProduct(@RequestBody Product product) {
            Product created = productService.addProduct(product);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        }

        // Cập nhật: PUT /api/products/{id}
        @PutMapping("/{id}")
        public ResponseEntity<?> updateProduct(@PathVariable Long id, @RequestBody Product product) {
            Product updated = productService.updateProduct(id, product);
            if (updated == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Không tìm thấy sản phẩm có ID = " + id);
            }
            return ResponseEntity.ok(updated);
        }

        // Xóa: DELETE /api/products/{id}
        @DeleteMapping("/{id}")
        public ResponseEntity<String> deleteProduct(@PathVariable Long id) {
            boolean isDeleted = productService.deleteProduct(id);
            if (!isDeleted) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Không tìm thấy sản phẩm có ID = " + id);
            }
            return ResponseEntity.ok("Đã xóa thành công sản phẩm có ID = " + id);
        }
    }
}