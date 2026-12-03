package com.finanzas.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "create_date", nullable = false, updatable = false)
    private LocalDate createDate;

    public static User create(String name, LocalDate createDate) {
        User user = new User();
        user.name = name;
        user.createDate = createDate;
        return user;
    }
}
