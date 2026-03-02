package com.dex.srp.domain;


import com.dex.srp.exception.DomainValidationException;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@ToString
public class User{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, updatable = false, length = 320)
    private String email;

    @Column(unique = true)
    private String username;

    @Column
    private Integer age;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private EntityStatus status;

    @Column(nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private UserRole role;

    @Column
    @Version
    private Short version;

    private static final Pattern EMAIL_PATTERN = Pattern
            .compile("^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,6}$",
                    Pattern.CASE_INSENSITIVE);

    @PrePersist
    private void activateNewUser()
    {
        if (this.status == EntityStatus.NEW)
        {
            this.status = EntityStatus.ACTIVE;
        }
        if (this.role == null) {
            this.role = UserRole.ROLE_USER;
        }
    }

    @Builder
    public User(String email, String username, Integer age) {
        setStatus(EntityStatus.NEW);
        setEmail(email);
        if (username != null) {
            setUsername(username);
        }
        if (age != null) {
            setAge(age);
        }
    }

    public void setUsername(String username) {
        if (username == null) {
            throw new DomainValidationException("username", "username is mandatory");
        } else if (username.length() < 5 || username.length() > 255) {
            throw new DomainValidationException("username", "Username length must be >= 5 and <= 255 characters long");
        }
        this.username = username;
    }

    public void setEmail(String email) {
        if (email == null) {
            throw new DomainValidationException("email", "email is mandatory");
        }
        if (this.email != null) {
            throw new DomainValidationException("email", "email cannot be changed if already exist");
        }
        if (email.length() < 8 || email.length() > 320) {
            throw new DomainValidationException("email", "Email length must be >= 8 and <= 320 characters long");
        }
        Matcher emailMatcher = EMAIL_PATTERN.matcher(email.toLowerCase());
        if (!emailMatcher.matches()) {
            throw new DomainValidationException("email", "Email must be in proper email format");
        } else {
            this.email = email.toLowerCase();
        }
    }

    public void setAge(Integer age) {
        if (age < 0 || age > 100) {
            throw new DomainValidationException("age", "age should be between >=0 and <=100");
        }
        this.age = age;
    }

    public void setStatus(EntityStatus status)
    {
        if (this.status == EntityStatus.NEW)
        {
            throw new DomainValidationException("status", "user status cannot be changed upon creation");
        }
        this.status = status;
    }
}
