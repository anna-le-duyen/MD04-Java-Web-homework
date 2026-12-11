package exercise06;

import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

public class AuthorSearchExercise {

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
    @Repository("authorSearchRepository")
    public static class AuthorRepository {
        private final List<Author> authors = new ArrayList<>();

        public AuthorRepository() {
            authors.add(new Author(1, "Nguyễn Nhật Ánh", "nhatanh@gmail.com"));
            authors.add(new Author(2, "Nam Cao", "namcao@gmail.com"));
            authors.add(new Author(3, "Tô Hoài", "tohoai@gmail.com"));
        }

        public List<Author> findAll() {
            return authors;
        }
    }

    // ==================== 3. SERVICE (AuthorService) ====================
    @Service("authorSearchService")
    public static class AuthorService {
        private final AuthorRepository authorRepository;

        public AuthorService(AuthorRepository authorRepository) {
            this.authorRepository = authorRepository;
        }

        public List<Author> getAllAuthors() {
            return authorRepository.findAll();
        }

        // Tìm kiếm tác giả theo từ khóa (không phân biệt hoa thường)
        public List<Author> searchAuthors(String keyword) {
            List<Author> result = new ArrayList<>();
            List<Author> allAuthors = authorRepository.findAll();

            if (keyword == null || keyword.trim().isEmpty()) {
                return allAuthors;
            }

            String lowerKeyword = keyword.trim().toLowerCase();

            for (Author author : allAuthors) {
                if (author.getName() != null && author.getName().toLowerCase().contains(lowerKeyword)) {
                    result.add(author);
                }
            }

            return result;
        }
    }

    // ==================== 4. CONTROLLER (AuthorController) ====================
    @RestController("authorSearchController")
    @RequestMapping("/authors")
    public static class AuthorController {
        private final AuthorService authorService;

        public AuthorController(AuthorService authorService) {
            this.authorService = authorService;
        }

        // Lấy toàn bộ danh sách tác giả: GET /authors
        @GetMapping
        public List<Author> getAllAuthors() {
            return authorService.getAllAuthors();
        }

        // Tìm kiếm tác giả theo từ khóa: GET /authors/search?name=...
        @GetMapping("/search")
        public List<Author> searchAuthors(@RequestParam("name") String keyword) {
            return authorService.searchAuthors(keyword);
        }
    }
}