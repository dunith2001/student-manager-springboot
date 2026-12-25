package com.example.studentmanager.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Enter the student's full name.")
    @Size(max = 100, message = "Name must contain at most 100 characters.")
    @Column(nullable = false, length = 100)
    private String fullName;

    @NotBlank(message = "Enter an email address.")
    @Email(message = "Enter a valid email address.")
    @Size(max = 254, message = "Email is too long.")
    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @NotBlank(message = "Enter a phone number.")
    @Pattern(regexp = "[0-9]{10}", message = "Phone number must contain exactly 10 digits.")
    @Column(nullable = false, length = 10)
    private String phone;

    @NotBlank(message = "Choose a course.")
    @Column(nullable = false)
    private String course;

    @NotNull(message = "Enter the student's age.")
    @Min(value = 15, message = "Age must be at least 15.")
    @Max(value = 100, message = "Age must not exceed 100.")
    @Column(nullable = false)
    private Integer age;

    public Student() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
}
