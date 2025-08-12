package com.impact.absenceadmin.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


/*
 * Model class representing a user in the application.
 * Contains fields for username, password, and role.
 * This class is used to manage user authentication and authorization.
 * It includes methods to get and set the user's details.
 * The role can be EMPLOYEE or MANAGER, which determines the user's permissions in the application.
 * The class is annotated with JPA annotations to map it to a database table.
 */
@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor

public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password; 

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    public enum Role {
        EMPLOYEE, MANAGER
    }
}
