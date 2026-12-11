# THIẾT KẾ KIẾN TRÚC RESTFUL VÀ QUY TẮC ĐẶT TÊN

## Phần 1: (Lựa chọn kiến trúc REST thay vì SOAP)

Đối với ứng dụng Quản lý nhân sự hiện đại, việc lựa chọn kiến trúc **REST (RESTful API)** thay vì **SOAP** là giải pháp tối ưu nhất nhờ các ưu điểm vượt trội sau:
* **Định dạng dữ liệu nhẹ (JSON):** REST hỗ trợ định dạng **JSON** gọn nhẹ, dễ đọc với cả con người lẫn máy tính, giúp giảm đáng kể dung lượng gói tin truyền tải qua mạng so với cấu trúc **XML** cồng kềnh, nhiều thẻ đóng/mở dư thừa của SOAP.
* **Hiệu năng và tốc độ cao:** Nhờ kích thước dữ liệu nhỏ và tận dụng tốt cơ chế bộ nhớ đệm (**Caching**) của giao thức HTTP, REST mang lại tốc độ phản hồi nhanh hơn, tiết kiệm băng thông và tài nguyên máy chủ.
* **Tính linh hoạt và khả năng mở rộng:** REST tách biệt hoàn toàn giữa Frontend và Backend (Stateless - phi trạng thái). Điều này cho phép một hệ thống Backend duy nhất có thể phục vụ đồng thời nhiều nền tảng khác nhau như ứng dụng Web (React, Angular, Vue), ứng dụng di động (iOS, Android) và dễ dàng tích hợp với các dịch vụ bên thứ ba, trong khi SOAP bị ràng buộc chặt chẽ bởi các giao thức và tiêu chuẩn phức tạp (WSDL).

---

## Phần 2: Thiết kế API chuẩn RESTful cho tài nguyên Nhân viên (Employee)

Dưới đây là bảng thiết kế các Endpoint tuân thủ nghiêm ngặt quy tắc đặt tên chuẩn RESTful (**sử dụng danh từ số nhiều `/employees`**, chữ thường, **không chứa động từ** trên URL, và sử dụng **HTTP Method** để biểu thị hành động):

| STT | Hành động (Action) | HTTP Method | URL (Endpoint) | Mã trạng thái phản hồi chuẩn (HTTP Status) | Mô tả chi tiết |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | **Lấy danh sách tất cả nhân viên** | `GET` | `/employees` *(hoặc `/api/employees`)* | `200 OK` | Truy xuất toàn bộ danh sách nhân viên hiện có. |
| 2 | **Lấy thông tin một nhân viên theo ID** | `GET` | `/employees/{id}` | `200 OK` *(hoặc `404 Not Found`)* | Truy xuất thông tin chi tiết của nhân viên có mã định danh `id` cụ thể. |
| 3 | **Tạo mới một nhân viên** | `POST` | `/employees` | `201 Created` | Nhận dữ liệu nhân viên mới từ Request Body (JSON) và lưu vào hệ thống. |
| 4 | **Cập nhật thông tin nhân viên** | `PUT` | `/employees/{id}` | `200 OK` *(hoặc `404 Not Found`)* | Tìm nhân viên theo `id` trên URL và cập nhật lại thông tin từ Request Body. |
| 5 | **Xóa một nhân viên** | `DELETE` | `/employees/{id}` | `200 OK` hoặc `204 No Content` | Tìm và xóa nhân viên có mã định danh `id` khỏi hệ thống. |

### Lưu ý các quy tắc đã áp dụng:
1. **Không dùng động từ trong URL:** Tuyệt đối tránh các đường dẫn sai chuẩn như `/getAllEmployees`, `/createEmployee`, `/updateEmployee` hay `/deleteEmployee`.
2. **Sử dụng danh từ số nhiều:** Dùng `/employees` thay vì `/employee` để đại diện cho tập hợp tài nguyên nhân viên.
3. **Định danh tài nguyên cụ thể bằng Path Variable:** Sử dụng `{id}` ngay sau danh từ số nhiều (`/employees/{id}`) khi thao tác trên một bản ghi duy nhất.