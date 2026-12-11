package exercise06;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "borrow_ticket")
public class BorrowTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "student_name", nullable = false, length = 100)
    private String studentName;

    @Column(name = "borrow_date", nullable = false)
    private LocalDate borrowDate = LocalDate.now(); // Mặc định là ngày hiện tại

    @Column(name = "status", nullable = false, length = 20)
    private String status = "BORROWED"; // Mặc định là BORROWED

    // Thiết lập quan hệ: Nhiều phiếu mượn có thể thuộc về 1 cuốn sách (theo lịch sử)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    public BorrowTicket() {
        this.borrowDate = LocalDate.now();
        this.status = "BORROWED";
    }

    public BorrowTicket(String studentName, Book book) {
        this.studentName = studentName;
        this.book = book;
        this.borrowDate = LocalDate.now();
        this.status = "BORROWED";
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDate borrowDate) {
        this.borrowDate = borrowDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }
}

package exercise06;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

public class BorrowingSystemExercise {

    // ==================== 1. DTO (BorrowResponseDTO) ====================
    public static class BorrowResponseDTO {
        private String studentName;
        private String bookTitle;
        private String authorName;
        private LocalDate borrowDate;

        public BorrowResponseDTO() {
        }

        public BorrowResponseDTO(String studentName, String bookTitle, String authorName, LocalDate borrowDate) {
            this.studentName = studentName;
            this.bookTitle = bookTitle;
            this.authorName = authorName;
            this.borrowDate = borrowDate;
        }

        public String getStudentName() {
            return studentName;
        }

        public void setStudentName(String studentName) {
            this.studentName = studentName;
        }

        public String getBookTitle() {
            return bookTitle;
        }

        public void setBookTitle(String bookTitle) {
            this.bookTitle = bookTitle;
        }

        public String getAuthorName() {
            return authorName;
        }

        public void setAuthorName(String authorName) {
            this.authorName = authorName;
        }

        public LocalDate getBorrowDate() {
            return borrowDate;
        }

        public void setBorrowDate(LocalDate borrowDate) {
            this.borrowDate = borrowDate;
        }
    }

    // ==================== 2. REPOSITORIES ====================
    @Repository("borrowBookRepository")
    public interface BookRepository extends JpaRepository<Book, Integer> {
    }

    @Repository("borrowTicketRepository")
    public interface BorrowTicketRepository extends JpaRepository<BorrowTicket, Integer> {
        // Kiểm tra xem cuốn sách (bookId) có phiếu mượn nào đang ở trạng thái "BORROWED" không
        boolean existsByBookIdAndStatus(Integer bookId, String status);
    }

    // ==================== 3. SERVICE (BorrowService) ====================
    @Service("borrowTicketService")
    public static class BorrowService {
        private final BorrowTicketRepository borrowTicketRepository;
        private final BookRepository bookRepository;

        public BorrowService(BorrowTicketRepository borrowTicketRepository, BookRepository bookRepository) {
            this.borrowTicketRepository = borrowTicketRepository;
            this.bookRepository = bookRepository;
        }

        @Transactional
        public BorrowResponseDTO borrowBook(int bookId, String studentName) {
            // Bước 1: Kiểm tra cuốn sách có tồn tại không (Nếu không -> Ném lỗi 404 Not Found)
            Book book = bookRepository.findById(bookId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Không tìm thấy cuốn sách có ID = " + bookId));

            // Bước 2: Kiểm tra trạng thái sách có đang được ai mượn ("BORROWED") hay không
            boolean isCurrentlyBorrowed = borrowTicketRepository.existsByBookIdAndStatus(bookId, "BORROWED");
            if (isCurrentlyBorrowed) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Cuốn sách '" + book.getTitle() + "' hiện đang có người mượn!");
            }

            // Bước 3: Tạo mới thẻ mượn (borrowDate = LocalDate.now(), status = "BORROWED")
            BorrowTicket ticket = new BorrowTicket();
            ticket.setStudentName(studentName);
            ticket.setBook(book);
            ticket.setBorrowDate(LocalDate.now());
            ticket.setStatus("BORROWED");

            BorrowTicket savedTicket = borrowTicketRepository.save(ticket);

            // Bước 4: Chuyển đổi sang DTO để trả về thông tin gọn đẹp cho Frontend
            String authorName = (book.getAuthor() != null) ? book.getAuthor().getName() : "Không rõ tác giả";
            return new BorrowResponseDTO(
                    savedTicket.getStudentName(),
                    book.getTitle(),
                    authorName,
                    savedTicket.getBorrowDate()
            );
        }
    }

    // ==================== 4. CONTROLLER (BorrowController) ====================
    @RestController("borrowTicketController")
    @RequestMapping("/api/v1/borrow")
    public static class BorrowController {
        private final BorrowService borrowService;

        public BorrowController(BorrowService borrowService) {
            this.borrowService = borrowService;
        }

        // Endpoint: POST /api/v1/borrow/{bookId}?studentName=...
        @PostMapping("/{bookId}")
        public ResponseEntity<?> borrowBook(
                @PathVariable("bookId") int bookId,
                @RequestParam("studentName") String studentName) {
            try {
                BorrowResponseDTO responseDTO = borrowService.borrowBook(bookId, studentName);
                return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
            } catch (ResponseStatusException ex) {
                return ResponseEntity.status(ex.getStatusCode()).body(ex.getReason());
            } catch (Exception ex) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Lỗi hệ thống: " + ex.getMessage());
            }
        }
    }
}

import jakarta.persistence.*;

@Entity
@Table(name = "author")
public class Author {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    private String email;

    public Author() {}
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}

package exercise06;

import jakarta.persistence.*;

@Entity
@Table(name = "book")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String title;

    @ManyToOne
    @JoinColumn(name = "author_id")
    private Author author;

    public Book() {}
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Author getAuthor() { return author; }
    public void setAuthor(Author author) { this.author = author; }
}