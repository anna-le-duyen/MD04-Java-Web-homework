# PHÂN TÍCH MÔ HÌNH CLIENT - SERVER CHO ỨNG DỤNG QUẢN LÝ SẢN PHẨM

** Xem danh sách sản phẩm (Read/Get All Products).

## 1. Sơ đồ luồng dữ liệu (Data Flow: Request - Response)

```text
[ CLIENT (Browser) ]                                   [ SERVER (Spring Boot) ]

         |                                                        |
         |--- (1) HTTP Request: GET http://localhost:8080/products --->|
         |                                                        |--- (2) Controller (@GetMapping)
         |                                                        |--- (3) Service (Xử lý nghiệp vụ)
         |                                                        |--- (4) Repository / List<Product> (RAM)
         |                                                        |
         |<-- (5) HTTP Response: Status 200 OK + JSON / HTML -----|
         |                                                        |
   (6) Render giao diện                                           |
```


## 2. Phân tích chi tiết các thành phần

### 1. Client (Trình duyệt / Frontend)
* **Cách thức gửi Request:** Khi người dùng truy cập trang xem danh sách sản phẩm hoặc nhấn nút tải lại danh sách, trình duyệt sẽ đóng gói yêu cầu thành một bản tin **HTTP Request** và gửi qua giao thức HTTP/HTTPS tới địa chỉ máy chủ.
* **URL dự kiến:** `http://localhost:8080/api/products` *(hoặc `http://localhost:8080/products`)*.
    * `http`: Giao thức truyền tải siêu văn bản.
    * `localhost:8080`: Tên miền (Domain/Host) và cổng (Port) mặc định của Spring Boot Server.
    * `/api/products`: Đường dẫn tài nguyên (Endpoint/URI) đại diện cho tập hợp danh sách sản phẩm (dùng danh từ số nhiều theo chuẩn RESTful).
* **HTTP Method sử dụng:** **`GET`**
    * **Giải thích:** Chọn `GET` vì đây là thao tác **chỉ đọc (Read-only)** dùng để truy xuất/lấy dữ liệu từ Server về hiển thị, không làm thay đổi trạng thái dữ liệu trên hệ thống (khác với `POST` dùng để gửi dữ liệu lên nhằm tạo mới tài nguyên).

### 2. Server (Ứng dụng Spring Boot)
Khi nhận được HTTP Request từ Client, **DispatcherServlet** của Spring Boot sẽ điều hướng yêu cầu đi qua kiến trúc phân tầng (Layered Architecture):
* **Tầng Controller (`ProductController`):** Hứng Request thông qua annotation `@GetMapping("/api/products")` (hoặc `@RequestMapping(method = RequestMethod.GET)`). Controller làm nhiệm vụ kiểm tra đầu vào và điều hướng xuống tầng Service.
* **Tầng Service (`ProductService`):** Xử lý các logic nghiệp vụ (Business Logic) như kiểm tra điều kiện, lọc sản phẩm, hoặc sắp xếp danh sách. Sau đó gọi tầng lưu trữ để lấy dữ liệu.
* **Tầng Repository / Data Access:** Nơi trực tiếp giao tiếp với nguồn dữ liệu (Database hoặc bộ nhớ RAM) để truy xuất danh sách đối tượng `List<Product>` trả ngược lên cho Service và Controller.

### 3. Database (Cơ sở dữ liệu - Giả lập bằng RAM)
* **Vai trò:** Đóng vai trò là kho lưu trữ dữ liệu (Data Storage) của hệ thống, lưu giữ các thông tin chi tiết của từng sản phẩm (`id`, `name`, `price`, `stockQuantity`...). Khi Server yêu cầu, Database có nhiệm vụ cung cấp dữ liệu chính xác và đầy đủ nhất.
* **Cách hoạt động khi giả lập trên RAM:** Do chưa kết nối hệ quản trị cơ sở dữ liệu vật lý (như MySQL, PostgreSQL), dữ liệu được lưu tạm thời trên bộ nhớ **RAM** thông qua một cấu trúc dữ liệu tĩnh trong Java (ví dụ: `private static List<Product> products = new ArrayList<>()`). Dữ liệu này tồn tại xuyên suốt vòng đời chạy của ứng dụng và được truy xuất trực tiếp với tốc độ rất cao, nhưng sẽ mất đi khi tắt/khởi động lại Server.

### 4. Response (Phản hồi từ Server về Client)
Sau khi lấy được `List<Product>`, Server tạo một gói tin **HTTP Response** gửi về cho Client gồm: **HTTP Status Code `200 OK`** (báo hiệu yêu cầu thành công) kèm phần thân dữ liệu (**Response Body**). Định dạng trả về có 2 trường hợp:

* **Định dạng JSON (Khuyên dùng - Chuẩn RESTful API):**
    * Sử dụng annotation `@RestController`.
    * Thư viện Jackson trong Spring Boot tự động chuyển đổi (Serialize) `List<Product>` từ Java Object sang chuỗi **JSON** nhẹ, dễ đọc, giúp tách biệt Frontend và Backend (dùng chung được cho Web SPA như React/Vue và Mobile App).
      * *Ví dụ JSON trả về:*
        ```json
        [
          { "id": 1, "name": "Laptop Dell XPS", "price": 22000000 },
          { "id": 2, "name": "Bàn phím cơ", "price": 1100000 }
        ]
        ```

* **Định dạng HTML (Mô hình Server-Side Rendering / MVC truyền thống):**
    * Sử dụng annotation `@Controller`.
    * Spring Boot kết hợp với Template Engine (như **Thymeleaf**) để đổ dữ liệu `List<Product>` trực tiếp vào file giao diện HTML hoàn chỉnh rồi mới trả về cho trình duyệt hiển thị.

---

## 3. Tổng kết luồng hoạt động (Tóm tắt)
1. **Client** gửi `HTTP GET` tới URL `http://localhost:8080/api/products`.
2. **Spring Boot Server** nhận request tại `@GetMapping`, gọi `ProductService` xử lý.
3. **Database (RAM)** trả về `List<Product>` đang lưu trong bộ nhớ.
4. **Server** đóng gói dữ liệu thành định dạng **JSON** (kèm mã `200 OK`) gửi về cho **Client** hiển thị lên màn hình.
