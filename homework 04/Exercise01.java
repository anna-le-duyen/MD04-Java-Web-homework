package exercise01;

import jakarta.persistence.*;

/* ============================================================================
 * PHẦN 1: CẤU HÌNH DEPENDENCY TRONG FILE pom.xml
 * ============================================================================
 * <dependency>
 *     <groupId>org.springframework.boot</groupId>
 *     <artifactId>spring-boot-starter-data-jpa</artifactId>
 * </dependency>
 * <dependency>
 *     <groupId>com.mysql</groupId>
 *     <artifactId>mysql-connector-j</artifactId>
 *     <scope>runtime</scope>
 * </dependency>
 *
 * ============================================================================
 * PHẦN 2: CẤU HÌNH KẾT NỐI TRONG FILE src/main/resources/application.properties
 * ============================================================================
 * spring.datasource.url=jdbc:mysql://localhost:3306/library_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
 * spring.datasource.username=root
 * spring.datasource.password=12345678
 * spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
 *
 * spring.jpa.hibernate.ddl-auto=update
 * spring.jpa.show-sql=true
 * spring.jpa.properties.hibernate.format_sql=true
 * spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
 * ============================================================================
 */

// ==================== PHẦN 3: ENTITY CLASS ====================
@Entity
@Table(name = "author")
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "email", unique = true)
    private String email;

    // Constructor không tham số (Bắt buộc đối với JPA Entity)
    public Author() {
    }

    public Author(String name, String email) {
        this.name = name;
        this.email = email;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}