package exercise01;

import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

public class AuthorListExercise {

    // ==================== 1. MODEL (Author) ====================
    public static class Author {
        private int id;
        private String name;
        private String email;

        public Author() {
        }

        public Author(int id, String name, String email) {
            this.id = id;
            this.name = name;
            this.email = email;
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    // ==================== 2. REPOSITORY (AuthorRepository) ====================
    @Repository("authorListRepository")
    public static class AuthorRepository {
        private final List<Author> authors = new ArrayList<>();

        public AuthorRepository() {
            // Khởi tạo sẵn 3 đối tượng tác giả mẫu trong Constructor
            authors.add(new Author(1, "Nguyễn Nhật Ánh", "nhatanh@gmail.com"));
            authors.add(new Author(2, "Nam Cao", "namcao@gmail.com"));
            authors.add(new Author(3, "Tô Hoài", "tohoai@gmail.com"));
        }

        public List<Author> findAll() {
            return authors;
        }
    }

    // ==================== 3. SERVICE (AuthorService) ====================
    @Service("authorListService")
    public static class AuthorService {
        private final AuthorRepository authorRepository;

        // Constructor Injection
        public AuthorService(AuthorRepository authorRepository) {
            this.authorRepository = authorRepository;
        }

        public List<Author> getAllAuthors() {
            return authorRepository.findAll();
        }
    }

    // ==================== 4. CONTROLLER (AuthorController) ====================
    @RestController("authorListController")
    @RequestMapping("/authors")
    public static class AuthorController {
        private final AuthorService authorService;

        // Constructor Injection
        public AuthorController(AuthorService authorService) {
            this.authorService = authorService;
        }

        @GetMapping
        public List<Author> getAllAuthors() {
            return authorService.getAllAuthors();
        }
    }
}