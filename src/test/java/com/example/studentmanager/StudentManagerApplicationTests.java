package com.example.studentmanager;

import com.example.studentmanager.model.Student;
import com.example.studentmanager.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"spring.datasource.url=jdbc:h2:mem:studenttest",
                      "spring.jpa.hibernate.ddl-auto=create-drop",
                      "spring.h2.console.enabled=false"})
class StudentManagerApplicationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private StudentRepository repository;

    private final HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NEVER).build();

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    @Test
    void rendersRegistrationPage() throws Exception {
        var response = get("/students");
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("Student Registration System", "No students registered yet");
    }

    @Test
    void createsEditsAndDeletesStudent() throws Exception {
        assertThat(post("/students", form("Nimal Perera", "nimal@example.com", "0771234567", "Statistics", "21"))
                .statusCode()).isEqualTo(302);
        Student student = repository.findAll().getFirst();
        assertThat(get("/students").body()).contains("Nimal Perera");
        assertThat(get("/students/" + student.getId() + "/edit").body()).contains("Nimal Perera", "Update Student");
        assertThat(post("/students/" + student.getId() + "/update",
                form("Nimal Perera", "nimal@example.com", "0711111111", "Data Science", "22"))
                .statusCode()).isEqualTo(302);
        Student updated = repository.findById(student.getId()).orElseThrow();
        assertThat(updated.getCourse()).isEqualTo("Data Science");
        assertThat(updated.getPhone()).isEqualTo("0711111111");
        assertThat(post("/students/" + student.getId() + "/delete", "").statusCode()).isEqualTo(302);
        assertThat(repository.count()).isZero();
    }

    @Test
    void rejectsInvalidAndDuplicateData() throws Exception {
        var invalid = post("/students", form("", "invalid", "12345", "", "10"));
        assertThat(invalid.statusCode()).isEqualTo(200);
        assertThat(invalid.body()).contains("Enter a valid email address", "exactly 10 digits");
        assertThat(repository.count()).isZero();
        post("/students", form("Nimal Perera", "nimal@example.com", "0771234567", "Statistics", "21"));
        var duplicate = post("/students", form("Kamal Silva", "NIMAL@example.com", "0711234567", "Computer Science", "22"));
        assertThat(duplicate.statusCode()).isEqualTo(200);
        assertThat(duplicate.body()).contains("This email is already registered");
        assertThat(repository.count()).isEqualTo(1);
    }

    private HttpResponse<String> get(String path) throws Exception {
        return client.send(HttpRequest.newBuilder(uri(path)).timeout(Duration.ofSeconds(10)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, String data) throws Exception {
        return client.send(HttpRequest.newBuilder(uri(path)).timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(data)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(String path) {
        return URI.create("http://127.0.0.1:" + port + path);
    }

    private String form(String name, String email, String phone, String course, String age) {
        return "fullName=" + encode(name) + "&email=" + encode(email) + "&phone=" + encode(phone)
                + "&course=" + encode(course) + "&age=" + encode(age);
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
